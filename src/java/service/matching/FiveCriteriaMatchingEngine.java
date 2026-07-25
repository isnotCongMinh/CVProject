package service.matching;

import enums.EvidenceSource;
import enums.JobExperience;
import enums.MatchMethod;
import enums.MatchingCriterion;
import enums.SkillRelationLevel;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import model.EducationEvidence;
import model.Job;
import model.LanguageData;
import model.RelatedSkillMatch;
import model.Skill;
import model.cvapply.CertificateApply;
import model.cvapply.EducationApply;
import model.cvapply.ProjectApply;
import model.cvapply.WorkExperienceApply;
import service.matching.TechnicalSkillMatchingEngine.DirectMatch;
import service.matching.TechnicalSkillMatchingEngine.DirectMatchType;
import service.matching.education.EducationAssessment;
import service.matching.education.EducationEvidenceClassifier;
import service.matching.education.EducationScoringService;
import service.matching.language.LanguageEvidenceNormalizer;
import service.matching.language.LanguageEvidenceNormalizer.SectionText;
import service.matching.language.LanguageMatchResult;
import service.matching.language.LanguageScoringService;
import service.matching.semantic.GeminiSemanticMatchingBatchClient;
import service.matching.semantic.SemanticMatchingBatchClient;
import service.matching.semantic.SemanticMatchingBatchRequest;
import service.matching.semantic.SemanticMatchingBatchRequest.EducationSection;
import service.matching.semantic.SemanticMatchingBatchRequest.ExperienceEvidence;
import service.matching.semantic.SemanticMatchingBatchRequest.ExperienceSection;
import service.matching.semantic.SemanticMatchingBatchRequest.JobContext;
import service.matching.semantic.SemanticMatchingBatchRequest.PairSection;
import service.matching.semantic.SemanticMatchingBatchResponse;
import service.matching.semantic.SemanticMatchingBatchResponse.EducationMatchItem;
import service.matching.semantic.SemanticMatchingBatchResponse.ExperienceMatchItem;
import service.matching.semantic.SemanticMatchingBatchResponse.MajorRequirement;
import service.matching.semantic.SemanticMatchingBatchResponse.MatchItem;
import service.matching.semantic.SemanticSkillMatchingException;

/** Rule-first, single-semantic-batch scoring engine for all five criteria. */
public final class FiveCriteriaMatchingEngine {

    private static final Map<String, String> ROLE_ALIASES = new HashMap<>();
    private static final Map<String, String> MAJOR_ALIASES = new HashMap<>();

    static {
        ROLE_ALIASES.put("software engineer", "software developer");
        ROLE_ALIASES.put("backend engineer", "backend developer");
        ROLE_ALIASES.put("front end developer", "frontend developer");
        ROLE_ALIASES.put("bridge engineer", "brse");
        ROLE_ALIASES.put("business analysis", "business analyst");

        MAJOR_ALIASES.put("cntt", "information technology");
        MAJOR_ALIASES.put("it", "information technology");
        MAJOR_ALIASES.put("cong nghe thong tin", "information technology");
        MAJOR_ALIASES.put("computer science", "computer science");
        MAJOR_ALIASES.put("khoa hoc may tinh", "computer science");
        MAJOR_ALIASES.put("software engineering", "software engineering");
        MAJOR_ALIASES.put("ky thuat phan mem", "software engineering");
        MAJOR_ALIASES.put("information systems", "information systems");
        MAJOR_ALIASES.put("he thong thong tin", "information systems");
    }

    private FiveCriteriaMatchingEngine() { }

    public static Evaluation evaluate(String cvApplyId, Job job,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects, List<EducationApply> educations,
            List<EducationEvidence> educationEvidence,
            List<CertificateApply> certificates,
            List<LanguageData> suppliedLanguageEvidence,
            Map<MatchingCriterion, Boolean> activeCriteria,
            MajorRequirement knownMajorRequirement,
            SemanticMatchingBatchClient semanticClient) {
        List<String> technicalRequirements = skillNames(jobSkills,
                "TECHNICAL");
        List<String> languageRequirements = skillNames(jobSkills,
                "LANGUAGE");
        List<String> generalSkills = skillNames(cvSkills, "TECHNICAL");
        List<WorkExperienceApply> safeExperiences = safe(experiences);
        List<ProjectApply> safeProjects = safe(projects);
        List<EducationEvidence> safeEducation = safe(educationEvidence);

        CriterionState technical = matchDirectRequirements(
                MatchingCriterion.TECHNICAL, technicalRequirements,
                generalSkills, EvidenceSource.GENERAL_SKILL);

        List<String> projectRequirements = new ArrayList<>(technicalRequirements);
        List<String> projectEvidence = projectEvidence(safeProjects);
        CriterionState project = matchDirectRequirements(
                MatchingCriterion.PROJECT, projectRequirements,
                projectEvidence, EvidenceSource.PROJECT);

        List<LanguageData> languageSources = buildLanguageEvidence(
                cvSkills, certificates);
        if (suppliedLanguageEvidence != null) {
            languageSources.addAll(suppliedLanguageEvidence);
        }
        List<LanguageData> languages = new LanguageEvidenceNormalizer()
                .normalize(languageSources, List.of());
        CriterionState language = matchLanguageDirect(
                languageRequirements, languages);

        List<ExperienceState> experienceStates = matchExperienceDirect(job,
                technicalRequirements, safeExperiences);

        EducationScoringService educationScorer = new EducationScoringService(
                new EducationEvidenceClassifier(null));
        EducationAssessment degree = educationScorer.evaluate(
                job == null ? null : job.getEducation(), safeEducation);
        List<String> cvMajors = educationMajors(safeEducation, educations);
        boolean educationActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.EDUCATION));
        if (educationActive && knownMajorRequirement == null) {
            throw new IllegalArgumentException(
                    "JD major analysis must be resolved before CV matching.");
        }
        EducationState educationState = new EducationState(degree,
                knownMajorRequirement, cvMajors);
        if (educationActive) {
            educationState.resolveDirectMajor();
        }

        boolean experienceActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.EXPERIENCE));
        List<ExperienceEvidence> semanticExperiences = new ArrayList<>();
        if (experienceActive) {
            for (ExperienceState state : experienceStates) {
                if (state.unresolved) {
                    semanticExperiences.add(new ExperienceEvidence(state.id,
                            clean(state.value.getPosition()),
                            join(state.value.getDescription(),
                                    state.value.getCompanyName())));
                }
            }
        }

        boolean analyzeMajor = false;
        List<String> semanticMajors = educationActive
                ? knownMajorRequirement.getRequiredMajors() : List.of();
        List<String> semanticCvMajors = educationState.needsSemanticMajor()
                ? cvMajors : List.of();
        SemanticMatchingBatchRequest request
                = new SemanticMatchingBatchRequest(cvApplyId,
                        new JobContext(job == null ? null : job.getTitle(),
                                job == null ? null : job.getDescription(),
                                job == null ? null : job.getRequirements(),
                                technicalRequirements),
                        new PairSection(technical.semanticRequirements(),
                                technical.semanticEvidence()),
                        new ExperienceSection(experienceActive,
                                requiredMonths(job), semanticExperiences),
                        new PairSection(project.semanticRequirements(),
                                project.semanticEvidence()),
                        new EducationSection(educationActive, analyzeMajor,
                                job == null || job.getEducation() == null
                                        ? null : job.getEducation().getValue(),
                                semanticMajors,
                                knownMajorRequirement != null
                                && knownMajorRequirement
                                        .isAllowsRelatedMajors(),
                                semanticCvMajors),
                        new PairSection(language.semanticRequirements(),
                                language.semanticEvidence()));

        MajorRequirement resolvedMajor = knownMajorRequirement;
        if (request.hasSemanticWork()) {
            if (semanticClient == null) {
                throw semanticFailure(null);
            }
            final SemanticMatchingBatchResponse response;
            try {
                response = semanticClient.evaluate(request);
                GeminiSemanticMatchingBatchClient.validate(request, response);
            } catch (Exception exception) {
                throw semanticFailure(exception);
            }
            technical.applySemantic(response.getTechnical(), false);
            project.applySemantic(response.getProject(), false);
            language.applySemantic(response.getLanguage(), true);
            applyExperienceSemantic(experienceStates,
                    response.getExperience());
            resolvedMajor = response.getMajorRequirement();
            educationState.setMajorRequirement(resolvedMajor);
            educationState.applySemantic(response.getEducation());
        } else {
            technical.resolveWithoutSemantic();
            project.resolveWithoutSemantic();
            language.resolveWithoutSemantic();
            resolveExperienceWithoutSemantic(experienceStates);
        }

        if (resolvedMajor == null) {
            resolvedMajor = new MajorRequirement(false, List.of(), false);
            educationState.setMajorRequirement(resolvedMajor);
        }
        educationState.finish();

        EnumMap<MatchingCriterion, Double> rawRatios
                = new EnumMap<>(MatchingCriterion.class);
        rawRatios.put(MatchingCriterion.TECHNICAL,
                active(activeCriteria, MatchingCriterion.TECHNICAL)
                        ? technical.rawRatio() : 0.0);
        rawRatios.put(MatchingCriterion.EXPERIENCE,
                active(activeCriteria, MatchingCriterion.EXPERIENCE)
                        ? experienceRawRatio(experienceStates,
                                requiredMonths(job)) : 0.0);
        rawRatios.put(MatchingCriterion.PROJECT,
                active(activeCriteria, MatchingCriterion.PROJECT)
                        ? project.rawRatio() : 0.0);
        rawRatios.put(MatchingCriterion.EDUCATION,
                educationActive ? educationState.rawRatio() : 0.0);
        rawRatios.put(MatchingCriterion.LANGUAGE,
                active(activeCriteria, MatchingCriterion.LANGUAGE)
                        ? language.rawRatio() : 0.0);

        List<RelatedSkillMatch> evidence = new ArrayList<>();
        evidence.addAll(technical.evidence());
        if (experienceActive) {
            List<RelatedSkillMatch> workEvidence
                    = experienceEvidence(experienceStates);
            if (workEvidence.isEmpty()) {
                workEvidence.add(new RelatedSkillMatch(
                        MatchingCriterion.EXPERIENCE,
                        join(job == null || job.getExperience() == null
                                ? null : job.getExperience().getValue(),
                                job == null ? null : job.getTitle()),
                        null, EvidenceSource.WORK_EXPERIENCE,
                        MatchMethod.GEMINI_NONE, SkillRelationLevel.NONE,
                        0.0, null,
                        "CV does not contain work-experience evidence."));
            }
            evidence.addAll(workEvidence);
        }
        evidence.addAll(project.evidence());
        if (educationActive) {
            evidence.addAll(educationState.evidence());
        }
        evidence.addAll(language.evidence());
        return new Evaluation(rawRatios, evidence,
                technical.fullMatches(), technical.gaps(),
                language.fullMatches(), language.gaps(), resolvedMajor,
                relevantMonths(experienceStates), educationState.majorRatio);
    }

    private static CriterionState matchDirectRequirements(
            MatchingCriterion criterion, List<String> requirements,
            List<String> candidateEvidence, EvidenceSource source) {
        CriterionState state = new CriterionState(criterion, requirements,
                candidateEvidence, source);
        List<EvidenceEdge> edges = new ArrayList<>();
        for (String requirement : state.requirements) {
            for (String candidate : state.semanticEvidence) {
                DirectMatch hit = TechnicalSkillMatchingEngine
                        .findDirectMatchInEvidence(requirement,
                                List.of(candidate));
                if (hit.isMatched()) {
                    edges.add(EvidenceEdge.direct(requirement, candidate,
                            source, hit.getType()));
                }
            }
        }
        state.setDirectEdges(edges);
        return state;
    }

    private static CriterionState matchLanguageDirect(
            List<String> requirements, List<LanguageData> languages) {
        List<String> evidenceValues = new ArrayList<>();
        for (LanguageData value : safe(languages)) {
            String display = displayLanguage(value);
            if (display != null) {
                addUnique(evidenceValues, List.of(display));
            }
        }
        CriterionState state = new CriterionState(MatchingCriterion.LANGUAGE,
                requirements, evidenceValues, EvidenceSource.LANGUAGE_LEVEL);
        LanguageScoringService scorer = new LanguageScoringService();
        List<EvidenceEdge> edges = new ArrayList<>();
        for (String requirement : state.requirements) {
            for (LanguageData candidate : safe(languages)) {
                String display = displayLanguage(candidate);
                if (display == null) {
                    continue;
                }
                LanguageMatchResult result = scorer.evaluate(
                        List.of(requirement), List.of(candidate), true);
                if (result.getRawRatio() >= 1.0) {
                    EvidenceSource source
                            = clean(candidate.getCertificateType()) == null
                                    ? EvidenceSource.LANGUAGE_LEVEL
                                    : EvidenceSource.LANGUAGE_CERTIFICATE;
                    MatchMethod method = hasNumber(requirement)
                            ? MatchMethod.CODE_NUMERIC_COMPARE
                            : MatchMethod.CODE_EXACT;
                    edges.add(EvidenceEdge.code(requirement, display, source,
                            method,
                            "Language evidence meets the JD requirement by Java rule."));
                }
            }
        }
        state.setDirectEdges(edges);
        for (String requirement : state.requirements) {
            boolean hasPassingDirectEdge = edges.stream().anyMatch(edge ->
                    edge.requirement.equals(requirement));
            if (hasPassingDirectEdge || state.results.containsKey(requirement)
                    || state.semanticEvidence.isEmpty()
                    || !state.semanticEvidence.stream().allMatch(evidence ->
                            isConclusiveCertificateMismatch(requirement,
                                    evidence))) {
                continue;
            }
            state.put(requirement, new RelatedSkillMatch(
                    MatchingCriterion.LANGUAGE, requirement,
                    state.semanticEvidence.get(0),
                    EvidenceSource.LANGUAGE_CERTIFICATE,
                    MatchMethod.CODE_NUMERIC_COMPARE,
                    SkillRelationLevel.NONE, 0.0, null,
                    "Java compared the certificate score/level and it does not meet the JD threshold."));
        }
        return state;
    }

    private static List<ExperienceState> matchExperienceDirect(Job job,
            List<String> technicalRequirements,
            List<WorkExperienceApply> experiences) {
        List<ExperienceState> states = new ArrayList<>();
        int index = 0;
        for (WorkExperienceApply experience : safe(experiences)) {
            if (experience == null) {
                continue;
            }
            String id = clean(experience.getExperienceId());
            if (id == null) {
                id = "experience-" + index;
            }
            index++;
            String jdRequirement = join(job == null
                    || job.getExperience() == null ? null
                            : job.getExperience().getValue(),
                    job == null ? null : job.getTitle());
            ExperienceState state = new ExperienceState(id, experience,
                    jdRequirement);
            String position = clean(experience.getPosition());
            if (rolesEquivalent(job == null ? null : job.getTitle(), position)) {
                state.resolve(1.0, MatchMethod.CODE_SYNONYM,
                        position, "Job title matches the JD role.");
            } else {
                String text = join(position, experience.getDescription());
                DirectMatch skillHit = firstDirect(technicalRequirements,
                        List.of(text));
                if (skillHit != null) {
                    state.resolve(1.0, method(skillHit.getType()), text,
                            "Work experience directly uses a JD technology.");
                } else if (clean(text) != null) {
                    state.unresolved = true;
                } else {
                    state.resolve(0.0, MatchMethod.GEMINI_NONE, null,
                            "Work entry has no relevant evidence to assess.");
                }
            }
            states.add(state);
        }
        return states;
    }

    private static DirectMatch firstDirect(List<String> requirements,
            List<String> evidence) {
        for (String requirement : requirements) {
            DirectMatch hit = TechnicalSkillMatchingEngine
                    .findDirectMatchInEvidence(requirement, evidence);
            if (hit.isMatched()) {
                return hit;
            }
        }
        return null;
    }

    private static void applyExperienceSemantic(
            List<ExperienceState> states,
            List<ExperienceMatchItem> semanticItems) {
        Map<String, ExperienceMatchItem> byId = new LinkedHashMap<>();
        for (ExperienceMatchItem item : semanticItems) {
            byId.put(item.getCvExperienceId(), item);
        }
        for (ExperienceState state : states) {
            if (!state.unresolved) {
                continue;
            }
            ExperienceMatchItem item = byId.get(state.id);
            SkillRelationLevel relation = parseRelation(item.getRelation());
            state.resolve(relation.getRatio(), semanticMethod(relation),
                    join(state.value.getPosition(),
                            state.value.getDescription()), item.getReason(),
                    relation, item.getConfidence());
        }
    }

    private static void resolveExperienceWithoutSemantic(
            List<ExperienceState> states) {
        for (ExperienceState state : states) {
            if (state.unresolved) {
                state.resolve(0.0, MatchMethod.GEMINI_NONE,
                        join(state.value.getPosition(),
                                state.value.getDescription()),
                        "No semantic evidence was available.");
            }
        }
    }

    private static double experienceRawRatio(List<ExperienceState> states,
            double requiredMonths) {
        if (requiredMonths <= 0.0) {
            return 0.0;
        }
        return clamp(relevantMonths(states) / requiredMonths);
    }

    private static double relevantMonths(List<ExperienceState> states) {
        TreeSet<LocalDate> boundaries = new TreeSet<>();
        LocalDate today = LocalDate.now();
        for (ExperienceState state : states) {
            state.resolveRange(today);
            if (state.start != null && state.endExclusive != null) {
                boundaries.add(state.start);
                boundaries.add(state.endExclusive);
            }
        }
        if (boundaries.size() < 2) {
            return 0.0;
        }
        List<LocalDate> ordered = new ArrayList<>(boundaries);
        double weightedDays = 0.0;
        for (int i = 0; i < ordered.size() - 1; i++) {
            LocalDate start = ordered.get(i);
            LocalDate end = ordered.get(i + 1);
            double best = 0.0;
            for (ExperienceState state : states) {
                if (state.start != null && !start.isBefore(state.start)
                        && !end.isAfter(state.endExclusive)) {
                    best = Math.max(best, state.factor);
                }
            }
            weightedDays += ChronoUnit.DAYS.between(start, end) * best;
        }
        return weightedDays * 12.0 / 365.25;
    }

    private static double requiredMonths(Job job) {
        JobExperience value = job == null ? null : job.getExperience();
        if (value == null || value == JobExperience.NO_EXPERIENCE) {
            return 0.0;
        }
        return switch (value) {
            case UNDER_1_YEAR -> 6.0;
            case ONE_YEAR -> 12.0;
            case TWO_YEARS -> 24.0;
            case THREE_YEARS -> 36.0;
            case FOUR_YEARS -> 48.0;
            case FIVE_YEARS, OVER_5_YEARS -> 60.0;
            case NO_EXPERIENCE -> 0.0;
        };
    }

    private static List<RelatedSkillMatch> experienceEvidence(
            List<ExperienceState> states) {
        List<RelatedSkillMatch> values = new ArrayList<>();
        for (ExperienceState state : states) {
            if (state.evidence != null) {
                values.add(state.evidence);
            }
        }
        return values;
    }

    private static List<String> projectEvidence(List<ProjectApply> projects) {
        List<String> values = new ArrayList<>();
        for (ProjectApply project : safe(projects)) {
            if (project == null) {
                continue;
            }
            addUnique(values, java.util.Arrays.asList(clean(project.getProjectName()),
                    clean(project.getPosition()),
                    clean(project.getDescription())));
        }
        return values;
    }

    private static List<LanguageData> buildLanguageEvidence(
            List<Skill> cvSkills, List<CertificateApply> certificates) {
        List<LanguageData> declared = new ArrayList<>();
        for (Skill skill : safe(cvSkills)) {
            if (skill != null && "LANGUAGE".equalsIgnoreCase(
                    skill.getCategoryType()) && clean(skill.getName()) != null) {
                LanguageData value = new LanguageData();
                value.setName(skill.getName());
                value.setEvidenceText(skill.getName());
                value.setSourceSection("Languages");
                declared.add(value);
            }
        }
        List<String> certificateText = new ArrayList<>();
        for (CertificateApply certificate : safe(certificates)) {
            if (certificate != null && clean(certificate.getName()) != null) {
                certificateText.add(certificate.getName());
            }
        }
        return new LanguageEvidenceNormalizer().normalize(declared,
                List.of(new SectionText("Certificates",
                        String.join("\n", certificateText))));
    }

    private static List<String> educationMajors(
            List<EducationEvidence> evidence,
            List<EducationApply> educations) {
        List<String> majors = new ArrayList<>();
        for (EducationEvidence item : safe(evidence)) {
            if (item != null) {
                addUnique(majors, java.util.Arrays.asList(
                        clean(item.getFieldOfStudy())));
            }
        }
        for (EducationApply item : safe(educations)) {
            if (item != null) {
                addUnique(majors, java.util.Arrays.asList(
                        clean(item.getMajor())));
            }
        }
        return majors;
    }

    private static List<String> skillNames(List<Skill> skills, String type) {
        List<String> values = new ArrayList<>();
        for (Skill skill : safe(skills)) {
            if (skill != null && type.equalsIgnoreCase(skill.getCategoryType())) {
                addUnique(values, java.util.Arrays.asList(
                        clean(skill.getName())));
            }
        }
        return values;
    }

    private static MatchMethod method(DirectMatchType type) {
        return type == DirectMatchType.ALIAS
                ? MatchMethod.CODE_SYNONYM : MatchMethod.CODE_EXACT;
    }

    private static MatchMethod semanticMethod(SkillRelationLevel level) {
        return switch (level) {
            case EQUIVALENT, EXACT -> MatchMethod.GEMINI_EQUIVALENT;
            case STRONG -> MatchMethod.GEMINI_STRONG;
            case MODERATE -> MatchMethod.GEMINI_MODERATE;
            case WEAK -> MatchMethod.GEMINI_WEAK;
            case NONE -> MatchMethod.GEMINI_NONE;
        };
    }

    private static SkillRelationLevel parseRelation(String value) {
        try {
            SkillRelationLevel parsed = SkillRelationLevel.valueOf(
                    value.trim().toUpperCase(Locale.ROOT));
            return parsed == SkillRelationLevel.EXACT
                    ? SkillRelationLevel.EQUIVALENT : parsed;
        } catch (RuntimeException exception) {
            throw semanticFailure(exception);
        }
    }

    private static SemanticSkillMatchingException semanticFailure(
            Throwable cause) {
        return new SemanticSkillMatchingException(
                "Semantic matching was required but no complete validated "
                + "response was available.", cause);
    }

    private static boolean rolesEquivalent(String jdTitle, String cvTitle) {
        String left = canonicalRole(jdTitle);
        String right = canonicalRole(cvTitle);
        return !left.isEmpty() && left.equals(right);
    }

    private static String canonicalRole(String value) {
        String normalized = normalize(value)
                .replaceAll("\\b(?:senior|junior|lead|sr|jr)\\b", "")
                .replaceAll("\\s+", " ").trim();
        return ROLE_ALIASES.getOrDefault(normalized, normalized);
    }

    private static String canonicalMajor(String value) {
        String normalized = normalize(value);
        return MAJOR_ALIASES.getOrDefault(normalized, normalized);
    }

    private static String normalize(String value) {
        return EducationEvidenceClassifier.normalizeText(value);
    }

    private static boolean hasNumber(String value) {
        return value != null && value.matches(".*\\d.*");
    }

    private static boolean isCertificateRequirement(String value) {
        String normalized = normalize(value);
        return normalized.contains("ielts") || normalized.contains("toeic")
                || normalized.contains("toefl")
                || normalized.contains("jlpt");
    }

    private static boolean sameCertificate(String requirement,
            String evidence) {
        for (String framework : List.of("ielts", "toeic", "toefl", "jlpt")) {
            if (normalize(requirement).contains(framework)) {
                return normalize(evidence).contains(framework);
            }
        }
        return false;
    }

    private static boolean isConclusiveCertificateMismatch(
            String requirement, String evidence) {
        return isCertificateRequirement(requirement)
                && sameCertificate(requirement, evidence)
                && hasNumber(requirement) && hasNumber(evidence);
    }

    private static String displayLanguage(LanguageData value) {
        if (value == null) {
            return null;
        }
        String explicit = clean(value.getEvidenceText());
        if (explicit != null) {
            return explicit;
        }
        String certificate = clean(value.getCertificateType());
        String score = value.getNumericScore() == null
                ? clean(value.getLevel()) : String.valueOf(value.getNumericScore());
        if (certificate != null) {
            return join(certificate, score);
        }
        return join(value.getLanguage(), score);
    }

    private static boolean active(Map<MatchingCriterion, Boolean> active,
            MatchingCriterion criterion) {
        return Boolean.TRUE.equals(active.get(criterion));
    }

    private static double clamp(double value) {
        return Double.isFinite(value)
                ? Math.max(0.0, Math.min(1.0, value)) : 0.0;
    }

    private static String join(String... values) {
        List<String> cleanValues = new ArrayList<>();
        for (String value : values) {
            if (clean(value) != null) {
                cleanValues.add(value.trim());
            }
        }
        return String.join(" | ", cleanValues);
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static void addUnique(List<String> target,
            List<String> values) {
        Set<String> keys = new LinkedHashSet<>();
        for (String current : target) {
            keys.add(normalize(current));
        }
        for (String value : values) {
            String clean = clean(value);
            if (clean != null && keys.add(normalize(clean))) {
                target.add(clean);
            }
        }
    }

    private static <T> List<T> safe(List<T> values) {
        return values == null ? List.of() : values;
    }

    /** Maximum-weight one-to-one assignment with optional unmatched rows. */
    private static List<EvidenceEdge> maximumAssignment(
            List<String> requirements, List<String> evidence,
            List<EvidenceEdge> edges) {
        int size = Math.max(requirements.size(), evidence.size());
        if (size == 0 || edges.isEmpty()) {
            return List.of();
        }
        Map<String, EvidenceEdge> byPair = new LinkedHashMap<>();
        for (EvidenceEdge edge : edges) {
            String key = pairKey(edge.requirement, edge.evidence);
            EvidenceEdge current = byPair.get(key);
            if (current == null || edge.assignmentWeight()
                    > current.assignmentWeight()) {
                byPair.put(key, edge);
            }
        }

        double[][] weights = new double[size][size];
        for (int row = 0; row < requirements.size(); row++) {
            for (int column = 0; column < evidence.size(); column++) {
                EvidenceEdge edge = byPair.get(pairKey(
                        requirements.get(row), evidence.get(column)));
                weights[row][column] = edge == null
                        ? 0.0 : edge.assignmentWeight();
            }
        }
        int[] columns = hungarianMaximum(weights);
        List<EvidenceEdge> selected = new ArrayList<>();
        for (int row = 0; row < requirements.size(); row++) {
            int column = columns[row];
            if (column < 0 || column >= evidence.size()) {
                continue;
            }
            EvidenceEdge edge = byPair.get(pairKey(
                    requirements.get(row), evidence.get(column)));
            if (edge != null && edge.factor > 0.0) {
                selected.add(edge);
            }
        }
        return selected;
    }

    private static int[] hungarianMaximum(double[][] weights) {
        int size = weights.length;
        double[] u = new double[size + 1];
        double[] v = new double[size + 1];
        int[] p = new int[size + 1];
        int[] way = new int[size + 1];
        for (int row = 1; row <= size; row++) {
            p[0] = row;
            double[] min = new double[size + 1];
            java.util.Arrays.fill(min, Double.POSITIVE_INFINITY);
            boolean[] used = new boolean[size + 1];
            int column0 = 0;
            do {
                used[column0] = true;
                int row0 = p[column0];
                double delta = Double.POSITIVE_INFINITY;
                int column1 = 0;
                for (int column = 1; column <= size; column++) {
                    if (used[column]) {
                        continue;
                    }
                    double cost = 1.00001
                            - weights[row0 - 1][column - 1];
                    double current = cost - u[row0] - v[column];
                    if (current < min[column]) {
                        min[column] = current;
                        way[column] = column0;
                    }
                    if (min[column] < delta) {
                        delta = min[column];
                        column1 = column;
                    }
                }
                for (int column = 0; column <= size; column++) {
                    if (used[column]) {
                        u[p[column]] += delta;
                        v[column] -= delta;
                    } else {
                        min[column] -= delta;
                    }
                }
                column0 = column1;
            } while (p[column0] != 0);
            do {
                int column1 = way[column0];
                p[column0] = p[column1];
                column0 = column1;
            } while (column0 != 0);
        }
        int[] assignment = new int[size];
        java.util.Arrays.fill(assignment, -1);
        for (int column = 1; column <= size; column++) {
            if (p[column] > 0) {
                assignment[p[column] - 1] = column - 1;
            }
        }
        return assignment;
    }

    private static String pairKey(String requirement, String evidence) {
        return requirement + '\u0000' + evidence;
    }

    private static final class EvidenceEdge {
        private final String requirement;
        private final String evidence;
        private final EvidenceSource source;
        private final MatchMethod method;
        private final SkillRelationLevel relation;
        private final double factor;
        private final Double confidence;
        private final String reason;

        private EvidenceEdge(String requirement, String evidence,
                EvidenceSource source, MatchMethod method,
                SkillRelationLevel relation, double factor,
                Double confidence, String reason) {
            this.requirement = requirement;
            this.evidence = evidence;
            this.source = source;
            this.method = method;
            this.relation = relation;
            this.factor = clamp(factor);
            this.confidence = confidence;
            this.reason = reason;
        }

        private static EvidenceEdge direct(String requirement,
                String evidence, EvidenceSource source,
                DirectMatchType type) {
            return code(requirement, evidence, source, method(type),
                    type == DirectMatchType.ALIAS
                            ? "Java synonym/alias rule confirmed the match."
                            : "Java exact matching confirmed the evidence.");
        }

        private static EvidenceEdge code(String requirement,
                String evidence, EvidenceSource source, MatchMethod method,
                String reason) {
            return new EvidenceEdge(requirement, evidence, source, method,
                    SkillRelationLevel.EQUIVALENT, 1.0, null, reason);
        }

        private double assignmentWeight() {
            double methodTieBreak = method == MatchMethod.CODE_EXACT
                    ? 0.000002 : method == MatchMethod.CODE_SYNONYM
                            || method == MatchMethod.CODE_NUMERIC_COMPARE
                                    ? 0.000001 : 0.0;
            return factor + methodTieBreak;
        }

        private RelatedSkillMatch toEvidence(MatchingCriterion criterion) {
            return new RelatedSkillMatch(criterion, requirement, evidence,
                    source, method, relation, factor, confidence, reason);
        }
    }

    private static final class CriterionState {
        private final MatchingCriterion criterion;
        private final List<String> requirements;
        private final List<String> semanticEvidence;
        private final EvidenceSource source;
        private final List<EvidenceEdge> directEdges = new ArrayList<>();
        private final Map<String, RelatedSkillMatch> results
                = new LinkedHashMap<>();
        private boolean semanticPrepared;

        private CriterionState(MatchingCriterion criterion,
                List<String> requirements, List<String> semanticEvidence,
                EvidenceSource source) {
            this.criterion = criterion;
            this.requirements = new ArrayList<>();
            addUnique(this.requirements, requirements);
            this.semanticEvidence = new ArrayList<>();
            addUnique(this.semanticEvidence, semanticEvidence);
            this.source = source;
        }

        private void put(String requirement, RelatedSkillMatch evidence) {
            results.put(requirement, evidence);
        }

        private void setDirectEdges(List<EvidenceEdge> edges) {
            directEdges.clear();
            directEdges.addAll(edges);
        }

        private void prepareForSemantic() {
            if (semanticPrepared) {
                return;
            }
            semanticPrepared = true;
            List<String> availableRequirements = new ArrayList<>();
            for (String requirement : requirements) {
                if (!results.containsKey(requirement)) {
                    availableRequirements.add(requirement);
                }
            }
            List<EvidenceEdge> selected = maximumAssignment(
                    availableRequirements, semanticEvidence, directEdges);
            if (selected.size() == availableRequirements.size()) {
                applyEdges(directEdges);
            }
        }

        private List<String> semanticRequirements() {
            prepareForSemantic();
            List<String> values = new ArrayList<>();
            if (semanticEvidence.isEmpty()) {
                return values;
            }
            for (String requirement : requirements) {
                if (!results.containsKey(requirement)) {
                    values.add(requirement);
                }
            }
            return values;
        }

        private List<String> semanticEvidence() {
            return semanticRequirements().isEmpty()
                    ? List.of() : new ArrayList<>(semanticEvidence);
        }

        private void applySemantic(List<MatchItem> items,
                boolean languageGuard) {
            List<EvidenceEdge> edges = new ArrayList<>(directEdges);
            for (MatchItem item : items) {
                SkillRelationLevel relation = parseRelation(item.getRelation());
                if (languageGuard && isConclusiveCertificateMismatch(
                        item.getJdRequirement(), item.getBestCvEvidence())) {
                    relation = SkillRelationLevel.NONE;
                } else if (languageGuard
                        && relation == SkillRelationLevel.EQUIVALENT
                        && isCertificateRequirement(item.getJdRequirement())) {
                    relation = SkillRelationLevel.STRONG;
                }
                edges.add(new EvidenceEdge(item.getJdRequirement(),
                        item.getBestCvEvidence(),
                        sourceFor(item.getBestCvEvidence()),
                        semanticMethod(relation), relation,
                        relation.getRatio(), item.getConfidence(),
                        item.getReason()));
            }
            applyEdges(edges);
            resolveWithoutSemantic();
        }

        private void applyEdges(List<EvidenceEdge> edges) {
            List<String> availableRequirements = new ArrayList<>();
            for (String requirement : requirements) {
                if (!results.containsKey(requirement)) {
                    availableRequirements.add(requirement);
                }
            }
            List<EvidenceEdge> selected = maximumAssignment(
                    availableRequirements, semanticEvidence, edges);
            Set<String> consumedEvidence = new LinkedHashSet<>();
            for (EvidenceEdge edge : selected) {
                put(edge.requirement, edge.toEvidence(criterion));
                consumedEvidence.add(edge.evidence);
            }
            semanticEvidence.removeIf(consumedEvidence::contains);
        }

        private EvidenceSource sourceFor(String evidence) {
            if (criterion == MatchingCriterion.LANGUAGE) {
                return isCertificateRequirement(evidence)
                        ? EvidenceSource.LANGUAGE_CERTIFICATE
                        : EvidenceSource.LANGUAGE_LEVEL;
            }
            return source;
        }

        private void resolveWithoutSemantic() {
            for (String requirement : requirements) {
                results.computeIfAbsent(requirement,
                        key -> new RelatedSkillMatch(criterion, key, null,
                                source, MatchMethod.GEMINI_NONE,
                                SkillRelationLevel.NONE, 0.0, null,
                                "No matching evidence exists in the allowed CV section."));
            }
        }

        private double rawRatio() {
            if (requirements.isEmpty()) {
                return 0.0;
            }
            return clamp(requirements.stream()
                    .map(results::get)
                    .filter(value -> value != null)
                    .mapToDouble(RelatedSkillMatch::getFactor).sum()
                    / requirements.size());
        }

        private List<RelatedSkillMatch> evidence() {
            return new ArrayList<>(results.values());
        }

        private List<String> fullMatches() {
            List<String> values = new ArrayList<>();
            for (String requirement : requirements) {
                RelatedSkillMatch result = results.get(requirement);
                if (result != null && result.getFactor() >= 0.9999) {
                    values.add(requirement);
                }
            }
            return values;
        }

        private List<String> gaps() {
            List<String> values = new ArrayList<>();
            for (String requirement : requirements) {
                RelatedSkillMatch result = results.get(requirement);
                if (result == null || result.getFactor() < 0.9999) {
                    values.add(requirement);
                }
            }
            return values;
        }
    }

    private static final class ExperienceState {
        private final String id;
        private final WorkExperienceApply value;
        private final String jdRequirement;
        private boolean unresolved;
        private double factor;
        private RelatedSkillMatch evidence;
        private LocalDate start;
        private LocalDate endExclusive;

        private ExperienceState(String id, WorkExperienceApply value,
                String jdRequirement) {
            this.id = id;
            this.value = value;
            this.jdRequirement = clean(jdRequirement) == null
                    ? "Relevant work experience" : jdRequirement;
        }

        private void resolve(double factor, MatchMethod method,
                String cvEvidence, String reason) {
            resolve(factor, method, cvEvidence, reason,
                    factor >= 1.0 ? SkillRelationLevel.EQUIVALENT
                            : SkillRelationLevel.NONE, null);
        }

        private void resolve(double factor, MatchMethod method,
                String cvEvidence, String reason,
                SkillRelationLevel relation, Double confidence) {
            this.unresolved = false;
            this.factor = clamp(factor);
            this.evidence = new RelatedSkillMatch(
                    MatchingCriterion.EXPERIENCE, jdRequirement, cvEvidence,
                    EvidenceSource.WORK_EXPERIENCE, method, relation,
                    this.factor, confidence, reason);
        }

        private void resolveRange(LocalDate today) {
            if (value.getDateStart() == null) {
                return;
            }
            LocalDate candidateStart = value.getDateStart().toLocalDate();
            LocalDate candidateEnd = value.getDateEnd() == null
                    ? today : value.getDateEnd().toLocalDate();
            if (candidateStart.isAfter(today) || candidateEnd.isBefore(
                    candidateStart)) {
                return;
            }
            if (candidateEnd.isAfter(today)) {
                candidateEnd = today;
            }
            start = candidateStart;
            endExclusive = candidateEnd.plusDays(1);
        }
    }

    private static final class EducationState {
        private final EducationAssessment degree;
        private final List<String> cvMajors;
        private final List<RelatedSkillMatch> evidence = new ArrayList<>();
        private MajorRequirement majorRequirement;
        private boolean directMajorResolved;
        private double majorRatio;

        private EducationState(EducationAssessment degree,
                MajorRequirement majorRequirement, List<String> cvMajors) {
            this.degree = degree;
            this.majorRequirement = majorRequirement;
            this.cvMajors = new ArrayList<>(cvMajors);
            addDegreeEvidence();
        }

        private void addDegreeEvidence() {
            String requirement = degree.getRequiredLevel() == null
                    ? "Education" : degree.getRequiredLevel().getDisplayName();
            EducationEvidence matched = degree.getMatchingEvidence();
            String cvEvidence = matched == null ? null
                    : matched.combinedEvidenceText();
            evidence.add(new RelatedSkillMatch(MatchingCriterion.EDUCATION,
                    requirement, cvEvidence, EvidenceSource.EDUCATION,
                    MatchMethod.CODE_NUMERIC_COMPARE,
                    degree.getRawRatio() >= 1.0
                            ? SkillRelationLevel.EQUIVALENT
                            : degree.getRawRatio() >= 0.5
                                    ? SkillRelationLevel.MODERATE
                                    : SkillRelationLevel.NONE,
                    degree.getRawRatio(), null,
                    "Java compared the structured education level."));
        }

        private void setMajorRequirement(MajorRequirement value) {
            majorRequirement = value;
        }

        private void resolveDirectMajor() {
            if (majorRequirement == null
                    || !majorRequirement.isMajorRequirementFound()) {
                return;
            }
            for (String required : majorRequirement.getRequiredMajors()) {
                for (String candidate : cvMajors) {
                    String left = canonicalMajor(required);
                    String right = canonicalMajor(candidate);
                    if (!left.isEmpty() && left.equals(right)) {
                        MatchMethod method = normalize(required).equals(
                                normalize(candidate))
                                        ? MatchMethod.CODE_EXACT
                                        : MatchMethod.CODE_SYNONYM;
                        evidence.add(new RelatedSkillMatch(
                                MatchingCriterion.EDUCATION, required,
                                candidate, EvidenceSource.EDUCATION, method,
                                SkillRelationLevel.EQUIVALENT, 1.0, null,
                                "Java exact/synonym major rule confirmed the match."));
                        majorRatio = 1.0;
                        directMajorResolved = true;
                        return;
                    }
                }
            }
        }

        private List<String> semanticRequiredMajors() {
            if (majorRequirement == null
                    || !majorRequirement.isMajorRequirementFound()
                    || directMajorResolved || cvMajors.isEmpty()) {
                return List.of();
            }
            return majorRequirement.getRequiredMajors();
        }

        private boolean needsSemanticMajor() {
            return majorRequirement != null
                    && majorRequirement.isMajorRequirementFound()
                    && !directMajorResolved && !cvMajors.isEmpty();
        }

        private void applySemantic(List<EducationMatchItem> values) {
            if (directMajorResolved) {
                return;
            }
            for (EducationMatchItem item : values) {
                SkillRelationLevel relation = parseRelation(item.getRelation());
                RelatedSkillMatch match = new RelatedSkillMatch(
                        MatchingCriterion.EDUCATION, item.getJdMajor(),
                        item.getCvMajor(), EvidenceSource.EDUCATION,
                        semanticMethod(relation), relation,
                        relation.getRatio(), item.getConfidence(),
                        item.getReason());
                evidence.add(match);
                majorRatio = Math.max(majorRatio, match.getFactor());
            }
        }

        private void finish() {
            if (majorRequirement != null
                    && majorRequirement.isMajorRequirementFound()
                    && !directMajorResolved && cvMajors.isEmpty()) {
                evidence.add(new RelatedSkillMatch(
                        MatchingCriterion.EDUCATION,
                        String.join(" / ", majorRequirement.getRequiredMajors()),
                        null, EvidenceSource.EDUCATION,
                        MatchMethod.GEMINI_NONE, SkillRelationLevel.NONE, 0.0,
                        null, "CV does not contain an education major."));
            }
        }

        private double rawRatio() {
            double degreeRatio = clamp(degree.getRawRatio());
            if (majorRequirement == null
                    || !majorRequirement.isMajorRequirementFound()) {
                return degreeRatio;
            }
            return clamp(0.70 * degreeRatio + 0.30 * majorRatio);
        }

        private List<RelatedSkillMatch> evidence() {
            return new ArrayList<>(evidence);
        }
    }

    public static final class Evaluation {
        private final Map<MatchingCriterion, Double> rawRatios;
        private final List<RelatedSkillMatch> evidence;
        private final List<String> matchedTechnical;
        private final List<String> missingTechnical;
        private final List<String> matchedLanguage;
        private final List<String> missingLanguage;
        private final MajorRequirement majorRequirement;
        private final double relevantMonths;
        private final double majorRatio;

        private Evaluation(Map<MatchingCriterion, Double> rawRatios,
                List<RelatedSkillMatch> evidence,
                List<String> matchedTechnical,
                List<String> missingTechnical,
                List<String> matchedLanguage, List<String> missingLanguage,
                MajorRequirement majorRequirement, double relevantMonths,
                double majorRatio) {
            this.rawRatios = new EnumMap<>(rawRatios);
            this.evidence = new ArrayList<>(evidence);
            this.matchedTechnical = new ArrayList<>(matchedTechnical);
            this.missingTechnical = new ArrayList<>(missingTechnical);
            this.matchedLanguage = new ArrayList<>(matchedLanguage);
            this.missingLanguage = new ArrayList<>(missingLanguage);
            this.majorRequirement = majorRequirement;
            this.relevantMonths = relevantMonths;
            this.majorRatio = majorRatio;
        }

        public double getRawRatio(MatchingCriterion criterion) {
            return rawRatios.getOrDefault(criterion, 0.0);
        }
        public List<RelatedSkillMatch> getEvidence() {
            return new ArrayList<>(evidence);
        }
        public List<String> getMatchedTechnical() {
            return new ArrayList<>(matchedTechnical);
        }
        public List<String> getMissingTechnical() {
            return new ArrayList<>(missingTechnical);
        }
        public List<String> getMatchedLanguage() {
            return new ArrayList<>(matchedLanguage);
        }
        public List<String> getMissingLanguage() {
            return new ArrayList<>(missingLanguage);
        }
        public MajorRequirement getMajorRequirement() {
            return majorRequirement;
        }
        public double getRelevantMonths() { return relevantMonths; }
        public double getMajorRatio() { return majorRatio; }
    }
}
