package service.matching;

import dal.cvapply.CertificateApplyDAO;
import dal.cvapply.EducationApplyDAO;
import dal.cvapply.ProjectApplyDAO;
import dal.cvapply.WorkExperienceApplyDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import enums.MatchingCriterion;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import model.CvExtractedData;
import model.CvMatchResult;
import model.CriterionScore;
import model.CriterionWeight;
import model.Job;
import model.LanguageData;
import model.ProjectExperienceData;
import model.RelatedSkillMatch;
import model.Skill;
import model.cv.Cv;
import model.cvapply.CertificateApply;
import model.cvapply.CvApply;
import model.cvapply.EducationApply;
import model.cvapply.ProjectApply;
import model.cvapply.WorkExperienceApply;
import service.matching.semantic.GeminiSkillRelationClient;
import service.matching.semantic.SemanticSkillRelationClient;
import service.matching.semantic.SkillProjectEvidence;
import utils.WeaknessConsistencyPolicy;

public class CvMatchingService {

    private static final Logger LOGGER = Logger.getLogger(
            CvMatchingService.class.getName());

    private static final String CATEGORY_TYPE_TECHNICAL = "TECHNICAL";
    private static final String CATEGORY_TYPE_LANGUAGE = "LANGUAGE";
    // Legacy rule-based score scales are retained only to derive raw ratios.
    // Effective component weights always come from DynamicScoringWeightResolver.
    private static final double TECHNICAL_RAW_SCORE_SCALE = 45.0;
    private static final double EXPERIENCE_RAW_SCORE_SCALE = 15.0;
    private static final double PROJECT_RAW_SCORE_SCALE = 15.0;
    private static final double EDUCATION_RAW_SCORE_SCALE = 10.0;
    private static final double LANGUAGE_RAW_SCORE_SCALE = 15.0;

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");

    private static final String[] SOFTWARE_KEYWORDS = {
        "software", "developer", "development", "backend", "frontend",
        "full stack", "web application", "web development", "java",
        "spring", "servlet", "api", "database", "sql"
    };

    private static final String[] COORDINATION_JOB_KEYWORDS = {
        "bridge engineer", "brse", "project leader", "project manager",
        "business analyst", "business analysis"
    };

    private static final String[] COORDINATION_EVIDENCE_KEYWORDS = {
        "bridge engineer", "brse", "project leader", "project manager",
        "business analyst", "business analysis", "japanese customer",
        "client communication", "customer communication",
        "stakeholder management", "requirement gathering",
        "requirements analysis", "project planning", "team leadership"
    };

    private static final String[] COMMON_TECHNOLOGY_NAMES = {
        "Java", "SQL", "MySQL", "SQL Server", "HTML", "CSS", "Bootstrap",
        "JavaScript", "JSP", "Servlet", "Spring Boot", "REST API",
        "Docker", "Git", "Android", "Flutter", "Dart", "Firebase",
        "React", "Node.js", "Python", "C/C++", "Arduino", "RFID",
        "Servo Motor", "Ultrasonic Sensor"
    };

    private static final String[] MOBILE_TITLE_PHRASES = {
        "mobile developer", "mobile engineer",
        "android developer", "android engineer",
        "flutter developer", "flutter engineer",
        "ios developer", "ios engineer",
        "react native developer", "react native engineer"
    };

    private static final String[] MOBILE_BODY_PHRASES = {
        "mobile app development", "mobile application development",
        "develop mobile applications", "develop mobile apps",
        "android application", "android app development",
        "ios application", "ios app development",
        "flutter application", "flutter app development",
        "react native application", "react native app development",
        "phat trien ung dung mobile", "phat trien ung dung di dong"
    };

    private static final Set<String> MOBILE_SPECIFIC_SKILLS = Set.of(
            "android", "flutter", "dart", "firebase", "react native",
            "ios", "swift");
    private static final Set<String> BACKEND_SPECIFIC_SKILLS = Set.of(
            "spring boot", "rest api", "restful api", "docker", "mysql",
            "sql", "node js", "asp.net");
    private static final Set<String> WEB_SPECIFIC_SKILLS = Set.of(
            "html", "css", "javascript", "angular", "react",
            "bootstrap", "jsp", "servlet");

    private final JobDAO jobDAO;
    private final SkillDAO skillDAO;
    private final WorkExperienceApplyDAO workExperienceDAO;
    private final ProjectApplyDAO projectDAO;
    private final EducationApplyDAO educationDAO;
    private final CertificateApplyDAO certificateDAO;
    private final SemanticSkillRelationClient semanticSkillRelationClient;
    private final Map<String, Job> jobCache = new HashMap<>();
    private final Map<String, List<Skill>> jobSkillCache = new HashMap<>();

    /**
     * Khởi tạo dịch vụ so khớp CV với tin tuyển dụng.
     * Hàm tạo các DAO cần thiết để lấy dữ liệu job, kỹ năng,
     * kinh nghiệm, dự án, học vấn và chứng chỉ phục vụ matching.
     */
    public CvMatchingService() {
        this(new GeminiSkillRelationClient());
    }

    public CvMatchingService(
            SemanticSkillRelationClient semanticSkillRelationClient) {
        jobDAO = new JobDAO();
        skillDAO = new SkillDAO();
        workExperienceDAO = new WorkExperienceApplyDAO();
        projectDAO = new ProjectApplyDAO();
        educationDAO = new EducationApplyDAO();
        certificateDAO = new CertificateApplyDAO();
        this.semanticSkillRelationClient = semanticSkillRelationClient;
    }

    /**
     * Tính kết quả phù hợp giữa một CV apply và một tin tuyển dụng.
     * Hàm kiểm tra dữ liệu đầu vào, lấy thông tin job và toàn bộ dữ liệu CV
     * từ database, sau đó gọi bộ quy tắc rule-based để chấm điểm.
     *
     * @param jobId ID của tin tuyển dụng cần so khớp.
     * @param cvApply thông tin CV apply của ứng viên.
     * @return kết quả matching gồm tổng điểm, điểm từng tiêu chí, điểm mạnh,
     * điểm yếu, tóm tắt và khuyến nghị.
     */
    public CvMatchResult match(String jobId, CvApply cvApply) {
        if (jobId == null || jobId.isBlank() || cvApply == null
                || cvApply.getCvId() == null || cvApply.getCvId().isBlank()) {
            throw new IllegalArgumentException(
                    "Dữ liệu CV hoặc tin tuyển dụng không hợp lệ.");
        }

        Job job = getJob(jobId);
        List<Skill> jobSkills = getJobSkills(jobId);
        List<Skill> cvSkills = skillDAO.getSkillsByCvApplyId(cvApply.getCvId());
        List<WorkExperienceApply> experiences
                = workExperienceDAO.getByCvApplyId(cvApply.getCvId());
        List<ProjectApply> projects
                = projectDAO.getByCvApplyId(cvApply.getCvId());
        List<EducationApply> educations
                = educationDAO.getByCvApplyId(cvApply.getCvId());
        List<CertificateApply> certificates
                = certificateDAO.getByCvApplyId(cvApply.getCvId());

        return calculateRuleBased(job, cvApply, jobSkills, cvSkills,
                experiences, projects, educations, certificates,
                semanticSkillRelationClient);
    }

    /**
     * Scores an attached CV from AI-extracted data while keeping the same
     * rule-based scoring engine used for system CVs.
     */
    public CvMatchResult matchExtractedCv(String jobId, CvApply cvApply,
            CvExtractedData extractedData) {
        if (jobId == null || jobId.isBlank() || cvApply == null
                || cvApply.getCvId() == null || cvApply.getCvId().isBlank()) {
            throw new IllegalArgumentException(
                    "Dá»¯ liá»‡u CV hoáº·c tin tuyá»ƒn dá»¥ng khÃ´ng há»£p lá»‡.");
        }

        Job job = getJob(jobId);
        List<Skill> jobSkills = getJobSkills(jobId);
        return matchExtractedCv(job, cvApply, jobSkills, extractedData,
                semanticSkillRelationClient);
    }

    /**
     * Scores already-normalized uploaded CV data without loading or saving an
     * application. Recruiter and candidate preview share this rule-based path.
     */
    public static CvMatchResult matchExtractedCv(Job job, CvApply cvApply,
            List<Skill> jobSkills, CvExtractedData extractedData) {
        return matchExtractedCv(job, cvApply, jobSkills, extractedData,
                new GeminiSkillRelationClient());
    }

    static CvMatchResult matchExtractedCv(Job job, CvApply cvApply,
            List<Skill> jobSkills, CvExtractedData extractedData,
            SemanticSkillRelationClient semanticSkillRelationClient) {
        if (job == null || job.getJobId() == null
                || job.getJobId().isBlank() || cvApply == null
                || cvApply.getCvId() == null || cvApply.getCvId().isBlank()) {
            throw new IllegalArgumentException(
                    "Dữ liệu CV hoặc tin tuyển dụng không hợp lệ.");
        }
        validateExtractedDataForScoring(extractedData);
        ScoringInput scoringInput = convertExtractedDataToScoringInput(
                cvApply.getCvId(), extractedData);
        CvMatchResult result = calculateRuleBased(job, cvApply, jobSkills,
                scoringInput.cvSkills,
                scoringInput.experiences,
                scoringInput.projects,
                scoringInput.educations,
                new ArrayList<>(), semanticSkillRelationClient);
        result.setAiSummary(prefixExtractionSource(
                result.getAiSummary(), extractedData));
        result.setErrorMessage(buildExtractionErrorMessage(extractedData));
        return result;
    }

    /**
     * Scores a candidate-owned system CV with the same rule-based core used
     * by recruiter AI Matching. All supplied data is read-only and no match
     * result is persisted by this method.
     */
    public static CvMatchResult matchSystemCv(Job job, Cv cv,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<model.cv.WorkExperience> experiences,
            List<model.cv.Project> projects,
            List<model.cv.Education> educations,
            List<model.cv.Certificate> certificates) {
        return matchSystemCv(job, cv, jobSkills, cvSkills, experiences,
                projects, educations, certificates,
                new GeminiSkillRelationClient());
    }

    static CvMatchResult matchSystemCv(Job job, Cv cv,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<model.cv.WorkExperience> experiences,
            List<model.cv.Project> projects,
            List<model.cv.Education> educations,
            List<model.cv.Certificate> certificates,
            SemanticSkillRelationClient semanticSkillRelationClient) {
        if (job == null || job.getJobId() == null
                || job.getJobId().isBlank() || cv == null
                || cv.getCvId() == null || cv.getCvId().isBlank()) {
            throw new IllegalArgumentException(
                    "Dữ liệu CV hoặc tin tuyển dụng không hợp lệ.");
        }

        CvApply cvApply = new CvApply();
        cvApply.setCvId(cv.getCvId());
        cvApply.setJobId(job.getJobId());
        cvApply.setCandidateId(cv.getCandidateId());
        cvApply.setFullName(cv.getFullName());
        cvApply.setExpectedJobTitle(cv.getExpectedJobTitle());
        cvApply.setCareerObjective(cv.getCareerObjective());

        return calculateRuleBased(job, cvApply, jobSkills, cvSkills,
                convertSystemExperiences(experiences),
                convertSystemProjects(projects),
                convertSystemEducations(educations),
                convertSystemCertificates(certificates),
                semanticSkillRelationClient);
    }

    private static List<WorkExperienceApply> convertSystemExperiences(
            List<model.cv.WorkExperience> experiences) {
        List<WorkExperienceApply> converted = new ArrayList<>();
        for (model.cv.WorkExperience experience : safeList(experiences)) {
            if (experience == null) {
                continue;
            }
            converted.add(new WorkExperienceApply(
                    experience.getExperienceId(), experience.getCvId(),
                    experience.getDateStart(), experience.getDateEnd(),
                    experience.getCompanyName(), experience.getPosition(),
                    experience.getDescription()));
        }
        return converted;
    }

    private static List<ProjectApply> convertSystemProjects(
            List<model.cv.Project> projects) {
        List<ProjectApply> converted = new ArrayList<>();
        for (model.cv.Project project : safeList(projects)) {
            if (project == null) {
                continue;
            }
            converted.add(new ProjectApply(
                    project.getProjectId(), project.getCvId(),
                    project.getDateStart(), project.getDateEnd(),
                    project.getProjectName(), project.getPosition(),
                    project.getDescription()));
        }
        return converted;
    }

    private static List<EducationApply> convertSystemEducations(
            List<model.cv.Education> educations) {
        List<EducationApply> converted = new ArrayList<>();
        for (model.cv.Education education : safeList(educations)) {
            if (education == null) {
                continue;
            }
            converted.add(new EducationApply(
                    education.getEducationId(), education.getCvId(),
                    education.getDateStart(), education.getDateEnd(),
                    education.getSchoolName(), education.getMajor(),
                    education.getDescription()));
        }
        return converted;
    }

    private static List<CertificateApply> convertSystemCertificates(
            List<model.cv.Certificate> certificates) {
        List<CertificateApply> converted = new ArrayList<>();
        for (model.cv.Certificate certificate : safeList(certificates)) {
            if (certificate == null) {
                continue;
            }
            converted.add(new CertificateApply(
                    certificate.getCertificateId(), certificate.getCvId(),
                    certificate.getIssueDate(), certificate.getName()));
        }
        return converted;
    }

    /**
     * Tính điểm matching bằng bộ quy tắc rule-based từ dữ liệu đã lấy sẵn.
     * Hàm chuẩn hóa dữ liệu job/CV, chấm điểm kỹ năng, kinh nghiệm, dự án,
     * học vấn và ngoại ngữ, rồi tổng hợp thành kết quả matching.
     *
     * @param job thông tin tin tuyển dụng.
     * @param cvApply thông tin CV apply của ứng viên.
     * @param jobSkills danh sách kỹ năng yêu cầu của job.
     * @param cvSkills danh sách kỹ năng có trong CV.
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @param projects danh sách dự án trong CV.
     * @param educations danh sách học vấn trong CV.
     * @param certificates danh sách chứng chỉ trong CV.
     * @return kết quả matching đã chấm điểm và diễn giải.
     */
    static CvMatchResult calculateRuleBased(Job job, CvApply cvApply,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            List<EducationApply> educations,
            List<CertificateApply> certificates) {
        return calculateRuleBased(job, cvApply, jobSkills, cvSkills,
                experiences, projects, educations, certificates,
                new GeminiSkillRelationClient());
    }

    static CvMatchResult calculateRuleBased(Job job, CvApply cvApply,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            List<EducationApply> educations,
            List<CertificateApply> certificates,
            SemanticSkillRelationClient semanticSkillRelationClient) {
        List<Skill> safeJobSkills = safeList(jobSkills);
        List<Skill> safeCvSkills = safeList(cvSkills);
        List<WorkExperienceApply> safeExperiences = safeList(experiences);
        List<ProjectApply> safeProjects = safeList(projects);
        List<EducationApply> safeEducations = safeList(educations);
        SkillCategoryGroups requiredSkillGroups
                = splitSkillsByCategoryType(safeJobSkills);
        SkillCategoryGroups candidateSkillGroups
                = splitSkillsByCategoryType(safeCvSkills);

        Map<MatchingCriterion, Boolean> activeCriteria
                = JobMatchingCriteria.resolveActive(job, safeJobSkills);
        if (activeCriteria.values().stream().noneMatch(Boolean.TRUE::equals)) {
            throw new IllegalArgumentException(
                    JobMatchingCriteria.NO_ACTIVE_CRITERIA_MESSAGE);
        }
        Map<MatchingCriterion, Boolean> importantCriteria
                = JobMatchingCriteria.resolveImportant(job, activeCriteria);
        Map<MatchingCriterion, CriterionWeight> criterionWeights
                = DynamicScoringWeightResolver.resolve(
                        activeCriteria, importantCriteria);

        String jobText = buildJobText(job, safeJobSkills);
        String cvText = buildCvText(cvApply, safeCvSkills, safeExperiences,
                safeProjects, safeEducations, safeList(certificates));

        SkillMatch skillMatch = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.TECHNICAL))
                ? calculateTechnicalSkillScore(
                        cvApply == null ? null : cvApply.getCvId(),
                        Boolean.TRUE.equals(importantCriteria.get(
                                MatchingCriterion.TECHNICAL)),
                        requiredSkillGroups.technicalSkills,
                        candidateSkillGroups.technicalSkills,
                        safeProjects, safeExperiences,
                        semanticSkillRelationClient)
                : new SkillMatch(0.0, new ArrayList<>(),
                        new ArrayList<>(), new ArrayList<>());
        SkillMatch languageMatch;
        LanguageAssessment language;
        if (!Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.LANGUAGE))) {
            languageMatch = new SkillMatch(0.0, new ArrayList<>(),
                    new ArrayList<>(), new ArrayList<>());
            language = new LanguageAssessment(languageMatch, false);
        } else if (!requiredSkillGroups.languageSkills.isEmpty()) {
            languageMatch = calculateLanguageScore(
                    requiredSkillGroups.languageSkills,
                    candidateSkillGroups.languageSkills);
            language = new LanguageAssessment(languageMatch, true);
        } else {
            language = assessLanguage(jobText, cvText);
            languageMatch = language.skillMatch;
        }

        double requiredYears = parseRequiredExperienceYears(
                job == null || job.getExperience() == null
                        ? null : job.getExperience().name());
        double cvYears = calculateExperienceYears(safeExperiences);
        double yearScore = calculateYearScore(
                requiredYears, cvYears, safeExperiences);
        double experienceRelevance = calculateExperienceRelevance(
                jobText, requiredSkillGroups.technicalSkills,
                safeExperiences);
        double experienceBaseScore = yearScore * experienceRelevance;

        double projectRelevance = calculateProjectRelevance(
                jobText, requiredSkillGroups.technicalSkills,
                safeProjects);
        double projectBaseScore = calculateProjectBaseScore(safeProjects)
                * projectRelevance;

        double educationBaseScore = calculateEducationScore(safeEducations);

        EnumMap<MatchingCriterion, CriterionScore> criterionScores
                = new EnumMap<>(MatchingCriterion.class);
        criterionScores.put(MatchingCriterion.TECHNICAL,
                buildCriterionScore(MatchingCriterion.TECHNICAL,
                        ratioForActive(activeCriteria,
                                MatchingCriterion.TECHNICAL,
                                skillMatch.score, TECHNICAL_RAW_SCORE_SCALE),
                        criterionWeights.get(MatchingCriterion.TECHNICAL)));
        criterionScores.put(MatchingCriterion.EXPERIENCE,
                buildCriterionScore(MatchingCriterion.EXPERIENCE,
                        ratioForActive(activeCriteria,
                                MatchingCriterion.EXPERIENCE,
                                experienceBaseScore,
                                EXPERIENCE_RAW_SCORE_SCALE),
                        criterionWeights.get(MatchingCriterion.EXPERIENCE)));
        criterionScores.put(MatchingCriterion.PROJECT,
                buildCriterionScore(MatchingCriterion.PROJECT,
                        ratioForActive(activeCriteria,
                                MatchingCriterion.PROJECT,
                                projectBaseScore,
                                PROJECT_RAW_SCORE_SCALE),
                        criterionWeights.get(MatchingCriterion.PROJECT)));
        criterionScores.put(MatchingCriterion.EDUCATION,
                buildCriterionScore(MatchingCriterion.EDUCATION,
                        ratioForActive(activeCriteria,
                                MatchingCriterion.EDUCATION,
                                educationBaseScore, EDUCATION_RAW_SCORE_SCALE),
                        criterionWeights.get(MatchingCriterion.EDUCATION)));
        criterionScores.put(MatchingCriterion.LANGUAGE,
                buildCriterionScore(MatchingCriterion.LANGUAGE,
                        ratioForActive(activeCriteria,
                                MatchingCriterion.LANGUAGE,
                                language.score, LANGUAGE_RAW_SCORE_SCALE),
                        criterionWeights.get(MatchingCriterion.LANGUAGE)));

        double totalScore = roundScore(Math.min(100.0,
                criterionScores.values().stream()
                        .mapToDouble(CriterionScore::getComponentScore)
                        .sum()));

        CvMatchResult result = new CvMatchResult();
        result.setMatchResultId(UUID.randomUUID().toString());
        result.setCvApplyId(cvApply == null ? null : cvApply.getCvId());
        result.setJobId(job == null ? null : job.getJobId());
        result.setTotalScore(totalScore);
        for (CriterionScore criterionScore : criterionScores.values()) {
            result.setCriterionScore(criterionScore);
        }
        result.setSkillScore(componentScore(criterionScores,
                MatchingCriterion.TECHNICAL));
        result.setExperienceScore(componentScore(criterionScores,
                MatchingCriterion.EXPERIENCE));
        result.setProjectScore(componentScore(criterionScores,
                MatchingCriterion.PROJECT));
        result.setEducationScore(componentScore(criterionScores,
                MatchingCriterion.EDUCATION));
        result.setLanguageScore(componentScore(criterionScores,
                MatchingCriterion.LANGUAGE));
        CriterionScore technicalDiagnostic = criterionScores.get(
                MatchingCriterion.TECHNICAL);
        SemanticMatchingDiagnostics.log(LOGGER,
                "cvApplyId={0}, technicalRawRatio={1}, "
                + "technicalEffectiveWeight={2}, technicalFinalScore={3}",
                cvApply == null ? "UNKNOWN" : cvApply.getCvId(),
                technicalDiagnostic == null ? 0.0
                        : technicalDiagnostic.getRawMatchRatio(),
                technicalDiagnostic == null ? 0.0
                        : technicalDiagnostic.getEffectiveWeight(),
                result.getSkillScore());
        result.setMatchedSkills(buildMatchedSkillText(
                skillMatch, language.skillMatch));
        result.setMissingSkills(buildMissingSkillText(
                skillMatch, language.skillMatch));
        result.setRelatedSkills(skillMatch.related);
        result.setStrengths(buildStrengths(job,
                requiredSkillGroups.technicalSkills,
                candidateSkillGroups.technicalSkills,
                skillMatch, language.skillMatch,
                experienceRelevance, safeExperiences, safeProjects,
                projectRelevance, safeEducations, educationBaseScore,
                activeCriteria));
        String generatedWeaknesses = buildWeaknesses(job,
                requiredSkillGroups.technicalSkills,
                requiredSkillGroups.languageSkills,
                skillMatch, requiredYears, cvYears, experienceRelevance,
                safeExperiences, safeProjects, projectRelevance,
                safeEducations, educationBaseScore, language, jobText,
                activeCriteria);
        result.setWeaknesses(WeaknessConsistencyPolicy.enforce(
                result, generatedWeaknesses));
        result.setAiSummary(buildSummary(totalScore, job,
                requiredSkillGroups.technicalSkills,
                candidateSkillGroups.technicalSkills,
                skillMatch, language.skillMatch, safeExperiences,
                safeProjects, safeEducations, experienceRelevance,
                projectRelevance, language, activeCriteria));
        result.setRecommendation(buildRecommendation(totalScore, language));
        result.setStatus("SUCCESS");
        result.setErrorMessage(null);
        return result;
    }

    /**
     * Lấy thông tin chi tiết của tin tuyển dụng theo ID.
     * Hàm ưu tiên dùng cache nội bộ, nếu chưa có thì đọc từ database.
     *
     * @param jobId ID của tin tuyển dụng.
     * @return thông tin job tương ứng với ID.
     */
    private Job getJob(String jobId) {
        Job job = jobCache.get(jobId);
        if (job == null) {
            job = jobDAO.getJobDetail(jobId);
            if (job == null) {
                throw new IllegalArgumentException(
                        "Không tìm thấy tin tuyển dụng.");
            }
            jobCache.put(jobId, job);
        }
        return job;
    }

    /**
     * Lấy danh sách kỹ năng yêu cầu của một tin tuyển dụng.
     * Hàm ưu tiên dùng cache nội bộ, nếu chưa có thì đọc từ SkillDAO.
     *
     * @param jobId ID của tin tuyển dụng.
     * @return danh sách kỹ năng gắn với job.
     */
    private List<Skill> getJobSkills(String jobId) {
        List<Skill> skills = jobSkillCache.get(jobId);
        if (skills == null) {
            skills = skillDAO.getJobSkills(jobId);
            jobSkillCache.put(jobId, skills);
        }
        return skills;
    }

    /**
     * Converts AI-extracted CV data into the existing rule-based scoring
     * input objects. Soft skills and certificates are intentionally excluded
     * from scoring.
     */
    private static ScoringInput convertExtractedDataToScoringInput(
            String cvApplyId, CvExtractedData extractedData) {
        CvExtractedData safeData = extractedData == null
                ? new CvExtractedData() : extractedData;
        ScoringInput input = new ScoringInput();
        input.cvSkills.addAll(convertTechnicalSkills(
                safeData.getTechnicalSkills()));
        input.cvSkills.addAll(convertLanguageSkills(safeData.getLanguages()));
        input.experiences.addAll(convertExperience(
                cvApplyId, safeData.getYearsOfExperience(),
                safeData.getTechnicalSkills(), safeData.getSummary()));
        input.educations.addAll(convertEducation(
                cvApplyId, safeData.getEducationLevel(),
                safeData.getEducationMajor()));
        input.projects.addAll(convertProjects(
                cvApplyId, safeData.getProjects()));
        return input;
    }

    private static void validateExtractedDataForScoring(
            CvExtractedData extractedData) {
        if (extractedData == null) {
            throw new IllegalArgumentException(
                    "Gemini did not return enough CV data for scoring.");
        }
        if (hasAnyText(extractedData.getTechnicalSkills())
                || hasPositiveExperience(extractedData.getYearsOfExperience())
                || hasAnyProjectEvidence(extractedData.getProjects())
                || trimToNull(extractedData.getEducationLevel()) != null
                || trimToNull(extractedData.getEducationMajor()) != null
                || hasAnyLanguageEvidence(extractedData.getLanguages())) {
            return;
        }
        throw new IllegalArgumentException(
                "Gemini did not return enough CV data for scoring.");
    }

    private static boolean hasPositiveExperience(Double yearsOfExperience) {
        return yearsOfExperience != null && yearsOfExperience > 0.0;
    }

    private static boolean hasAnyText(List<String> values) {
        for (String value : safeList(values)) {
            if (trimToNull(value) != null) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnyProjectEvidence(
            List<ProjectExperienceData> projects) {
        for (ProjectExperienceData project : safeList(projects)) {
            if (project == null) {
                continue;
            }
            if (trimToNull(project.getName()) != null
                    || trimToNull(project.getDescription()) != null
                    || trimToNull(project.getRole()) != null
                    || hasAnyText(project.getTechnologies())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnyLanguageEvidence(
            List<LanguageData> languages) {
        for (LanguageData language : safeList(languages)) {
            if (language == null) {
                continue;
            }
            if (trimToNull(language.getName()) != null
                    || trimToNull(language.getLevel()) != null
                    || trimToNull(language.getEvidence()) != null) {
                return true;
            }
        }
        return false;
    }

    private static String prefixExtractionSource(
            String aiSummary, CvExtractedData extractedData) {
        String extractionSource = trimToNull(extractedData == null
                ? null : extractedData.getExtractionSource());
        if (extractionSource == null) {
            return aiSummary;
        }

        String prefix = "[EXTRACTION_SOURCE=" + extractionSource + "]";
        String normalizedSummary = trimToNull(aiSummary);
        if (normalizedSummary == null) {
            return prefix;
        }
        if (normalizedSummary.startsWith("[EXTRACTION_SOURCE=")) {
            return normalizedSummary;
        }
        return prefix + " " + normalizedSummary;
    }

    private static String buildExtractionErrorMessage(
            CvExtractedData extractedData) {
        return trimToNull(extractedData == null
                ? null : extractedData.getExtractionErrorMessage());
    }

    private static List<Skill> convertTechnicalSkills(List<String> values) {
        List<Skill> skills = new ArrayList<>();
        for (String value : safeList(values)) {
            addSkill(skills, value, CATEGORY_TYPE_TECHNICAL);
        }
        return skills;
    }

    private static List<Skill> convertLanguageSkills(
            List<LanguageData> languages) {
        List<Skill> skills = new ArrayList<>();
        for (LanguageData language : safeList(languages)) {
            String name = trimToNull(language == null
                    ? null : language.getName());
            String level = trimToNull(language == null
                    ? null : language.getLevel());
            addSkill(skills, name, CATEGORY_TYPE_LANGUAGE);
            if (name != null && level != null) {
                addSkill(skills, name + " " + level,
                        CATEGORY_TYPE_LANGUAGE);
            }
        }
        return skills;
    }

    private static void addSkill(List<Skill> skills, String name,
            String categoryType) {
        String normalizedName = trimToNull(name);
        if (normalizedName == null) {
            return;
        }
        Skill skill = new Skill();
        skill.setName(normalizedName);
        skill.setCategoryType(categoryType);
        skills.add(skill);
    }

    private static List<WorkExperienceApply> convertExperience(
            String cvApplyId, Double yearsOfExperience,
            List<String> technicalSkills, String summary) {
        List<WorkExperienceApply> experiences = new ArrayList<>();
        if (yearsOfExperience == null || yearsOfExperience <= 0.0) {
            return experiences;
        }

        long days = Math.max(1L, Math.round(yearsOfExperience * 365.25));
        LocalDateTime end = LocalDate.now().atStartOfDay();
        WorkExperienceApply experience = new WorkExperienceApply();
        experience.setCvId(cvApplyId);
        experience.setDateEnd(end);
        experience.setDateStart(end.minusDays(days));
        experience.setCompanyName("AI extracted experience");
        experience.setPosition("AI extracted role");
        experience.setDescription(joinText(
                summary,
                joinValues(technicalSkills)));
        experiences.add(experience);
        return experiences;
    }

    private static List<EducationApply> convertEducation(String cvApplyId,
            String educationLevel, String educationMajor) {
        List<EducationApply> educations = new ArrayList<>();
        String level = trimToNull(educationLevel);
        String major = trimToNull(educationMajor);
        if (level == null && major == null) {
            return educations;
        }

        EducationApply education = new EducationApply();
        education.setCvId(cvApplyId);
        education.setMajor(major);
        education.setSchoolName("");
        education.setDescription(joinText(level, major));
        educations.add(education);
        return educations;
    }

    private static List<ProjectApply> convertProjects(String cvApplyId,
            List<ProjectExperienceData> projects) {
        List<ProjectApply> projectApplies = new ArrayList<>();
        for (ProjectExperienceData project : safeList(projects)) {
            if (project == null) {
                continue;
            }
            ProjectApply projectApply = new ProjectApply();
            projectApply.setCvId(cvApplyId);
            projectApply.setProjectName(project.getName());
            projectApply.setPosition(project.getRole());
            projectApply.setDescription(joinText(
                    project.getDescription(),
                    joinValues(project.getTechnologies())));
            projectApplies.add(projectApply);
        }
        return projectApplies;
    }

    private static String joinValues(List<String> values) {
        StringBuilder builder = new StringBuilder();
        for (String value : safeList(values)) {
            String normalized = trimToNull(value);
            if (normalized == null) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(normalized);
        }
        return builder.toString();
    }

    // Technical skills are scored only from category_type=TECHNICAL.
    // If the job has no technical requirements, the criterion is treated as
    // not applicable and receives full technical-skill points to avoid
    // divide-by-zero.
    private static SkillMatch calculateTechnicalSkillScore(
            String cvApplyId, boolean requiredSkillsImportant,
            List<Skill> technicalRequiredSkills,
            List<Skill> technicalCandidateSkills,
            List<ProjectApply> projects,
            List<WorkExperienceApply> experiences,
            SemanticSkillRelationClient semanticSkillRelationClient) {
        TechnicalSkillMatchingEngine.Evaluation evaluation
                = TechnicalSkillMatchingEngine.evaluate(
                        cvApplyId, requiredSkillsImportant,
                        skillNames(technicalRequiredSkills),
                        skillNames(technicalCandidateSkills),
                        buildSemanticProjectEvidence(projects),
                        buildSemanticResponsibilityEvidence(experiences),
                        TECHNICAL_RAW_SCORE_SCALE,
                        semanticSkillRelationClient);
        return new SkillMatch(evaluation.getScore(),
                evaluation.getMatchedSkills(), new ArrayList<>(),
                evaluation.getMissingSkills(), evaluation.getRelatedSkills());
    }

    private static List<SkillProjectEvidence> buildSemanticProjectEvidence(
            List<ProjectApply> projects) {
        List<SkillProjectEvidence> evidence = new ArrayList<>();
        for (ProjectApply project : safeList(projects)) {
            if (project == null) {
                continue;
            }
            List<String> descriptions = new ArrayList<>();
            String description = trimToNull(project.getDescription());
            if (description != null) {
                descriptions.add(description);
            }
            String role = trimToNull(project.getPosition());
            if (role != null) {
                descriptions.add("Role: " + role);
            }
            if (!descriptions.isEmpty()) {
                evidence.add(new SkillProjectEvidence(
                        trimToNull(project.getProjectName()), descriptions));
            }
        }
        return evidence;
    }

    private static List<String> buildSemanticResponsibilityEvidence(
            List<WorkExperienceApply> experiences) {
        List<String> evidence = new ArrayList<>();
        for (WorkExperienceApply experience : safeList(experiences)) {
            if (experience == null) {
                continue;
            }
            String description = trimToNull(experience.getDescription());
            if (description != null) {
                evidence.add(description);
            }
        }
        return evidence;
    }

    // Languages are scored only from category_type=LANGUAGE.
    // If the JD has no language requirement, the candidate receives the full
    // Full language raw-score scale because there is no criterion to miss.
    private static SkillMatch calculateLanguageScore(
            List<Skill> languageRequiredSkills,
            List<Skill> languageCandidateSkills) {
        return calculateRequiredSkillRatio(
                languageRequiredSkills,
                languageCandidateSkills,
                LANGUAGE_RAW_SCORE_SCALE);
    }

    private static SkillMatch calculateRequiredSkillRatio(
            List<Skill> requiredSkills,
            List<Skill> candidateSkills,
            double maxScore) {
        Map<String, String> requiredSkillMap = buildUniqueSkillMap(
                requiredSkills);
        Set<String> candidateSkillSet = buildUniqueSkillSet(candidateSkills);

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, String> required
                : requiredSkillMap.entrySet()) {
            if (candidateSkillSet.contains(required.getKey())) {
                matched.add(required.getValue());
            } else {
                missing.add(required.getValue());
            }
        }

        if (requiredSkillMap.isEmpty()) {
            return new SkillMatch(maxScore, matched, new ArrayList<>(),
                    missing);
        }

        double score = (double) matched.size()
                / requiredSkillMap.size() * maxScore;
        return new SkillMatch(score, matched, new ArrayList<>(), missing);
    }

    private static Map<String, String> buildUniqueSkillMap(
            List<Skill> skills) {
        Map<String, String> values = new LinkedHashMap<>();
        for (Skill skill : skills) {
            String normalized = canonicalSkillName(
                    skill == null ? null : skill.getName());
            if (!normalized.isEmpty()) {
                values.putIfAbsent(normalized, skill.getName().trim());
            }
        }
        return values;
    }

    private static Set<String> buildUniqueSkillSet(List<Skill> skills) {
        Set<String> values = new HashSet<>();
        for (Skill skill : skills) {
            String normalized = canonicalSkillName(
                    skill == null ? null : skill.getName());
            if (!normalized.isEmpty()) {
                values.add(normalized);
            }
        }
        return values;
    }

    // category_type from dbo.tb_job_categories is the source of truth.
    // Legacy null/empty/unknown values fall back to TECHNICAL.
    private static String normalizeCategoryType(String categoryType) {
        if (categoryType == null || categoryType.isBlank()) {
            return CATEGORY_TYPE_TECHNICAL;
        }
        String normalized = categoryType.trim().toUpperCase(Locale.ROOT);
        return CATEGORY_TYPE_LANGUAGE.equals(normalized)
                ? CATEGORY_TYPE_LANGUAGE : CATEGORY_TYPE_TECHNICAL;
    }

    // Splits both required JD skills and candidate CV skills by category_type.
    // The engine never infers language/technical buckets from category names.
    private static SkillCategoryGroups splitSkillsByCategoryType(
            List<Skill> skills) {
        List<Skill> technicalSkills = new ArrayList<>();
        List<Skill> languageSkills = new ArrayList<>();
        for (Skill skill : skills) {
            String categoryType = normalizeCategoryType(
                    skill == null ? null : skill.getCategoryType());
            if (CATEGORY_TYPE_LANGUAGE.equals(categoryType)) {
                languageSkills.add(skill);
            } else {
                technicalSkills.add(skill);
            }
        }
        return new SkillCategoryGroups(technicalSkills, languageSkills);
    }

    /**
     * Kiểm tra CV có bằng chứng gián tiếp cho một kỹ năng cụ thể hay không.
     * Hàm dùng các từ khóa nghiệp vụ để nhận diện kỹ năng liên quan một phần
     * khi ứng viên không khai báo trùng tên kỹ năng.
     *
     * @param skillName tên kỹ năng đã chuẩn hóa cần kiểm tra.
     * @param cvText nội dung CV đã chuẩn hóa.
     * @return true nếu CV có bằng chứng liên quan một phần tới kỹ năng.
     */
    private static boolean hasPartialSkillEvidence(String skillName,
            String cvText) {
        switch (skillName) {
            case "web api":
                return containsAny(cvText,
                        "rest api", "restful api", "api development");
            case "business analysis":
            case "business analyst":
                return containsAny(cvText,
                        "requirements analysis", "requirement gathering",
                        "analyze requirements");
            case "project management":
                return containsAny(cvText,
                        "project planning", "sprint planning",
                        "team coordination", "managed project");
            case "bridge engineer":
                return containsAny(cvText,
                        "client communication", "customer communication",
                        "japanese customer");
            default:
                return false;
        }
    }

    /**
     * Chuẩn hóa tên kỹ năng về dạng so sánh thống nhất.
     * Hàm bỏ khoảng trắng thừa, chuyển chữ thường và chuẩn hóa một số ký tự
     * phân tách trong tên kỹ năng.
     *
     * @param skillName tên kỹ năng gốc.
     * @return tên kỹ năng đã chuẩn hóa, hoặc chuỗi rỗng nếu đầu vào null.
     */
    private static String normalizeSkillName(String skillName) {
        if (skillName == null) {
            return "";
        }
        return skillName
                .trim()
                .toLowerCase(Locale.ROOT)
                .replace(".", "")
                .replace("-", " ")
                .replaceAll("\\s+", " ");
    }

    /**
     * Chuyển tên kỹ năng về tên chuẩn dùng trong matching.
     * Hàm chuẩn hóa tên kỹ năng và ánh xạ các alias phổ biến về cùng một tên.
     *
     * @param skillName tên kỹ năng gốc.
     * @return tên kỹ năng chuẩn để so khớp.
     */
    private static String canonicalSkillName(String skillName) {
        return TechnicalSkillMatchingEngine.canonicalSkillName(skillName);
    }

    /**
     * Chuyển yêu cầu kinh nghiệm của job thành số năm kinh nghiệm tối thiểu.
     * Hàm đọc giá trị enum hoặc chuỗi đã chuẩn hóa của job và quy đổi sang
     * số năm dùng để tính điểm kinh nghiệm.
     *
     * @param value giá trị yêu cầu kinh nghiệm của tin tuyển dụng.
     * @return số năm kinh nghiệm yêu cầu.
     */
    private static double parseRequiredExperienceYears(String value) {
        if (value == null || value.isBlank()) {
            return 0.0;
        }

        String normalized = normalizeText(value).replace(' ', '_');
        switch (normalized) {
            case "no_experience":
            case "khong_yeu_cau":
                return 0.0;
            case "under_1_year":
            case "duoi_1_nam":
                return 0.5;
            case "one_year":
            case "1_nam":
                return 1.0;
            case "two_years":
            case "2_nam":
                return 2.0;
            case "three_years":
            case "3_nam":
                return 3.0;
            case "four_years":
            case "4_nam":
                return 4.0;
            case "five_years":
            case "5_nam":
            case "over_5_years":
            case "tren_5_nam":
                return 5.0;
            default:
                return 0.0;
        }
    }

    /**
     * Tính tổng số năm kinh nghiệm hợp lệ của ứng viên.
     * Hàm gom các khoảng thời gian làm việc, bỏ khoảng không hợp lệ và gộp
     * các khoảng chồng lấn để tránh tính trùng thời gian.
     *
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @return tổng số năm kinh nghiệm sau khi gộp khoảng thời gian.
     */
    private static double calculateExperienceYears(
            List<WorkExperienceApply> experiences) {
        List<DateRange> ranges = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (WorkExperienceApply experience : experiences) {
            if (experience == null || experience.getDateStart() == null) {
                continue;
            }
            LocalDate start = experience.getDateStart().toLocalDate();
            LocalDate end = experience.getDateEnd() == null
                    ? today : experience.getDateEnd().toLocalDate();
            if (start.isAfter(today) || end.isBefore(start)) {
                continue;
            }
            if (end.isAfter(today)) {
                end = today;
            }
            ranges.add(new DateRange(start, end));
        }

        ranges.sort(Comparator.comparing(range -> range.start));
        List<DateRange> merged = new ArrayList<>();
        for (DateRange range : ranges) {
            if (merged.isEmpty()) {
                merged.add(range);
                continue;
            }
            DateRange previous = merged.get(merged.size() - 1);
            if (!range.start.isAfter(previous.end.plusDays(1))) {
                if (range.end.isAfter(previous.end)) {
                    previous.end = range.end;
                }
            } else {
                merged.add(range);
            }
        }

        long totalDays = 0;
        for (DateRange range : merged) {
            totalDays += ChronoUnit.DAYS.between(
                    range.start, range.end.plusDays(1));
        }
        return totalDays / 365.25;
    }

    /**
     * Tính điểm số năm kinh nghiệm so với yêu cầu của job.
     * Hàm cho điểm tối đa nếu job không yêu cầu kinh nghiệm, ngược lại tính
     * theo tỷ lệ giữa kinh nghiệm CV và số năm yêu cầu.
     *
     * @param requiredYears số năm kinh nghiệm job yêu cầu.
     * @param cvYears số năm kinh nghiệm tính được từ CV.
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @return điểm kinh nghiệm theo số năm trước khi xét độ liên quan.
     */
    private static double calculateYearScore(double requiredYears,
            double cvYears, List<WorkExperienceApply> experiences) {
        if (requiredYears <= 0.0) {
            return EXPERIENCE_RAW_SCORE_SCALE;
        }
        if (experiences.isEmpty() || cvYears <= 0.0) {
            return 0.0;
        }
        return Math.min(cvYears / requiredYears, 1.0)
                * EXPERIENCE_RAW_SCORE_SCALE;
    }

    /**
     * Đánh giá độ liên quan của kinh nghiệm làm việc với tin tuyển dụng.
     * Hàm so sánh nội dung kinh nghiệm với JD, kỹ năng yêu cầu và các dấu hiệu
     * đặc thù như BrSE, Project Leader hoặc Business Analysis.
     *
     * @param jobText nội dung job đã chuẩn hóa.
     * @param jobSkills danh sách kỹ năng yêu cầu của job.
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @return hệ số liên quan dùng để nhân với điểm kinh nghiệm.
     */
    private static double calculateExperienceRelevance(String jobText,
            List<Skill> jobSkills,
            List<WorkExperienceApply> experiences) {
        if (experiences.isEmpty()) {
            return 1.0;
        }

        String experienceText = buildExperienceText(experiences);
        boolean coordinationJob = containsAny(
                jobText, COORDINATION_JOB_KEYWORDS);
        if (coordinationJob) {
            int coordinationEvidence = countMatches(
                    experienceText, COORDINATION_EVIDENCE_KEYWORDS);
            if (coordinationEvidence >= 2) {
                return 1.0;
            }
            if (coordinationEvidence == 1) {
                return 0.85;
            }
            if (containsAny(experienceText, SOFTWARE_KEYWORDS)) {
                return 0.60;
            }
            return 0.35;
        }

        String normalizedJobTitle = extractNormalizedJobTitle(jobText);
        if (!normalizedJobTitle.isEmpty()
                && experienceText.contains(normalizedJobTitle)) {
            return 1.0;
        }

        int skillOverlap = countSkillEvidence(jobSkills, experienceText);
        if (skillOverlap >= 2) {
            return 0.95;
        }
        if (skillOverlap == 1) {
            return 0.85;
        }
        if (containsAny(jobText, SOFTWARE_KEYWORDS)
                && containsAny(experienceText, SOFTWARE_KEYWORDS)) {
            return 0.70;
        }
        return 0.35;
    }

    /**
     * Tính điểm nền cho phần dự án của CV.
     * Hàm cho điểm theo số lượng dự án, với một dự án nhận một phần điểm và
     * từ hai dự án trở lên nhận điểm nền tối đa.
     *
     * @param projects danh sách dự án trong CV.
     * @return điểm nền của tiêu chí dự án trước khi xét độ liên quan.
     */
    private static double calculateProjectBaseScore(
            List<ProjectApply> projects) {
        if (projects.isEmpty()) {
            return 0.0;
        }
        return projects.size() == 1
                ? PROJECT_RAW_SCORE_SCALE / 2.0
                : PROJECT_RAW_SCORE_SCALE;
    }

    /**
     * Đánh giá độ liên quan của các dự án trong CV với tin tuyển dụng.
     * Hàm so sánh nội dung dự án với JD, kỹ năng yêu cầu và các dấu hiệu vai
     * trò điều phối như BrSE, Project Leader hoặc Business Analysis.
     *
     * @param jobText nội dung job đã chuẩn hóa.
     * @param jobSkills danh sách kỹ năng yêu cầu của job.
     * @param projects danh sách dự án trong CV.
     * @return hệ số liên quan dùng để nhân với điểm nền dự án.
     */
    private static double calculateProjectRelevance(String jobText,
            List<Skill> jobSkills, List<ProjectApply> projects) {
        if (projects.isEmpty()) {
            return 0.0;
        }

        String projectText = buildProjectText(projects);
        boolean coordinationJob = containsAny(
                jobText, COORDINATION_JOB_KEYWORDS);
        if (coordinationJob) {
            int coordinationEvidence = countMatches(
                    projectText, COORDINATION_EVIDENCE_KEYWORDS);
            if (coordinationEvidence >= 2) {
                return 1.0;
            }
            if (coordinationEvidence == 1) {
                return 0.80;
            }
            if (containsAny(projectText, SOFTWARE_KEYWORDS)) {
                return 0.35;
            }
            return 0.20;
        }

        int skillOverlap = countSkillEvidence(jobSkills, projectText);
        if (skillOverlap >= 2) {
            return 0.95;
        }
        if (skillOverlap == 1) {
            return 0.80;
        }
        if (containsAny(jobText, SOFTWARE_KEYWORDS)
                && containsAny(projectText, SOFTWARE_KEYWORDS)) {
            return 0.65;
        }
        return 0.20;
    }

    /**
     * Tính điểm học vấn của ứng viên.
     * Hàm kiểm tra ngành học, trường và mô tả học vấn để nhận diện nền tảng
     * IT/software phù hợp với nghiệp vụ tuyển dụng công nghệ.
     *
     * @param educations danh sách học vấn trong CV.
     * @return điểm học vấn theo mức độ liên quan ngành học.
     */
    private static double calculateEducationScore(
            List<EducationApply> educations) {
        if (educations.isEmpty()) {
            return 0.0;
        }

        String[] itKeywords = {
            "software engineering",
            "computer science",
            "information technology",
            "ky thuat phan mem",
            "cong nghe thong tin",
            "he thong thong tin"
        };

        for (EducationApply education : educations) {
            String content = normalizeText(joinText(
                    education.getMajor(),
                    education.getSchoolName(),
                    education.getDescription()));
            if (containsAny(content, itKeywords)) {
                return EDUCATION_RAW_SCORE_SCALE;
            }
        }
        return EDUCATION_RAW_SCORE_SCALE / 2.0;
    }

    /**
     * Đánh giá tiêu chí ngoại ngữ theo yêu cầu của JD và bằng chứng trong CV.
     * Hàm kiểm tra yêu cầu tiếng Nhật, tiếng Anh, chấm từng ngôn ngữ cần thiết
     * và tổng hợp thành điểm ngoại ngữ.
     *
     * @param jobText nội dung job đã chuẩn hóa.
     * @param cvText nội dung CV đã chuẩn hóa.
     * @return kết quả đánh giá ngoại ngữ gồm điểm và trạng thái bằng chứng.
     */
    private static LanguageAssessment assessLanguage(
            String jobText, String cvText) {
        boolean requiresJapanese = requiresJapanese(jobText);
        boolean requiresEnglish = requiresEnglish(jobText);
        if (!requiresJapanese && !requiresEnglish) {
            return new LanguageAssessment(
                    LANGUAGE_RAW_SCORE_SCALE, false, false, false, false);
        }

        boolean japaneseEvidence = hasJapaneseEvidence(cvText);
        boolean englishEvidence = hasEnglishEvidence(cvText);
        List<Double> languageScores = new ArrayList<>();
        if (requiresJapanese) {
            languageScores.add(calculateJapaneseScore(jobText, cvText));
        }
        if (requiresEnglish) {
            languageScores.add(calculateEnglishScore(cvText));
        }

        double total = 0.0;
        for (Double score : languageScores) {
            total += score;
        }
        double score = languageScores.isEmpty()
                ? LANGUAGE_RAW_SCORE_SCALE : total / languageScores.size();
        return new LanguageAssessment(score, requiresJapanese,
                japaneseEvidence, requiresEnglish, englishEvidence);
    }

    /**
     * Tính điểm tiếng Nhật của ứng viên theo yêu cầu trong JD.
     * Hàm kiểm tra bằng chứng tiếng Nhật và so sánh cấp độ JLPT giữa JD với CV.
     *
     * @param jobText nội dung job đã chuẩn hóa.
     * @param cvText nội dung CV đã chuẩn hóa.
     * @return điểm tiếng Nhật theo mức đáp ứng yêu cầu.
     */
    private static double calculateJapaneseScore(
            String jobText, String cvText) {
        if (!hasJapaneseEvidence(cvText)) {
            return 0.0;
        }

        int requiredLevel = getJapaneseLevel(jobText);
        int candidateLevel = getJapaneseLevel(cvText);
        if (requiredLevel == 0) {
            return candidateLevel > 0 ? 10.0 : 5.0;
        }
        if (candidateLevel == 0) {
            return 5.0;
        }
        if (candidateLevel >= requiredLevel) {
            return 10.0;
        }
        return 6.0;
    }

    /**
     * Tính điểm tiếng Anh của ứng viên từ bằng chứng trong CV.
     * Hàm ưu tiên chứng chỉ như IELTS, TOEIC, TOEFL; nếu chỉ có bằng chứng
     * tiếng Anh chung thì cho điểm một phần.
     *
     * @param cvText nội dung CV đã chuẩn hóa.
     * @return điểm tiếng Anh theo bằng chứng tìm được.
     */
    private static double calculateEnglishScore(String cvText) {
        if (!hasEnglishEvidence(cvText)) {
            return 0.0;
        }
        return containsAny(cvText, "ielts", "toeic", "toefl")
                ? 10.0 : 5.0;
    }

    /**
     * Áp dụng trần tổng điểm cho các trường hợp thiếu tiêu chí trọng yếu.
     * Hàm giới hạn điểm khi CV không khớp kỹ năng chính hoặc thiếu tiếng Nhật
     * trong các job có yêu cầu tiếng Nhật.
     *
     * @param score tổng điểm ban đầu trước khi áp trần.
     * @param skillMatch kết quả so khớp kỹ năng.
     * @param language kết quả đánh giá ngoại ngữ.
     * @return tổng điểm sau khi áp dụng các giới hạn rule-based.
     */
    private static double applyTotalScoreCaps(double score,
            SkillMatch skillMatch, LanguageAssessment language) {
        double cappedScore = score;
        if (skillMatch.score <= 0.0) {
            cappedScore = Math.min(cappedScore, 60.0);
        }
        if (language.requiresLanguage && !language.hasLanguageEvidence) {
            cappedScore = Math.min(cappedScore, 45.0);
            if (skillMatch.directMatchCount == 0) {
                cappedScore = Math.min(cappedScore, 40.0);
            }
        }
        return cappedScore;
    }

    /**
     * Tạo nội dung điểm mạnh của ứng viên từ kết quả matching.
     * Hàm tổng hợp các dấu hiệu tích cực về kỹ năng, kinh nghiệm, dự án và
     * học vấn để recruiter dễ đọc trong kết quả sàng lọc.
     *
     * @param skillMatch kết quả so khớp kỹ năng.
     * @param experienceRelevance hệ số liên quan của kinh nghiệm.
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @param projects danh sách dự án trong CV.
     * @param projectRelevance hệ số liên quan của dự án.
     * @param educationScore điểm học vấn đã tính.
     * @return chuỗi mô tả các điểm mạnh của ứng viên.
     */
    private static String buildStrengths(Job job,
            List<Skill> requiredTechnicalSkills,
            List<Skill> candidateTechnicalSkills,
            SkillMatch skillMatch,
            SkillMatch languageMatch,
            double experienceRelevance,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            double projectRelevance,
            List<EducationApply> educations,
            double educationScore,
            Map<MatchingCriterion, Boolean> activeCriteria) {
        List<String> strengths = new ArrayList<>();
        List<String> requiredTechnical = skillNames(requiredTechnicalSkills);
        List<String> candidateTechnical = skillNames(candidateTechnicalSkills);
        List<String> matchedTechnical = safeList(skillMatch.matched);
        JobProfile profile = buildJobProfile(job, requiredTechnical);

        boolean projectActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.PROJECT));
        boolean educationActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.EDUCATION));
        boolean experienceActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.EXPERIENCE));
        ProjectEvidence projectEvidence = projectActive
                ? findBestProjectEvidence(projects, matchedTechnical,
                        candidateTechnical, requiredTechnical, profile)
                : null;
        if (projectEvidence != null) {
            strengths.add(buildProjectStrength(projectEvidence, profile,
                    projectRelevance));
        }
        if (projectActive && profile.mobileJob) {
            ProjectEvidence iotProject = findFirstProjectByDomain(projects,
                    ProjectDomain.IOT, candidateTechnical);
            if (iotProject != null
                    && (projectEvidence == null
                    || !iotProject.name.equals(projectEvidence.name))) {
                strengths.add("Project " + iotProject.name
                        + " thể hiện khả năng thực hành kỹ thuật và triển khai logic hệ thống thực tế.");
            }
        }

        EducationEvidence educationEvidence = firstEducationEvidence(
                educations);
        if (educationActive && educationEvidence != null
                && educationScore == EDUCATION_RAW_SCORE_SCALE) {
            strengths.add("Học vấn " + educationEvidence.describe()
                    + " phù hợp với nền tảng Công nghệ thông tin/Kỹ thuật phần mềm.");
        }

        if (experienceActive && !experiences.isEmpty()
                && experienceRelevance >= 0.80) {
            strengths.add("Kinh nghiệm " + describeFirstExperience(experiences)
                    + " liên quan cao tới vai trò đang tuyển.");
        }

        return strengths.isEmpty()
                ? "CV hiện chưa cung cấp đủ bằng chứng cụ thể để xác định điểm mạnh nổi bật so với JD."
                : String.join("\n", limitList(strengths, 4));
    }

    /**
     * Tạo nội dung điểm yếu hoặc khoảng thiếu của ứng viên.
     * Hàm dựa trên kỹ năng thiếu, kinh nghiệm, dự án, học vấn và ngoại ngữ để
     * diễn giải các rủi ro khi so khớp CV với JD.
     *
     * @param skillMatch kết quả so khớp kỹ năng.
     * @param requiredYears số năm kinh nghiệm job yêu cầu.
     * @param cvYears số năm kinh nghiệm tính được từ CV.
     * @param experienceRelevance hệ số liên quan của kinh nghiệm.
     * @param projects danh sách dự án trong CV.
     * @param projectRelevance hệ số liên quan của dự án.
     * @param educations danh sách học vấn trong CV.
     * @param educationScore điểm học vấn đã tính.
     * @param language kết quả đánh giá ngoại ngữ.
     * @param jobText nội dung job đã chuẩn hóa.
     * @return chuỗi mô tả các điểm yếu hoặc thông tin còn thiếu.
     */
    private static String buildWeaknesses(Job job,
            List<Skill> requiredTechnicalSkills,
            List<Skill> requiredLanguageSkills,
            SkillMatch skillMatch,
            double requiredYears, double cvYears,
            double experienceRelevance,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects, double projectRelevance,
            List<EducationApply> educations, double educationScore,
            LanguageAssessment language, String jobText,
            Map<MatchingCriterion, Boolean> activeCriteria) {
        List<String> weaknesses = new ArrayList<>();
        List<String> requiredTechnical = skillNames(requiredTechnicalSkills);
        JobProfile profile = buildJobProfile(job, requiredTechnical);

        boolean experienceActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.EXPERIENCE));
        boolean projectActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.PROJECT));
        boolean educationActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.EDUCATION));

        if (experienceActive && requiredYears > 0.0
                && cvYears < requiredYears) {
            weaknesses.add("JD yêu cầu khoảng " + formatYears(requiredYears)
                    + " năm kinh nghiệm, trong khi CV chỉ thể hiện khoảng "
                    + formatYears(cvYears)
                    + " năm. Chênh lệch này cần được kiểm tra thêm khi phỏng vấn.");
        }

        if (experienceActive
                && containsAny(jobText, COORDINATION_JOB_KEYWORDS)
                && experienceRelevance < 0.80) {
            weaknesses.add("JD có yêu cầu liên quan đến "
                    + describeCoordinationRequirements(jobText) + ", "
                    + "nhưng CV chưa thể hiện rõ kinh nghiệm thực tế đáp ứng phạm vi trách nhiệm điều phối hoặc trao đổi chuyên môn của vai trò này.");
        } else if (experienceActive && experienceRelevance < 0.50) {
            String experienceEvidence = experiences.isEmpty()
                    ? "CV chưa thể hiện rõ kinh nghiệm làm việc thực tế"
                    : "Kinh nghiệm " + describeFirstExperience(experiences);
            weaknesses.add(experienceEvidence
                    + " có độ liên quan thấp với vai trò "
                    + describeJob(job) + ".");
        }

        if (projectActive && projects.isEmpty()) {
            weaknesses.add("CV chưa thể hiện project để đối chiếu với yêu cầu kỹ thuật "
                    + "và kinh nghiệm thực hành của JD.");
        } else if (projectActive && profile.mobileJob
                && !hasMobileProject(projects)) {
            weaknesses.add("CV chưa thể hiện project mobile phù hợp trực tiếp với "
                    + describeJob(job)
                    + ". Nhà tuyển dụng cần kiểm tra thêm khả năng áp dụng kinh nghiệm dự án hiện có vào yêu cầu phát triển ứng dụng mobile của vị trí.");
        } else if (projectActive && projectRelevance < 0.80
                && !skillMatch.missing.isEmpty()) {
            weaknesses.add("Các project trong CV chưa thể hiện rõ kinh nghiệm thực hành trực tiếp tương ứng với định hướng kỹ thuật của tin tuyển dụng. "
                    + "Nhà tuyển dụng cần kiểm tra thêm khả năng áp dụng kiến thức của ứng viên vào các yêu cầu chuyên môn của vị trí.");
        }

        if (educationActive && educations.isEmpty()) {
            weaknesses.add("CV chưa có dữ liệu học vấn để chứng minh nền tảng chuyên môn.");
        } else if (educationActive
                && educationScore < EDUCATION_RAW_SCORE_SCALE) {
            weaknesses.add("Thông tin học vấn chưa thể hiện rõ chuyên ngành liên quan "
                    + "Công nghệ thông tin/Kỹ thuật phần mềm.");
        }

        if (weaknesses.isEmpty() && !skillMatch.missing.isEmpty()) {
            weaknesses.add("CV chưa có đủ bằng chứng trực tiếp cho một số yêu cầu kỹ thuật chính của JD.");
        }

        return weaknesses.isEmpty()
                ? "Chưa ghi nhận khoảng thiếu đáng kể từ dữ liệu CV hiện có."
                : String.join("\n", limitList(weaknesses, 3));
    }

    /**
     * Tạo phần tóm tắt đánh giá matching cho recruiter.
     * Hàm diễn giải mức phù hợp tổng thể dựa trên tổng điểm và các tiêu chí
     * nổi bật như kỹ năng, kinh nghiệm, dự án và ngoại ngữ.
     *
     * @param totalScore tổng điểm matching đã áp trần và làm tròn.
     * @param skillMatch kết quả so khớp kỹ năng.
     * @param experienceRelevance hệ số liên quan của kinh nghiệm.
     * @param projectRelevance hệ số liên quan của dự án.
     * @param language kết quả đánh giá ngoại ngữ.
     * @return chuỗi tóm tắt đánh giá rule-based.
     */
    private static String buildSummary(double totalScore,
            Job job,
            List<Skill> requiredTechnicalSkills,
            List<Skill> candidateTechnicalSkills,
            SkillMatch skillMatch,
            SkillMatch languageMatch,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            List<EducationApply> educations,
            double experienceRelevance,
            double projectRelevance,
            LanguageAssessment language,
            Map<MatchingCriterion, Boolean> activeCriteria) {
        List<String> candidateTechnical = skillNames(candidateTechnicalSkills);
        List<String> requiredTechnical = skillNames(requiredTechnicalSkills);
        JobProfile profile = buildJobProfile(job, requiredTechnical);
        boolean projectActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.PROJECT));
        boolean educationActive = Boolean.TRUE.equals(
                activeCriteria.get(MatchingCriterion.EDUCATION));
        List<ProjectApply> summaryProjects = projectActive
                ? projects : new ArrayList<>();
        EducationEvidence educationEvidence = educationActive
                ? firstEducationEvidence(educations) : null;

        if (profile.mobileJob) {
            return buildMobileSummary(totalScore, job,
                    educationEvidence, summaryProjects);
        }
        if (profile.backendJob) {
            return buildBackendSummary(totalScore, job, skillMatch,
                    summaryProjects, profile);
        }
        if (profile.javaWebJob || profile.webJob) {
            return buildWebSummary(totalScore, job, skillMatch,
                    summaryProjects, profile);
        }
        return buildGeneralSummary(totalScore, job, skillMatch,
                languageMatch, candidateTechnical, educationEvidence);
    }

    private static List<String> skillNames(List<Skill> skills) {
        return new ArrayList<>(buildUniqueSkillMap(safeList(skills)).values());
    }

    private static String describeJob(Job job) {
        String title = trimToNull(job == null ? null : job.getTitle());
        return title == null ? "vị trí này" : "vị trí " + title;
    }

    private static String describeJobSuffix(Job job) {
        String title = trimToNull(job == null ? null : job.getTitle());
        return title == null ? "này" : "cho vị trí " + title;
    }

    private static String formatRequiredSkillPhrase(List<String> skills) {
        return skills == null || skills.isEmpty()
                ? "của JD"
                : "gồm " + formatList(skills, 7);
    }

    private static String formatList(List<String> values, int maxItems) {
        List<String> normalizedValues = new ArrayList<>();
        for (String value : safeList(values)) {
            addUniqueDisplay(normalizedValues, value);
        }
        if (normalizedValues.isEmpty()) {
            return "chưa có dữ liệu";
        }
        int limit = Math.max(1, maxItems);
        int endIndex = Math.min(normalizedValues.size(), limit);
        String text = String.join(", ",
                normalizedValues.subList(0, endIndex));
        return normalizedValues.size() > limit
                ? text + " và các mục khác" : text;
    }

    private static <T> List<T> limitList(List<T> values, int maxItems) {
        if (values == null || values.size() <= maxItems) {
            return values;
        }
        return new ArrayList<>(values.subList(0, maxItems));
    }

    private static String buildProjectStrength(ProjectEvidence project,
            JobProfile profile, double projectRelevance) {
        String projectLabel = "Project " + project.name;
        if (profile.mobileJob) {
            if (project.domain == ProjectDomain.MOBILE) {
                return projectLabel
                        + " phù hợp trực tiếp với yêu cầu mobile app trong JD.";
            }
            if (project.domain == ProjectDomain.WEB) {
                return projectLabel
                        + " cho thấy nền tảng phát triển ứng dụng, "
                        + "nhưng đây là web project chứ chưa phải mobile project.";
            }
            if (project.domain == ProjectDomain.IOT) {
                return projectLabel
                        + " là project kỹ thuật/IoT, chỉ liên quan gián tiếp đến yêu cầu mobile app.";
            }
        }
        if (profile.javaWebJob || profile.webJob) {
            return projectLabel
                    + " phù hợp trực tiếp với yêu cầu phát triển Java/web trong JD.";
        }
        if (profile.backendJob
                && (project.domain == ProjectDomain.WEB
                || project.domain == ProjectDomain.BACKEND)) {
            return projectLabel
                    + " gần với yêu cầu backend/web trong JD.";
        }
        return projectLabel + ". Nội dung này "
                + indirectRelationText(projectRelevance)
                + " liên quan đến yêu cầu của JD.";
    }

    private static String buildMobileSummary(double totalScore, Job job,
            EducationEvidence educationEvidence,
            List<ProjectApply> projects) {
        StringBuilder summary = new StringBuilder();
        summary.append("Ứng viên ")
                .append(scoreLevelText(totalScore))
                .append(" với ")
                .append(describeJob(job));
        if (educationEvidence != null) {
            summary.append(" và có nền tảng học vấn liên quan");
        }
        if (!hasMobileProject(projects)) {
            summary.append(", nhưng các project hiện tại chưa thể hiện rõ kinh nghiệm phát triển ứng dụng mobile. ");
        } else {
            summary.append(" và đã có project thể hiện kinh nghiệm phát triển ứng dụng mobile. ");
        }
        summary.append("Nhà tuyển dụng nên xác nhận thêm mức độ tham gia và khả năng áp dụng kinh nghiệm này vào yêu cầu thực tế của vị trí.");
        return summary.toString();
    }

    private static String buildBackendSummary(double totalScore, Job job,
            SkillMatch skillMatch, List<ProjectApply> projects,
            JobProfile profile) {
        ProjectEvidence project = findBestProjectEvidence(projects,
                skillMatch.matched, skillMatch.matched, skillMatch.missing,
                profile);
        StringBuilder summary = new StringBuilder();
        summary.append("Ứng viên ")
                .append(scoreLevelText(totalScore))
                .append(" với ")
                .append(describeJob(job));
        if (project != null && (project.domain == ProjectDomain.BACKEND
                || project.domain == ProjectDomain.WEB)) {
            summary.append("; project ")
                    .append(project.name)
                    .append(" cung cấp bằng chứng thực hành có liên quan");
        } else {
            summary.append("; dữ liệu project hiện chưa thể hiện rõ kinh nghiệm backend trực tiếp");
        }
        summary.append(". ");
        summary.append("Nên xác nhận thêm khả năng áp dụng kinh nghiệm của ứng viên vào yêu cầu thực tế trong phỏng vấn kỹ thuật.");
        return summary.toString();
    }

    private static String buildWebSummary(double totalScore, Job job,
            SkillMatch skillMatch, List<ProjectApply> projects,
            JobProfile profile) {
        ProjectEvidence project = findBestProjectEvidence(projects,
                skillMatch.matched, skillMatch.matched, skillMatch.missing,
                profile);
        StringBuilder summary = new StringBuilder();
        summary.append("Ứng viên ")
                .append(scoreLevelText(totalScore))
                .append(" với ")
                .append(describeJob(job));
        if (project != null && project.domain == ProjectDomain.WEB) {
            summary.append("; project ")
                    .append(project.name)
                    .append(" cung cấp bằng chứng thực hành có liên quan");
        } else {
            summary.append("; dữ liệu project hiện chưa thể hiện rõ kinh nghiệm web trực tiếp");
        }
        summary.append(". ");
        summary.append("Nhà tuyển dụng nên xác nhận thêm khả năng áp dụng kinh nghiệm của ứng viên vào yêu cầu thực tế trong phỏng vấn kỹ thuật.");
        return summary.toString();
    }

    private static String buildGeneralSummary(double totalScore, Job job,
            SkillMatch skillMatch, SkillMatch languageMatch,
            List<String> candidateTechnical,
            EducationEvidence educationEvidence) {
        List<String> evidence = new ArrayList<>();
        if (!skillMatch.matched.isEmpty()) {
            evidence.add("nền tảng kỹ thuật phù hợp");
        } else if (!candidateTechnical.isEmpty()) {
            evidence.add("nền tảng kỹ thuật liên quan");
        }
        if (!languageMatch.matched.isEmpty()) {
            evidence.add("yêu cầu ngôn ngữ phù hợp");
        }
        if (educationEvidence != null) {
            evidence.add("học vấn " + educationEvidence.describe());
        }

        StringBuilder summary = new StringBuilder();
        summary.append("Ứng viên ")
                .append(scoreLevelText(totalScore))
                .append(" với ")
                .append(describeJob(job));
        if (!evidence.isEmpty()) {
            summary.append(" nhờ ")
                    .append(String.join(", ", evidence));
        }
        summary.append(". ");
        if (!skillMatch.missing.isEmpty()) {
            summary.append("Cần kiểm tra thêm một số yêu cầu kỹ thuật còn thiếu trong phỏng vấn.");
        } else {
            summary.append(recruiterActionText(totalScore, true));
        }
        return summary.toString();
    }

    private static ProjectEvidence findBestProjectEvidence(
            List<ProjectApply> projects,
            List<String> primarySkills,
            List<String> candidateSkills,
            List<String> fallbackSkills,
            JobProfile profile) {
        ProjectEvidence bestEvidence = null;
        int bestScore = -1;
        for (ProjectApply project : safeList(projects)) {
            if (project == null || !hasProjectEvidence(project)) {
                continue;
            }
            List<String> technologies = collectProjectTechnologies(
                    project, primarySkills, candidateSkills, fallbackSkills);
            ProjectDomain domain = classifyProject(project);
            int score = technologies.size()
                    + projectDomainPriority(domain, profile);
            if (trimToNull(project.getProjectName()) != null) {
                score++;
            }
            if (score > bestScore) {
                bestEvidence = new ProjectEvidence(
                        projectNameOrFallback(project), technologies, domain);
                bestScore = score;
            }
        }
        return bestEvidence;
    }

    private static ProjectEvidence findFirstProjectByDomain(
            List<ProjectApply> projects, ProjectDomain domain,
            List<String> skills) {
        for (ProjectApply project : safeList(projects)) {
            if (project == null || classifyProject(project) != domain) {
                continue;
            }
            return new ProjectEvidence(projectNameOrFallback(project),
                    collectProjectTechnologies(project, skills, skills,
                            new ArrayList<>()),
                    domain);
        }
        return null;
    }

    private static boolean hasMobileProject(List<ProjectApply> projects) {
        return findFirstProjectByDomain(projects, ProjectDomain.MOBILE,
                new ArrayList<>()) != null;
    }

    private static List<String> matchedTechnicalOrCandidate(
            SkillMatch skillMatch, List<String> fallbackSkills) {
        return skillMatch == null || skillMatch.matched.isEmpty()
                ? fallbackSkills : skillMatch.matched;
    }

    private static boolean containsCanonicalSkill(List<String> skills,
            String expectedSkill) {
        String expected = canonicalSkillName(expectedSkill);
        for (String skill : safeList(skills)) {
            if (canonicalSkillName(skill).equals(expected)) {
                return true;
            }
        }
        return false;
    }

    private static int projectDomainPriority(ProjectDomain domain,
            JobProfile profile) {
        if (profile.mobileJob) {
            if (domain == ProjectDomain.MOBILE) {
                return 100;
            }
            if (domain == ProjectDomain.WEB) {
                return 30;
            }
            if (domain == ProjectDomain.IOT) {
                return 10;
            }
        }
        if (profile.backendJob) {
            return domain == ProjectDomain.BACKEND
                    || domain == ProjectDomain.WEB ? 60 : 5;
        }
        if (profile.webJob || profile.javaWebJob) {
            return domain == ProjectDomain.WEB ? 60 : 5;
        }
        return domain == ProjectDomain.GENERAL ? 0 : 10;
    }

    private static String describeCoordinationRequirements(String jobText) {
        List<String> roles = new ArrayList<>();
        if (containsAny(jobText, "bridge engineer", "brse")) {
            roles.add("Bridge Engineer/BrSE");
        }
        if (containsKeyword(jobText, "project leader")) {
            roles.add("Project Leader");
        }
        if (containsKeyword(jobText, "project manager")) {
            roles.add("Project Manager");
        }
        if (containsAny(jobText, "business analyst", "business analysis")) {
            roles.add("Business Analysis");
        }
        return roles.isEmpty()
                ? "vai trò điều phối được nêu trong JD"
                : String.join(", ", roles);
    }

    private static JobProfile buildJobProfile(Job job,
            List<String> requiredTechnicalSkills) {
        String titleText = normalizeText(
                job == null ? null : job.getTitle());
        String bodyText = normalizeText(joinText(
                job == null ? null : job.getDescription(),
                job == null ? null : job.getRequirements()));
        List<String> technicalSkills = safeList(requiredTechnicalSkills);

        boolean explicitMobileTitle = containsAny(
                titleText, MOBILE_TITLE_PHRASES);
        boolean explicitMobileBody = containsAny(
                bodyText, MOBILE_BODY_PHRASES);
        boolean mobileSkillEvidence = hasStrongDomainSkillEvidence(
                technicalSkills, MOBILE_SPECIFIC_SKILLS);
        boolean mobile = explicitMobileTitle
                || explicitMobileBody || mobileSkillEvidence;

        boolean explicitBackend = containsAny(titleText,
                "backend", "back end", "server side")
                || containsAny(bodyText,
                        "backend", "back end development",
                        "server side development", "phat trien backend",
                        "xay dung backend");
        boolean backend = explicitBackend || hasStrongDomainSkillEvidence(
                technicalSkills, BACKEND_SPECIFIC_SKILLS);

        boolean explicitWeb = containsAny(titleText,
                "web developer", "web engineer", "frontend developer",
                "front end developer", "full stack developer")
                || containsAny(bodyText,
                        "web application development", "website development",
                        "frontend development", "front end development",
                        "phat trien ung dung web", "phat trien website");
        boolean web = explicitWeb || hasStrongDomainSkillEvidence(
                technicalSkills, WEB_SPECIFIC_SKILLS);
        boolean javaEvidence = containsKeyword(titleText, "java")
                || containsCanonicalSkill(technicalSkills, "Java");
        boolean javaWeb = web && javaEvidence;
        return new JobProfile(mobile, backend, web, javaWeb);
    }

    private static boolean hasStrongDomainSkillEvidence(
            List<String> requiredTechnicalSkills,
            Set<String> domainSkills) {
        Set<String> uniqueSkills = new HashSet<>();
        int domainSkillCount = 0;
        for (String skill : safeList(requiredTechnicalSkills)) {
            String canonicalName = canonicalSkillName(skill);
            if (canonicalName.isEmpty() || !uniqueSkills.add(canonicalName)) {
                continue;
            }
            if (domainSkills.contains(canonicalName)) {
                domainSkillCount++;
            }
        }
        if (uniqueSkills.isEmpty() || domainSkillCount < 2) {
            return false;
        }
        double domainRatio = (double) domainSkillCount / uniqueSkills.size();
        return domainSkillCount >= 3 || domainRatio >= 0.40;
    }

    private static ProjectDomain classifyProject(ProjectApply project) {
        String projectText = normalizeText(joinText(
                project == null ? null : project.getProjectName(),
                project == null ? null : project.getPosition(),
                project == null ? null : project.getDescription()));
        if (containsAny(projectText,
                "mobile", "android", "flutter", "dart", "firebase")) {
            return ProjectDomain.MOBILE;
        }
        if (containsAny(projectText,
                "iot", "arduino", "rfid", "ultrasonic", "servo")) {
            return ProjectDomain.IOT;
        }
        if (containsAny(projectText,
                "web", "website", "jsp", "servlet", "html", "css",
                "bootstrap")) {
            return ProjectDomain.WEB;
        }
        if (containsAny(projectText,
                "backend", "spring boot", "rest api", "api", "mysql",
                "database", "sql")) {
            return ProjectDomain.BACKEND;
        }
        return ProjectDomain.GENERAL;
    }

    private static List<String> collectProjectTechnologies(
            ProjectApply project,
            List<String> primarySkills,
            List<String> candidateSkills,
            List<String> fallbackSkills) {
        String projectText = joinText(
                project.getProjectName(),
                project.getPosition(),
                project.getDescription());
        List<String> technologies = new ArrayList<>();
        addTechnologiesFromPool(technologies, projectText, primarySkills);
        addTechnologiesFromPool(technologies, projectText, candidateSkills);
        addTechnologiesFromPool(technologies, projectText, fallbackSkills);
        for (String technology : COMMON_TECHNOLOGY_NAMES) {
            if (containsKeyword(projectText, technology)) {
                addUniqueDisplay(technologies, technology);
            }
        }
        return technologies;
    }

    private static void addTechnologiesFromPool(List<String> target,
            String projectText, List<String> skills) {
        for (String skill : safeList(skills)) {
            if (containsKeyword(projectText, skill)
                    || hasPartialSkillEvidence(
                            canonicalSkillName(skill), normalizeText(projectText))) {
                addUniqueDisplay(target, skill);
            }
        }
    }

    private static boolean hasProjectEvidence(ProjectApply project) {
        return trimToNull(project.getProjectName()) != null
                || trimToNull(project.getPosition()) != null
                || trimToNull(project.getDescription()) != null;
    }

    private static String projectNameOrFallback(ProjectApply project) {
        String name = trimToNull(project.getProjectName());
        if (name != null) {
            return name;
        }
        String position = trimToNull(project.getPosition());
        return position == null ? "chưa ghi tên" : position;
    }

    private static EducationEvidence firstEducationEvidence(
            List<EducationApply> educations) {
        for (EducationApply education : safeList(educations)) {
            if (education == null) {
                continue;
            }
            String major = trimToNull(education.getMajor());
            String school = trimToNull(education.getSchoolName());
            String description = trimToNull(education.getDescription());
            if (major != null || school != null || description != null) {
                return new EducationEvidence(major, school, description);
            }
        }
        return null;
    }

    private static String describeFirstExperience(
            List<WorkExperienceApply> experiences) {
        for (WorkExperienceApply experience : safeList(experiences)) {
            if (experience == null) {
                continue;
            }
            String position = trimToNull(experience.getPosition());
            String company = trimToNull(experience.getCompanyName());
            String description = trimToNull(experience.getDescription());
            List<String> parts = new ArrayList<>();
            if (position != null) {
                parts.add(position);
            }
            if (company != null) {
                parts.add("tại " + company);
            }
            if (parts.isEmpty() && description != null) {
                parts.add(shorten(description, 120));
            }
            if (!parts.isEmpty()) {
                return String.join(" ", parts);
            }
        }
        return "làm việc trong CV";
    }

    private static String relationText(double relevance) {
        if (relevance >= 0.80) {
            return "phù hợp trực tiếp";
        }
        if (relevance >= 0.50) {
            return "phù hợp một phần";
        }
        return "liên quan gián tiếp";
    }

    private static String indirectRelationText(double relevance) {
        return relevance >= 0.50 ? "một phần" : "gián tiếp";
    }

    private static String scoreLevelText(double totalScore) {
        if (totalScore > 75.0) {
            return "phù hợp cao";
        }
        if (totalScore >= 50.0) {
            return "phù hợp trung bình";
        }
        return "phù hợp thấp";
    }

    private static String recruiterActionText(double totalScore,
            boolean noMajorConcerns) {
        if (totalScore > 75.0) {
            return noMajorConcerns
                    ? "Nhà tuyển dụng nên ưu tiên xem xét và xác nhận thêm trong phỏng vấn kỹ thuật."
                    : "Nhà tuyển dụng nên tiếp tục xem xét, đồng thời kiểm tra kỹ các khoảng thiếu còn lại trong phỏng vấn.";
        }
        if (totalScore >= 50.0) {
            return "Nhà tuyển dụng có thể xem xét nếu vị trí chấp nhận đào tạo thêm, nhưng cần phỏng vấn kỹ các yêu cầu còn thiếu.";
        }
        return "Nhà tuyển dụng nên cân nhắc kỹ và chỉ tiếp tục nếu vị trí chấp nhận đào tạo lại phần kỹ năng trọng tâm.";
    }

    private static String joinSentences(List<String> values) {
        return String.join("; ", values);
    }

    private static void addUniqueDisplay(List<String> values, String value) {
        String normalizedValue = trimToNull(value);
        if (normalizedValue == null) {
            return;
        }
        String key = canonicalSkillName(normalizedValue);
        for (String existing : values) {
            if (canonicalSkillName(existing).equals(key)) {
                return;
            }
        }
        values.add(normalizedValue);
    }

    private static String shorten(String value, int maxLength) {
        String normalized = trimToNull(value);
        if (normalized == null || normalized.length() <= maxLength) {
            return normalized;
        }
        return normalized.substring(0, Math.max(0, maxLength - 3)).trim()
                + "...";
    }

    /**
     * Tạo khuyến nghị tuyển dụng từ tổng điểm matching.
     * Hàm ánh xạ tổng điểm sang nhãn phù hợp và hạ mức khuyến nghị nếu job
     * yêu cầu tiếng Nhật nhưng CV thiếu bằng chứng tiếng Nhật.
     *
     * @param totalScore tổng điểm matching.
     * @param language kết quả đánh giá ngoại ngữ.
     * @return nhãn khuyến nghị cho recruiter.
     */
    private static String buildRecommendation(double totalScore,
            LanguageAssessment language) {
        String recommendation;
        if (totalScore >= 80.0) {
            recommendation = "Phù hợp cao";
        } else if (totalScore >= 65.0) {
            recommendation = "Phù hợp khá";
        } else if (totalScore >= 50.0) {
            recommendation = "Cân nhắc";
        } else if (totalScore >= 35.0) {
            recommendation = "Cân nhắc thấp";
        } else {
            recommendation = "Phù hợp thấp";
        }

        if (language.requiresLanguage
                && !language.hasLanguageEvidence
                && totalScore >= 35.0) {
            return "Cân nhắc thấp";
        }
        return recommendation;
    }

    /**
     * Gom thông tin job thành chuỗi văn bản chuẩn hóa để so khớp.
     * Hàm kết hợp tiêu đề, mô tả, yêu cầu và kỹ năng của job, đồng thời thêm
     * marker tiêu đề để phục vụ kiểm tra độ liên quan.
     *
     * @param job thông tin tin tuyển dụng.
     * @param jobSkills danh sách kỹ năng yêu cầu của job.
     * @return nội dung job đã chuẩn hóa.
     */
    private static String buildJobText(Job job, List<Skill> jobSkills) {
        List<String> values = new ArrayList<>();
        if (job != null) {
            values.add("jobtitle " + nullToEmpty(job.getTitle())
                    + " jobtextend");
            values.add(job.getDescription());
            values.add(job.getRequirements());
        }
        for (Skill skill : jobSkills) {
            if (skill != null) {
                values.add(skill.getName());
            }
        }
        return normalizeText(joinText(values.toArray(new String[0])));
    }

    /**
     * Gom toàn bộ dữ liệu CV thành chuỗi văn bản chuẩn hóa để so khớp.
     * Hàm kết hợp mục tiêu nghề nghiệp, kỹ năng, kinh nghiệm, dự án, học vấn
     * và chứng chỉ để các rule có thể tìm bằng chứng trong CV.
     *
     * @param cvApply thông tin CV apply của ứng viên.
     * @param cvSkills danh sách kỹ năng trong CV.
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @param projects danh sách dự án trong CV.
     * @param educations danh sách học vấn trong CV.
     * @param certificates danh sách chứng chỉ trong CV.
     * @return nội dung CV đã chuẩn hóa.
     */
    private static String buildCvText(CvApply cvApply,
            List<Skill> cvSkills,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            List<EducationApply> educations,
            List<CertificateApply> certificates) {
        List<String> values = new ArrayList<>();
        if (cvApply != null) {
            values.add(cvApply.getExpectedJobTitle());
            values.add(cvApply.getCareerObjective());
        }
        for (Skill skill : cvSkills) {
            if (skill != null) {
                values.add(skill.getName());
            }
        }
        values.add(buildExperienceText(experiences));
        values.add(buildProjectText(projects));
        for (EducationApply education : educations) {
            if (education != null) {
                values.add(education.getMajor());
                values.add(education.getSchoolName());
                values.add(education.getDescription());
            }
        }
        for (CertificateApply certificate : certificates) {
            if (certificate != null) {
                values.add(certificate.getName());
            }
        }
        return normalizeText(joinText(values.toArray(new String[0])));
    }

    /**
     * Gom dữ liệu kinh nghiệm làm việc thành chuỗi văn bản chuẩn hóa.
     * Hàm lấy vị trí, công ty và mô tả công việc để đánh giá độ liên quan với
     * JD và kỹ năng yêu cầu.
     *
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @return nội dung kinh nghiệm đã chuẩn hóa.
     */
    private static String buildExperienceText(
            List<WorkExperienceApply> experiences) {
        List<String> values = new ArrayList<>();
        for (WorkExperienceApply experience : experiences) {
            if (experience != null) {
                values.add(experience.getPosition());
                values.add(experience.getCompanyName());
                values.add(experience.getDescription());
            }
        }
        return normalizeText(joinText(values.toArray(new String[0])));
    }

    /**
     * Gom dữ liệu dự án thành chuỗi văn bản chuẩn hóa.
     * Hàm lấy tên dự án, vai trò và mô tả để đánh giá kinh nghiệm thực hành
     * liên quan đến JD.
     *
     * @param projects danh sách dự án trong CV.
     * @return nội dung dự án đã chuẩn hóa.
     */
    private static String buildProjectText(List<ProjectApply> projects) {
        List<String> values = new ArrayList<>();
        for (ProjectApply project : projects) {
            if (project != null) {
                values.add(project.getProjectName());
                values.add(project.getPosition());
                values.add(project.getDescription());
            }
        }
        return normalizeText(joinText(values.toArray(new String[0])));
    }

    /**
     * Đếm số kỹ năng có bằng chứng xuất hiện trong một đoạn văn bản.
     * Hàm chỉ tính mỗi kỹ năng một lần và chấp nhận cả bằng chứng trùng trực
     * tiếp lẫn bằng chứng liên quan một phần.
     *
     * @param skills danh sách kỹ năng cần kiểm tra.
     * @param text nội dung đã chuẩn hóa để tìm bằng chứng.
     * @return số kỹ năng duy nhất có bằng chứng trong văn bản.
     */
    private static int countSkillEvidence(
            List<Skill> skills, String text) {
        int count = 0;
        Set<String> counted = new HashSet<>();
        for (Skill skill : skills) {
            String normalized = canonicalSkillName(
                    skill == null ? null : skill.getName());
            if (!normalized.isEmpty()
                    && counted.add(normalized)
                    && (containsKeyword(text, normalized)
                    || hasPartialSkillEvidence(normalized, text))) {
                count++;
            }
        }
        return count;
    }

    /**
     * Đếm số từ khóa xuất hiện trong nội dung đã chuẩn hóa.
     * Hàm dùng cho các rule nhận diện dấu hiệu nghiệp vụ như software hoặc
     * vai trò điều phối dự án.
     *
     * @param text nội dung cần kiểm tra.
     * @param keywords danh sách từ khóa cần tìm.
     * @return số lượng từ khóa khớp.
     */
    private static int countMatches(String text, String... keywords) {
        int count = 0;
        for (String keyword : keywords) {
            if (containsKeyword(text, keyword)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Kiểm tra kinh nghiệm hoặc dự án có dấu hiệu liên quan software hay không.
     * Hàm dùng nhóm từ khóa software để hỗ trợ đánh giá độ liên quan trong CV.
     *
     * @param experiences danh sách kinh nghiệm làm việc trong CV.
     * @param projects danh sách dự án trong CV.
     * @return true nếu có bằng chứng software trong kinh nghiệm hoặc dự án.
     */
    private static boolean containsSoftwareEvidence(
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects) {
        return containsAny(buildExperienceText(experiences), SOFTWARE_KEYWORDS)
                || containsAny(buildProjectText(projects), SOFTWARE_KEYWORDS);
    }

    /**
     * Kiểm tra JD có yêu cầu tiếng Nhật hay không.
     * Hàm tìm các từ khóa tiếng Nhật hoặc cấp độ JLPT trong nội dung job.
     *
     * @param jobText nội dung job đã chuẩn hóa.
     * @return true nếu job có yêu cầu tiếng Nhật.
     */
    private static boolean requiresJapanese(String jobText) {
        return containsAny(jobText,
                "japanese", "japanese speaking", "jlpt",
                "tieng nhat", "n1", "n2", "n3");
    }

    /**
     * Kiểm tra CV có bằng chứng tiếng Nhật hay không.
     * Hàm tìm các từ khóa tiếng Nhật hoặc cấp độ JLPT trong nội dung CV.
     *
     * @param cvText nội dung CV đã chuẩn hóa.
     * @return true nếu CV có bằng chứng tiếng Nhật.
     */
    private static boolean hasJapaneseEvidence(String cvText) {
        return containsAny(cvText,
                "japanese", "jlpt", "tieng nhat", "n1", "n2", "n3");
    }

    /**
     * Kiểm tra JD có yêu cầu tiếng Anh hay không.
     * Hàm tìm các từ khóa tiếng Anh trong nội dung job đã chuẩn hóa.
     *
     * @param jobText nội dung job đã chuẩn hóa.
     * @return true nếu job có yêu cầu tiếng Anh.
     */
    private static boolean requiresEnglish(String jobText) {
        return containsAny(jobText,
                "english", "conversational english", "tieng anh");
    }

    /**
     * Kiểm tra CV có bằng chứng tiếng Anh hay không.
     * Hàm tìm từ khóa tiếng Anh và các chứng chỉ phổ biến trong nội dung CV.
     *
     * @param cvText nội dung CV đã chuẩn hóa.
     * @return true nếu CV có bằng chứng tiếng Anh.
     */
    private static boolean hasEnglishEvidence(String cvText) {
        return containsAny(cvText,
                "english", "tieng anh", "ielts", "toeic", "toefl");
    }

    /**
     * Xác định cấp độ tiếng Nhật cao nhất được nhắc đến trong văn bản.
     * Hàm quy đổi JLPT N1, N2, N3 thành thứ hạng số để so sánh yêu cầu với CV.
     *
     * @param text nội dung đã chuẩn hóa cần kiểm tra.
     * @return thứ hạng cấp độ JLPT, trong đó N1 cao nhất và 0 là không có.
     */
    private static int getJapaneseLevel(String text) {
        if (containsKeyword(text, "n1")) {
            return 3;
        }
        if (containsKeyword(text, "n2")) {
            return 2;
        }
        if (containsKeyword(text, "n3")) {
            return 1;
        }
        return 0;
    }

    /**
     * Trích xuất tiêu đề job đã chuẩn hóa từ chuỗi nội dung job.
     * Hàm đọc phần nằm giữa marker tiêu đề để so sánh với kinh nghiệm CV.
     *
     * @param jobText nội dung job đã chuẩn hóa có chứa marker tiêu đề.
     * @return tiêu đề job đã chuẩn hóa, hoặc chuỗi rỗng nếu không tìm thấy.
     */
    private static String extractNormalizedJobTitle(String jobText) {
        int markerIndex = jobText.indexOf("jobtitle ");
        if (markerIndex < 0) {
            return "";
        }
        String rest = jobText.substring(markerIndex + "jobtitle ".length());
        int end = rest.indexOf(" jobtextend ");
        return end < 0 ? rest : rest.substring(0, end);
    }

    /**
     * Tạo chuỗi hiển thị các kỹ năng đã khớp.
     * Hàm kết hợp kỹ năng trùng trực tiếp và kỹ năng liên quan một phần để
     * lưu vào kết quả matching.
     *
     * @param skillMatch kết quả so khớp kỹ năng.
     * @return chuỗi danh sách kỹ năng đã khớp.
     */
    private static String buildMatchedSkillText(SkillMatch technicalMatch,
            SkillMatch languageMatch) {
        List<String> values = new ArrayList<>();
        String technicalText = String.join(", ", technicalMatch.matched);
        if (!technicalText.isBlank()) {
            values.add("Technical matched skills: " + technicalText);
        }
        String languageText = String.join(", ", languageMatch.matched);
        if (!languageText.isBlank()) {
            values.add("Language matched skills: " + languageText);
        }
        return String.join("\n", values);
    }

    private static String buildMissingSkillText(SkillMatch technicalMatch,
            SkillMatch languageMatch) {
        List<String> values = new ArrayList<>();
        String technicalText = String.join(", ", technicalMatch.missing);
        if (!technicalText.isBlank()) {
            values.add("Technical missing skills: " + technicalText);
        }
        String languageText = String.join(", ", languageMatch.missing);
        if (!languageText.isBlank()) {
            values.add("Language missing skills: " + languageText);
        }
        return String.join("\n", values);
    }

    private static String buildLegacyMatchedSkillText(SkillMatch skillMatch) {
        List<String> values = new ArrayList<>(skillMatch.matched);
        for (String partial : skillMatch.partial) {
            values.add(partial + " (liên quan một phần)");
        }
        return String.join(", ", values);
    }

    /**
     * Kiểm tra văn bản có chứa ít nhất một từ khóa trong danh sách hay không.
     * Hàm dùng containsKeyword để so khớp theo nội dung đã chuẩn hóa.
     *
     * @param text nội dung cần kiểm tra.
     * @param keywords danh sách từ khóa cần tìm.
     * @return true nếu có ít nhất một từ khóa khớp.
     */
    private static boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (containsKeyword(text, keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Kiểm tra một từ khóa có xuất hiện trong văn bản sau chuẩn hóa hay không.
     * Hàm thêm khoảng trắng biên để giảm sai lệch khi so khớp từ khóa ngắn.
     *
     * @param text nội dung cần kiểm tra.
     * @param keyword từ khóa cần tìm.
     * @return true nếu từ khóa xuất hiện theo dạng đã chuẩn hóa.
     */
    private static boolean containsKeyword(String text, String keyword) {
        String normalizedText = " " + normalizeText(text) + " ";
        String normalizedKeyword = normalizeText(keyword);
        return !normalizedKeyword.isEmpty()
                && normalizedText.contains(" " + normalizedKeyword + " ");
    }

    /**
     * Chuẩn hóa văn bản để phục vụ so khớp rule-based.
     * Hàm chuyển chữ thường, bỏ dấu tiếng Việt, loại ký tự không cần thiết và
     * rút gọn khoảng trắng.
     *
     * @param value văn bản gốc.
     * @return văn bản đã chuẩn hóa, hoặc chuỗi rỗng nếu đầu vào null.
     */
    private static String normalizeText(String value) {
        if (value == null) {
            return "";
        }
        String normalized = Normalizer.normalize(
                value, Normalizer.Form.NFD).toLowerCase(Locale.ROOT);
        return DIACRITICS.matcher(normalized)
                .replaceAll("")
                .replace('đ', 'd')
                .replaceAll("[^a-z0-9+#.]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }

    /**
     * Ghép nhiều đoạn văn bản thành một chuỗi duy nhất.
     * Hàm bỏ qua giá trị null hoặc rỗng để tạo nội dung đầu vào cho bước
     * chuẩn hóa và so khớp.
     *
     * @param values các đoạn văn bản cần ghép.
     * @return chuỗi đã ghép bằng khoảng trắng.
     */
    private static String joinText(String... values) {
        StringBuilder builder = new StringBuilder();
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                if (builder.length() > 0) {
                    builder.append(' ');
                }
                builder.append(value);
            }
        }
        return builder.toString();
    }

    /**
     * Chuyển giá trị null thành chuỗi rỗng.
     * Hàm giúp ghép text an toàn khi dữ liệu job hoặc CV thiếu trường.
     *
     * @param value chuỗi đầu vào.
     * @return chuỗi gốc nếu khác null, ngược lại là chuỗi rỗng.
     */
    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    /**
     * Định dạng số năm kinh nghiệm để hiển thị trong nhận xét.
     * Hàm bỏ phần thập phân khi số năm là số nguyên, ngược lại giữ một chữ số
     * thập phân.
     *
     * @param years số năm kinh nghiệm.
     * @return chuỗi số năm đã định dạng.
     */
    private static String formatYears(double years) {
        if (years == Math.rint(years)) {
            return String.valueOf((int) years);
        }
        return String.format(Locale.ROOT, "%.1f", years);
    }

    /**
     * Làm tròn điểm matching đến hai chữ số thập phân.
     * Hàm dùng để thống nhất định dạng điểm tổng và điểm từng tiêu chí.
     *
     * @param value điểm cần làm tròn.
     * @return điểm đã làm tròn hai chữ số thập phân.
     */
    private static double roundScore(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static CriterionScore buildCriterionScore(
            MatchingCriterion criterion, double rawMatchRatio,
            CriterionWeight weight) {
        if (weight == null || !weight.isActive()) {
            return new CriterionScore(criterion, 0.0, 0.0, 0.0, 0.0,
                    false, false);
        }
        double raw = clampRatio(rawMatchRatio);
        double adjusted = criterion.isTechnical() || weight.isImportant()
                ? raw : 0.50 + 0.50 * raw;
        BigDecimal component = BigDecimal
                .valueOf(weight.getEffectiveWeight())
                .multiply(BigDecimal.valueOf(adjusted))
                .setScale(8, RoundingMode.HALF_UP);
        return new CriterionScore(criterion, raw, adjusted,
                weight.getEffectiveWeight(), component.doubleValue(), true,
                weight.isImportant());
    }

    private static double ratioForActive(
            Map<MatchingCriterion, Boolean> activeCriteria,
            MatchingCriterion criterion, double baseScore,
            double baseWeight) {
        if (!Boolean.TRUE.equals(activeCriteria.get(criterion))
                || baseWeight <= 0.0) {
            return 0.0;
        }
        return clampRatio(baseScore / baseWeight);
    }

    private static double clampRatio(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }

    private static double componentScore(
            Map<MatchingCriterion, CriterionScore> criterionScores,
            MatchingCriterion criterion) {
        CriterionScore score = criterionScores.get(criterion);
        return score == null ? 0.0
                : roundScore(score.getComponentScore());
    }

    /**
     * Trả về danh sách an toàn để tránh lỗi null trong quá trình matching.
     * Hàm dùng danh sách rỗng khi dữ liệu DAO hoặc đầu vào chưa có giá trị.
     *
     * @param <T> kiểu phần tử trong danh sách.
     * @param values danh sách đầu vào.
     * @return danh sách đầu vào nếu khác null, ngược lại là danh sách rỗng.
     */
    private static <T> List<T> safeList(List<T> values) {
        return values == null ? new ArrayList<>() : values;
    }

    private static final class ProjectEvidence {

        private final String name;
        private final List<String> technologies;
        private final ProjectDomain domain;

        private ProjectEvidence(String name, List<String> technologies,
                ProjectDomain domain) {
            this.name = name;
            this.technologies = technologies == null
                    ? new ArrayList<>() : technologies;
            this.domain = domain == null ? ProjectDomain.GENERAL : domain;
        }

        private String technologyPhrase() {
            return technologies.isEmpty()
                    ? ""
                    : " dùng " + formatList(technologies, 6);
        }
    }

    private enum ProjectDomain {
        MOBILE,
        WEB,
        BACKEND,
        IOT,
        GENERAL
    }

    private static final class JobProfile {

        private final boolean mobileJob;
        private final boolean backendJob;
        private final boolean webJob;
        private final boolean javaWebJob;

        private JobProfile(boolean mobileJob, boolean backendJob,
                boolean webJob, boolean javaWebJob) {
            this.mobileJob = mobileJob;
            this.backendJob = backendJob;
            this.webJob = webJob;
            this.javaWebJob = javaWebJob;
        }
    }

    private static final class EducationEvidence {

        private final String major;
        private final String school;
        private final String description;

        private EducationEvidence(String major, String school,
                String description) {
            this.major = major;
            this.school = school;
            this.description = description;
        }

        private String describe() {
            List<String> parts = new ArrayList<>();
            if (description != null) {
                parts.add(description);
            }
            if (major != null && !containsKeyword(
                    description == null ? "" : description, major)) {
                parts.add(major);
            }
            String detail = parts.isEmpty()
                    ? "liên quan" : String.join(" - ", parts);
            return school == null ? detail : detail + " tại " + school;
        }
    }

    private static final class SkillMatch {

        private final double score;
        private final int directMatchCount;
        private final List<String> matched;
        private final List<String> partial;
        private final List<String> missing;
        private final List<RelatedSkillMatch> related;

        /**
         * Tạo kết quả so khớp kỹ năng cho bộ chấm điểm rule-based.
         * Constructor lưu điểm kỹ năng, danh sách kỹ năng khớp, liên quan một
         * phần và còn thiếu; số kỹ năng khớp trực tiếp được tính từ matched.
         *
         * @param score điểm kỹ năng đã tính.
         * @param matched danh sách kỹ năng khớp trực tiếp.
         * @param partial danh sách kỹ năng có bằng chứng liên quan một phần.
         * @param missing danh sách kỹ năng còn thiếu so với yêu cầu job.
         */
        private SkillMatch(double score, List<String> matched,
                List<String> partial, List<String> missing) {
            this(score, matched, partial, missing, new ArrayList<>());
        }

        private SkillMatch(double score, List<String> matched,
                List<String> partial, List<String> missing,
                List<RelatedSkillMatch> related) {
            this.score = score;
            this.directMatchCount = matched.size();
            this.matched = matched;
            this.partial = partial;
            this.missing = missing;
            this.related = related == null ? new ArrayList<>() : related;
        }
    }

    private static final class LanguageAssessment {

        private final double score;
        private final boolean requiresLanguage;
        private final boolean hasLanguageEvidence;
        private final SkillMatch skillMatch;

        /**
         * Tạo kết quả đánh giá ngoại ngữ cho CV.
         * Constructor lưu điểm ngoại ngữ và trạng thái yêu cầu/bằng chứng cho
         * tiếng Nhật, tiếng Anh trong quá trình matching.
         *
         * @param score điểm ngoại ngữ đã tính.
         * @param requiresJapanese true nếu job yêu cầu tiếng Nhật.
         * @param hasJapaneseEvidence true nếu CV có bằng chứng tiếng Nhật.
         * @param requiresEnglish true nếu job yêu cầu tiếng Anh.
         * @param hasEnglishEvidence true nếu CV có bằng chứng tiếng Anh.
         */
        private LanguageAssessment(SkillMatch skillMatch,
                boolean requiresLanguage) {
            this.score = skillMatch.score;
            this.requiresLanguage = requiresLanguage;
            this.hasLanguageEvidence = !requiresLanguage
                    || skillMatch.directMatchCount > 0;
            this.skillMatch = skillMatch;
        }

        private LanguageAssessment(double score,
                boolean requiresJapanese,
                boolean hasJapaneseEvidence,
                boolean requiresEnglish,
                boolean hasEnglishEvidence) {
            this.score = score;
            this.requiresLanguage = requiresJapanese || requiresEnglish;
            this.hasLanguageEvidence = !this.requiresLanguage
                    || hasJapaneseEvidence || hasEnglishEvidence;
            this.skillMatch = new SkillMatch(score, new ArrayList<>(),
                    new ArrayList<>(), new ArrayList<>());
        }
    }

    private static final class SkillCategoryGroups {

        private final List<Skill> technicalSkills;
        private final List<Skill> languageSkills;

        private SkillCategoryGroups(List<Skill> technicalSkills,
                List<Skill> languageSkills) {
            this.technicalSkills = technicalSkills;
            this.languageSkills = languageSkills;
        }
    }

    private static final class ScoringInput {

        private final List<Skill> cvSkills = new ArrayList<>();
        private final List<WorkExperienceApply> experiences
                = new ArrayList<>();
        private final List<ProjectApply> projects = new ArrayList<>();
        private final List<EducationApply> educations = new ArrayList<>();
    }

    private static final class DateRange {

        private final LocalDate start;
        private LocalDate end;

        /**
         * Tạo khoảng thời gian kinh nghiệm để gộp và tính tổng số năm.
         * Constructor lưu ngày bắt đầu và ngày kết thúc của một giai đoạn làm
         * việc hợp lệ trong CV.
         *
         * @param start ngày bắt đầu kinh nghiệm.
         * @param end ngày kết thúc kinh nghiệm.
         */
        private DateRange(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }
    }
}
