package service.matching;

import enums.JobEducation;
import enums.JobExperience;
import enums.MatchingCriterion;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.CriterionScore;
import model.CriterionWeight;
import model.CvMatchResult;
import model.Job;
import model.JobMatchResult;
import model.Skill;
import model.cv.Certificate;
import model.cv.Cv;
import model.cv.Education;
import model.cv.Project;
import model.cv.WorkExperience;
import model.cvapply.CertificateApply;
import model.cvapply.CvApply;
import model.cvapply.EducationApply;
import model.cvapply.ProjectApply;
import model.cvapply.WorkExperienceApply;
import service.matching.semantic.SemanticSkillRelationClient;
import service.matching.semantic.SkillRelationRequest;
import service.matching.semantic.SkillRelationResponse;
import service.matching.semantic.SkillRelationResponseItem;

/** Standalone regression suite; no database or real Gemini call is used. */
public final class CandidateJobRecommendationParityTest {

    private static final double EPSILON = 0.000001;
    private static final SemanticSkillRelationClient SEMANTIC_MOCK
            = CandidateJobRecommendationParityTest::semanticResponse;

    private CandidateJobRecommendationParityTest() {
    }

    public static void main(String[] args) {
        testOnlyTechnicalActiveWeights();
        testAllFiveCriteriaParity();
        testImportantCriterionParity();
        testInactiveCriterionHasZeroWeight();
        testNoProjectParity();
        testOneProjectParity();
        testTwoProjectsParity();
        testOverlappingExperienceParity();
        testExactAndAliasParity();
        testSemanticStrongModerateWeakNoneParity();
        testNoActiveCriteriaRejected();
        testEducationActivationUsesConfiguredField();
        testStableTieOrdering();
        System.out.println("CandidateJobRecommendationParityTest: 13/13 passed");
    }

    private static void testOnlyTechnicalActiveWeights() {
        Map<MatchingCriterion, Boolean> active = flags(false);
        active.put(MatchingCriterion.TECHNICAL, true);
        Map<MatchingCriterion, CriterionWeight> weights
                = DynamicScoringWeightResolver.resolve(active, flags(false));
        assertDouble(100.0, weights.get(MatchingCriterion.TECHNICAL)
                .getEffectiveWeight(), "technical-only effective weight");
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            if (criterion != MatchingCriterion.TECHNICAL) {
                assertDouble(0.0, weights.get(criterion).getEffectiveWeight(),
                        criterion + " inactive weight");
            }
        }
    }

    private static void testAllFiveCriteriaParity() {
        Scenario scenario = baseScenario("all-five");
        scenario.job.setExperience(JobExperience.TWO_YEARS);
        scenario.job.setEducation(JobEducation.UNIVERSITY);
        scenario.job.setRequirements(
                "Bachelor degree and hands-on project experience required");
        scenario.jobSkills.add(skill("Java", "TECHNICAL"));
        scenario.jobSkills.add(skill("English", "LANGUAGE"));
        scenario.cvSkills.add(skill("Java", "TECHNICAL"));
        scenario.cvSkills.add(skill("English", "LANGUAGE"));
        scenario.experiences.add(experience("exp-1", "2022-01-01",
                "2025-01-01", "Java Developer", "Java backend"));
        scenario.projects.add(project("project-1", "Java API"));
        scenario.projects.add(project("project-2", "Java web service"));
        scenario.educations.add(education("Computer Science"));
        CvMatchResult result = assertParity(scenario);
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            assertTrue(result.getCriterionScore(criterion).isActive(),
                    criterion + " must be active");
        }
    }

    private static void testImportantCriterionParity() {
        Scenario scenario = completeScenario("important");
        scenario.job.setExperienceImportant(true);
        CvMatchResult result = assertParity(scenario);
        assertTrue(result.isExperienceImportant(),
                "experience must retain important flag");
        assertTrue(result.getExperienceWeight() > 20.0,
                "important experience must receive dynamic weight boost");
    }

    private static void testInactiveCriterionHasZeroWeight() {
        Scenario scenario = baseScenario("inactive");
        scenario.jobSkills.add(skill("Java", "TECHNICAL"));
        scenario.cvSkills.add(skill("Java", "TECHNICAL"));
        CvMatchResult result = assertParity(scenario);
        assertTrue(!result.isExperienceActive(), "experience inactive");
        assertDouble(0.0, result.getExperienceWeight(),
                "inactive experience weight");
        assertTrue(!result.isEducationActive(), "education inactive");
        assertDouble(0.0, result.getEducationWeight(),
                "inactive education weight");
        assertTrue(!result.isLanguageActive(), "language inactive");
        assertDouble(0.0, result.getLanguageWeight(),
                "inactive language weight");
    }

    private static void testNoProjectParity() {
        Scenario scenario = technicalProjectScenario("zero-projects");
        CvMatchResult result = assertParity(scenario);
        assertDouble(0.0, result.getProjectRawMatchRatio(),
                "zero project raw ratio");
    }

    private static void testOneProjectParity() {
        Scenario scenario = technicalProjectScenario("one-project");
        scenario.projects.add(project("project-1", "Java API"));
        CvMatchResult result = assertParity(scenario);
        assertTrue(result.getProjectRawMatchRatio() > 0.0
                && result.getProjectRawMatchRatio() <= 0.5,
                "one project uses half quantity ratio");
    }

    private static void testTwoProjectsParity() {
        Scenario one = technicalProjectScenario("one-project-baseline");
        one.projects.add(project("project-1", "Java API"));
        double oneRatio = assertParity(one).getProjectRawMatchRatio();

        Scenario two = technicalProjectScenario("two-projects");
        two.projects.add(project("project-1", "Java API"));
        two.projects.add(project("project-2", "Java service"));
        double twoRatio = assertParity(two).getProjectRawMatchRatio();
        assertTrue(twoRatio > oneRatio,
                "two projects use full quantity ratio");
    }

    private static void testOverlappingExperienceParity() {
        Scenario scenario = baseScenario("overlap");
        scenario.job.setExperience(JobExperience.FIVE_YEARS);
        scenario.experiences.add(experience("exp-1", "2020-01-01",
                "2022-01-01", "Java Developer", "Java backend"));
        scenario.experiences.add(experience("exp-2", "2021-01-01",
                "2023-01-01", "Java Engineer", "Java platform"));
        CvMatchResult result = assertParity(scenario);
        assertTrue(result.getExperienceRawMatchRatio() > 0.40
                && result.getExperienceRawMatchRatio() < 0.45,
                "overlapping ranges must be merged instead of double-counted");
    }

    private static void testExactAndAliasParity() {
        Scenario scenario = baseScenario("exact-alias");
        scenario.jobSkills.add(skill("Java", "TECHNICAL"));
        scenario.jobSkills.add(skill("JavaScript", "TECHNICAL"));
        scenario.cvSkills.add(skill("Java", "TECHNICAL"));
        scenario.cvSkills.add(skill("JS", "TECHNICAL"));
        CvMatchResult result = assertParity(scenario);
        assertDouble(1.0, result.getTechnicalRawMatchRatio(),
                "exact and alias ratios");
    }

    private static void testSemanticStrongModerateWeakNoneParity() {
        Scenario scenario = baseScenario("semantic-levels");
        scenario.jobSkills.add(skill("SkillStrong", "TECHNICAL"));
        scenario.jobSkills.add(skill("SkillModerate", "TECHNICAL"));
        scenario.jobSkills.add(skill("SkillWeak", "TECHNICAL"));
        scenario.jobSkills.add(skill("SkillNone", "TECHNICAL"));
        scenario.cvSkills.add(skill("EvidenceSkill", "TECHNICAL"));
        CvMatchResult result = assertParity(scenario);
        assertDouble(0.375, result.getTechnicalRawMatchRatio(),
                "semantic Strong/Moderate/Weak/None Java mapping");
    }

    private static void testNoActiveCriteriaRejected() {
        Scenario scenario = baseScenario("no-active");
        assertTrue(JobMatchingCriteria.resolveActive(
                scenario.job, scenario.jobSkills).values().stream()
                .noneMatch(Boolean.TRUE::equals),
                "fixture must have no active criterion");
        try {
            candidateScore(scenario);
            throw new AssertionError("no-active job must be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(JobMatchingCriteria.NO_ACTIVE_CRITERIA_MESSAGE.equals(
                    expected.getMessage()), "clear no-active reason");
        }
    }

    private static void testEducationActivationUsesConfiguredField() {
        Scenario scenario = baseScenario("education-config");
        scenario.job.setRequirements(
                "Bachelor degree in Computer Science is required");
        assertTrue(!JobMatchingCriteria.resolveActive(
                scenario.job, scenario.jobSkills)
                .get(MatchingCriterion.EDUCATION),
                "education keywords must not activate the criterion");

        scenario.job.setRequirements("");
        scenario.job.setEducation(JobEducation.COLLEGE);
        assertTrue(JobMatchingCriteria.resolveActive(
                scenario.job, scenario.jobSkills)
                .get(MatchingCriterion.EDUCATION),
                "configured education requirement must activate criterion");

        scenario.job.setEducationImportant(true);
        scenario.job.setEducation(JobEducation.NO_REQUIREMENT);
        JobMatchingCriteria.normalizeImportance(
                scenario.job, scenario.jobSkills);
        assertTrue(!scenario.job.isEducationImportant(),
                "no-requirement education must clear important flag");
    }

    private static void testStableTieOrdering() {
        assertTrue("Phù hợp cao".equals(
                CandidateJobRecommendationService.resolveMatchLevel(80.0)),
                "80 threshold");
        assertTrue("Phù hợp khá".equals(
                CandidateJobRecommendationService.resolveMatchLevel(65.0)),
                "65 threshold");
        assertTrue("Cân nhắc".equals(
                CandidateJobRecommendationService.resolveMatchLevel(50.0)),
                "50 threshold");
        assertTrue("Cân nhắc thấp".equals(
                CandidateJobRecommendationService.resolveMatchLevel(35.0)),
                "35 threshold");
        assertTrue("Phù hợp thấp".equals(
                CandidateJobRecommendationService.resolveMatchLevel(34.99)),
                "below 35 threshold");
        JobMatchResult older = rankedJob("job-b", 75.0,
                LocalDateTime.of(2025, 1, 1, 0, 0));
        JobMatchResult newerHighId = rankedJob("job-c", 75.0,
                LocalDateTime.of(2025, 2, 1, 0, 0));
        JobMatchResult newerLowId = rankedJob("job-a", 75.0,
                LocalDateTime.of(2025, 2, 1, 0, 0));
        List<JobMatchResult> ranked
                = CandidateJobRecommendationService.rankAndLimit(
                        List.of(older, newerHighId, newerLowId), 3);
        assertTrue("job-a".equals(ranked.get(0).getJobId()),
                "equal score: newest then jobId ascending");
        assertTrue("job-c".equals(ranked.get(1).getJobId()),
                "equal score: deterministic jobId tie-break");
        assertTrue("job-b".equals(ranked.get(2).getJobId()),
                "older job follows newer jobs");
    }

    private static CvMatchResult assertParity(Scenario scenario) {
        CvMatchResult candidate = candidateScore(scenario);
        CvMatchResult recruiter = recruiterScore(scenario);
        assertDouble(recruiter.getTotalScore(), candidate.getTotalScore(),
                scenario.job.getJobId() + " totalScore parity");
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            CriterionScore expected = recruiter.getCriterionScore(criterion);
            CriterionScore actual = candidate.getCriterionScore(criterion);
            assertTrue(expected.isActive() == actual.isActive(),
                    criterion + " active parity");
            assertTrue(expected.isImportant() == actual.isImportant(),
                    criterion + " important parity");
            assertDouble(expected.getEffectiveWeight(),
                    actual.getEffectiveWeight(), criterion + " weight parity");
            assertDouble(expected.getRawMatchRatio(),
                    actual.getRawMatchRatio(), criterion + " raw parity");
            assertDouble(expected.getAdjustedMatchRatio(),
                    actual.getAdjustedMatchRatio(),
                    criterion + " adjusted parity");
            assertDouble(expected.getComponentScore(),
                    actual.getComponentScore(), criterion + " score parity");
        }
        return candidate;
    }

    private static CvMatchResult candidateScore(Scenario scenario) {
        return CandidateJobRecommendationService.scoreSystemCv(
                scenario.job, scenario.cv, scenario.jobSkills,
                scenario.cvSkills, scenario.experiences, scenario.projects,
                scenario.educations, scenario.certificates, SEMANTIC_MOCK);
    }

    private static CvMatchResult recruiterScore(Scenario scenario) {
        CvApply apply = new CvApply();
        apply.setCvId(scenario.cv.getCvId());
        apply.setJobId(scenario.job.getJobId());
        apply.setCandidateId(scenario.cv.getCandidateId());
        apply.setFullName(scenario.cv.getFullName());
        apply.setExpectedJobTitle(scenario.cv.getExpectedJobTitle());
        apply.setCareerObjective(scenario.cv.getCareerObjective());
        return CvMatchingService.calculateRuleBased(scenario.job, apply,
                scenario.jobSkills, scenario.cvSkills,
                applyExperiences(scenario.experiences),
                applyProjects(scenario.projects),
                applyEducations(scenario.educations),
                new ArrayList<CertificateApply>(), SEMANTIC_MOCK);
    }

    private static Scenario baseScenario(String id) {
        Scenario scenario = new Scenario();
        scenario.job.setJobId(id);
        scenario.job.setTitle("Java Developer");
        scenario.job.setDescription("");
        scenario.job.setRequirements("");
        scenario.job.setExperience(JobExperience.NO_EXPERIENCE);
        scenario.cv.setCvId("cv-" + id);
        scenario.cv.setCandidateId("candidate-1");
        scenario.cv.setFullName("Parity Candidate");
        scenario.cv.setExpectedJobTitle("Java Developer");
        scenario.cv.setCareerObjective("Build reliable software");
        return scenario;
    }

    private static Scenario completeScenario(String id) {
        Scenario scenario = baseScenario(id);
        scenario.job.setExperience(JobExperience.TWO_YEARS);
        scenario.job.setEducation(JobEducation.UNIVERSITY);
        scenario.job.setRequirements("Bachelor degree and project delivery");
        scenario.jobSkills.add(skill("Java", "TECHNICAL"));
        scenario.jobSkills.add(skill("English", "LANGUAGE"));
        scenario.cvSkills.add(skill("Java", "TECHNICAL"));
        scenario.cvSkills.add(skill("English", "LANGUAGE"));
        scenario.experiences.add(experience("exp-1", "2021-01-01",
                "2024-01-01", "Java Developer", "Java API"));
        scenario.projects.add(project("project-1", "Java API"));
        scenario.projects.add(project("project-2", "Java platform"));
        scenario.educations.add(education("Information Technology"));
        return scenario;
    }

    private static Scenario technicalProjectScenario(String id) {
        Scenario scenario = baseScenario(id);
        scenario.jobSkills.add(skill("Java", "TECHNICAL"));
        scenario.cvSkills.add(skill("Java", "TECHNICAL"));
        return scenario;
    }

    private static Skill skill(String name, String categoryType) {
        Skill skill = new Skill();
        skill.setName(name);
        skill.setCategoryType(categoryType);
        return skill;
    }

    private static WorkExperience experience(String id, String start,
            String end, String position, String description) {
        return new WorkExperience(id, "cv", LocalDateTime.parse(start + "T00:00:00"),
                LocalDateTime.parse(end + "T00:00:00"), "Company",
                position, description);
    }

    private static Project project(String id, String description) {
        return new Project(id, "cv", null, null, id, "Developer",
                description);
    }

    private static Education education(String major) {
        return new Education("education-1", "cv", null, null,
                "University", major, major);
    }

    private static JobMatchResult rankedJob(String id, double score,
            LocalDateTime createdAt) {
        JobMatchResult result = new JobMatchResult();
        result.setJobId(id);
        result.setMatchScore(score);
        result.setCreatedAt(createdAt);
        return result;
    }

    private static List<WorkExperienceApply> applyExperiences(
            List<WorkExperience> values) {
        List<WorkExperienceApply> result = new ArrayList<>();
        for (WorkExperience value : values) {
            result.add(new WorkExperienceApply(value.getExperienceId(),
                    value.getCvId(), value.getDateStart(), value.getDateEnd(),
                    value.getCompanyName(), value.getPosition(),
                    value.getDescription()));
        }
        return result;
    }

    private static List<ProjectApply> applyProjects(List<Project> values) {
        List<ProjectApply> result = new ArrayList<>();
        for (Project value : values) {
            result.add(new ProjectApply(value.getProjectId(), value.getCvId(),
                    value.getDateStart(), value.getDateEnd(),
                    value.getProjectName(), value.getPosition(),
                    value.getDescription()));
        }
        return result;
    }

    private static List<EducationApply> applyEducations(
            List<Education> values) {
        List<EducationApply> result = new ArrayList<>();
        for (Education value : values) {
            result.add(new EducationApply(value.getEducationId(),
                    value.getCvId(), value.getDateStart(), value.getDateEnd(),
                    value.getSchoolName(), value.getMajor(),
                    value.getDescription()));
        }
        return result;
    }

    private static SkillRelationResponse semanticResponse(
            SkillRelationRequest request) {
        SkillRelationResponse response = new SkillRelationResponse();
        List<SkillRelationResponseItem> items = new ArrayList<>();
        for (String required : request.getRequiredSkills()) {
            String level = semanticLevel(required);
            if ("NONE".equals(level)) {
                continue;
            }
            SkillRelationResponseItem item = new SkillRelationResponseItem();
            item.setRequiredSkill(required);
            item.setRelationLevel(level);
            item.setConfidence(1.0);
            item.setDirectRelatedSkills(request.getCandidateSkills().isEmpty()
                    ? List.of() : List.of(request.getCandidateSkills().get(0)));
            item.setContextEvidence(List.of());
            item.setReason("Deterministic test relation");
            items.add(item);
        }
        response.setSkillMatches(items);
        return response;
    }

    private static String semanticLevel(String required) {
        String value = required == null ? "" : required.toLowerCase();
        if (value.contains("strong")) {
            return "STRONG";
        }
        if (value.contains("moderate")) {
            return "MODERATE";
        }
        if (value.contains("weak")) {
            return "WEAK";
        }
        return "NONE";
    }

    private static Map<MatchingCriterion, Boolean> flags(boolean value) {
        EnumMap<MatchingCriterion, Boolean> result
                = new EnumMap<>(MatchingCriterion.class);
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            result.put(criterion, value);
        }
        return result;
    }

    private static void assertDouble(double expected, double actual,
            String message) {
        if (Math.abs(expected - actual) > EPSILON) {
            throw new AssertionError(message + ": expected=" + expected
                    + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class Scenario {

        private final Job job = new Job();
        private final Cv cv = new Cv();
        private final List<Skill> jobSkills = new ArrayList<>();
        private final List<Skill> cvSkills = new ArrayList<>();
        private final List<WorkExperience> experiences = new ArrayList<>();
        private final List<Project> projects = new ArrayList<>();
        private final List<Education> educations = new ArrayList<>();
        private final List<Certificate> certificates = new ArrayList<>();
    }
}
