package service.matching;

import dal.cvapply.CertificateApplyDAO;
import dal.cvapply.EducationApplyDAO;
import dal.cvapply.ProjectApplyDAO;
import dal.cvapply.WorkExperienceApplyDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import model.CvMatchResult;
import model.Job;
import model.Skill;
import model.cvapply.CertificateApply;
import model.cvapply.CvApply;
import model.cvapply.EducationApply;
import model.cvapply.ProjectApply;
import model.cvapply.WorkExperienceApply;

public class CvMatchingService {

    private static final double SKILL_WEIGHT = 40.0;
    private static final double EXPERIENCE_WEIGHT = 20.0;
    private static final double PROJECT_WEIGHT = 20.0;
    private static final double EDUCATION_WEIGHT = 10.0;
    private static final double LANGUAGE_WEIGHT = 10.0;
    private static final double MAX_PARTIAL_SKILL_SCORE = 8.0;

    private static final Map<String, String> SKILL_ALIASES = new HashMap<>();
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

    static {
        SKILL_ALIASES.put("js", "javascript");
        SKILL_ALIASES.put("reactjs", "react");
        SKILL_ALIASES.put("react js", "react");
        SKILL_ALIASES.put("nodejs", "node js");
        SKILL_ALIASES.put("sql server", "sql");
    }

    private final JobDAO jobDAO;
    private final SkillDAO skillDAO;
    private final WorkExperienceApplyDAO workExperienceDAO;
    private final ProjectApplyDAO projectDAO;
    private final EducationApplyDAO educationDAO;
    private final CertificateApplyDAO certificateDAO;
    private final Map<String, Job> jobCache = new HashMap<>();
    private final Map<String, List<Skill>> jobSkillCache = new HashMap<>();

    public CvMatchingService() {
        jobDAO = new JobDAO();
        skillDAO = new SkillDAO();
        workExperienceDAO = new WorkExperienceApplyDAO();
        projectDAO = new ProjectApplyDAO();
        educationDAO = new EducationApplyDAO();
        certificateDAO = new CertificateApplyDAO();
    }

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
                experiences, projects, educations, certificates);
    }

    static CvMatchResult calculateRuleBased(Job job, CvApply cvApply,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            List<EducationApply> educations,
            List<CertificateApply> certificates) {
        List<Skill> safeJobSkills = safeList(jobSkills);
        List<Skill> safeCvSkills = safeList(cvSkills);
        List<WorkExperienceApply> safeExperiences = safeList(experiences);
        List<ProjectApply> safeProjects = safeList(projects);
        List<EducationApply> safeEducations = safeList(educations);
        List<CertificateApply> safeCertificates = safeList(certificates);

        String jobText = buildJobText(job, safeJobSkills);
        String cvText = buildCvText(cvApply, safeCvSkills, safeExperiences,
                safeProjects, safeEducations, safeCertificates);

        SkillMatch skillMatch = calculateSkillMatch(
                safeJobSkills, safeCvSkills, cvText);

        double requiredYears = parseRequiredExperienceYears(
                job == null || job.getExperience() == null
                        ? null : job.getExperience().name());
        double cvYears = calculateExperienceYears(safeExperiences);
        double yearScore = calculateYearScore(
                requiredYears, cvYears, safeExperiences);
        double experienceRelevance = calculateExperienceRelevance(
                jobText, safeJobSkills, safeExperiences);
        double experienceScore = yearScore * experienceRelevance;

        double projectRelevance = calculateProjectRelevance(
                jobText, safeJobSkills, safeProjects);
        double projectScore = calculateProjectBaseScore(safeProjects)
                * projectRelevance;

        double educationScore = calculateEducationScore(safeEducations);
        LanguageAssessment language = assessLanguage(jobText, cvText);

        double totalScore = skillMatch.score + experienceScore
                + projectScore + educationScore + language.score;
        totalScore = applyTotalScoreCaps(totalScore, skillMatch, language);
        totalScore = roundScore(totalScore);

        CvMatchResult result = new CvMatchResult();
        result.setMatchResultId(UUID.randomUUID().toString());
        result.setCvApplyId(cvApply == null ? null : cvApply.getCvId());
        result.setJobId(job == null ? null : job.getJobId());
        result.setTotalScore(totalScore);
        result.setSkillScore(roundScore(skillMatch.score));
        result.setExperienceScore(roundScore(experienceScore));
        result.setProjectScore(roundScore(projectScore));
        result.setEducationScore(roundScore(educationScore));
        result.setLanguageScore(roundScore(language.score));
        result.setMatchedSkills(buildMatchedSkillText(skillMatch));
        result.setMissingSkills(String.join(", ", skillMatch.missing));
        result.setStrengths(buildStrengths(skillMatch, experienceRelevance,
                safeExperiences, safeProjects, projectRelevance,
                educationScore));
        result.setWeaknesses(buildWeaknesses(skillMatch, requiredYears,
                cvYears, experienceRelevance, safeProjects, projectRelevance,
                safeEducations, educationScore, language, jobText));
        result.setAiSummary(buildSummary(totalScore, skillMatch,
                experienceRelevance, projectRelevance, language));
        result.setRecommendation(buildRecommendation(totalScore, language));
        result.setStatus("SUCCESS");
        result.setErrorMessage(null);
        return result;
    }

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

    private List<Skill> getJobSkills(String jobId) {
        List<Skill> skills = jobSkillCache.get(jobId);
        if (skills == null) {
            skills = skillDAO.getJobSkills(jobId);
            jobSkillCache.put(jobId, skills);
        }
        return skills;
    }

    private static SkillMatch calculateSkillMatch(List<Skill> jobSkills,
            List<Skill> cvSkills, String cvText) {
        Map<String, String> requiredSkills = new LinkedHashMap<>();
        for (Skill skill : jobSkills) {
            String normalized = canonicalSkillName(
                    skill == null ? null : skill.getName());
            if (!normalized.isEmpty()) {
                requiredSkills.putIfAbsent(normalized, skill.getName().trim());
            }
        }

        Set<String> candidateSkills = new HashSet<>();
        for (Skill skill : cvSkills) {
            String normalized = canonicalSkillName(
                    skill == null ? null : skill.getName());
            if (!normalized.isEmpty()) {
                candidateSkills.add(normalized);
            }
        }

        List<String> matched = new ArrayList<>();
        List<String> partial = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, String> required : requiredSkills.entrySet()) {
            if (candidateSkills.contains(required.getKey())) {
                matched.add(required.getValue());
            } else {
                if (hasPartialSkillEvidence(required.getKey(), cvText)) {
                    partial.add(required.getValue());
                } else {
                    missing.add(required.getValue());
                }
            }
        }

        if (requiredSkills.isEmpty()) {
            return new SkillMatch(0.0, matched, partial, missing);
        }

        double scorePerSkill = SKILL_WEIGHT / requiredSkills.size();
        double directScore = matched.size() * scorePerSkill;
        double partialScore = Math.min(
                partial.size() * scorePerSkill * 0.25,
                MAX_PARTIAL_SKILL_SCORE);
        return new SkillMatch(directScore + partialScore,
                matched, partial, missing);
    }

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
            case "japanese":
                return hasJapaneseEvidence(cvText);
            default:
                return false;
        }
    }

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

    private static String canonicalSkillName(String skillName) {
        String normalized = normalizeSkillName(skillName);
        String alias = SKILL_ALIASES.get(normalized);
        return alias == null ? normalized : alias;
    }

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

    private static double calculateYearScore(double requiredYears,
            double cvYears, List<WorkExperienceApply> experiences) {
        if (requiredYears <= 0.0) {
            return EXPERIENCE_WEIGHT;
        }
        if (experiences.isEmpty() || cvYears <= 0.0) {
            return 0.0;
        }
        return Math.min(cvYears / requiredYears, 1.0) * EXPERIENCE_WEIGHT;
    }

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

    private static double calculateProjectBaseScore(
            List<ProjectApply> projects) {
        if (projects.isEmpty()) {
            return 0.0;
        }
        return projects.size() == 1 ? PROJECT_WEIGHT / 2.0 : PROJECT_WEIGHT;
    }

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
                return EDUCATION_WEIGHT;
            }
        }
        return EDUCATION_WEIGHT / 2.0;
    }

    private static LanguageAssessment assessLanguage(
            String jobText, String cvText) {
        boolean requiresJapanese = requiresJapanese(jobText);
        boolean requiresEnglish = requiresEnglish(jobText);
        if (!requiresJapanese && !requiresEnglish) {
            return new LanguageAssessment(
                    LANGUAGE_WEIGHT, false, false, false, false);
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
                ? LANGUAGE_WEIGHT : total / languageScores.size();
        return new LanguageAssessment(score, requiresJapanese,
                japaneseEvidence, requiresEnglish, englishEvidence);
    }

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

    private static double calculateEnglishScore(String cvText) {
        if (!hasEnglishEvidence(cvText)) {
            return 0.0;
        }
        return containsAny(cvText, "ielts", "toeic", "toefl")
                ? 10.0 : 5.0;
    }

    private static double applyTotalScoreCaps(double score,
            SkillMatch skillMatch, LanguageAssessment language) {
        double cappedScore = score;
        if (skillMatch.score <= 0.0) {
            cappedScore = Math.min(cappedScore, 60.0);
        }
        if (language.requiresJapanese && !language.hasJapaneseEvidence) {
            cappedScore = Math.min(cappedScore, 45.0);
            if (skillMatch.directMatchCount == 0) {
                cappedScore = Math.min(cappedScore, 40.0);
            }
        }
        return cappedScore;
    }

    private static String buildStrengths(SkillMatch skillMatch,
            double experienceRelevance,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            double projectRelevance, double educationScore) {
        List<String> strengths = new ArrayList<>();
        if (skillMatch.directMatchCount > 0) {
            strengths.add("Ứng viên có " + skillMatch.directMatchCount
                    + " kỹ năng trùng trực tiếp với yêu cầu công việc.");
        }
        if (!skillMatch.partial.isEmpty()) {
            strengths.add("CV có một số bằng chứng liên quan một phần tới: "
                    + String.join(", ", skillMatch.partial) + ".");
        }
        if (!experiences.isEmpty() && experienceRelevance >= 0.80) {
            strengths.add("Kinh nghiệm làm việc có độ liên quan cao "
                    + "với vai trò đang tuyển.");
        }
        if (!projects.isEmpty() && projectRelevance >= 0.80) {
            strengths.add("Dự án thể hiện kinh nghiệm thực hành liên quan "
                    + "trực tiếp tới yêu cầu công việc.");
        }
        if ((containsSoftwareEvidence(experiences, projects))
                && educationScore == EDUCATION_WEIGHT) {
            strengths.add("Ứng viên có nền tảng software development và học vấn "
                    + "liên quan đến công nghệ thông tin.");
        } else if (educationScore == EDUCATION_WEIGHT) {
            strengths.add("Học vấn có nội dung liên quan đến lĩnh vực "
                    + "công nghệ thông tin.");
        }
        return strengths.isEmpty()
                ? "Chưa ghi nhận điểm mạnh nổi bật từ dữ liệu CV hiện có."
                : String.join("\n", strengths);
    }

    private static String buildWeaknesses(SkillMatch skillMatch,
            double requiredYears, double cvYears,
            double experienceRelevance,
            List<ProjectApply> projects, double projectRelevance,
            List<EducationApply> educations, double educationScore,
            LanguageAssessment language, String jobText) {
        List<String> weaknesses = new ArrayList<>();
        if (skillMatch.directMatchCount == 0) {
            weaknesses.add("Ứng viên chưa có kỹ năng trùng với danh sách "
                    + "kỹ năng chính của công việc.");
        } else if (!skillMatch.missing.isEmpty()) {
            weaknesses.add("Ứng viên còn thiếu "
                    + skillMatch.missing.size()
                    + " kỹ năng theo yêu cầu công việc.");
        }
        if (requiredYears > 0.0 && cvYears < requiredYears) {
            weaknesses.add("Thời lượng kinh nghiệm hiện có chưa đạt yêu cầu "
                    + formatYears(requiredYears) + " năm.");
        }
        if (containsAny(jobText, COORDINATION_JOB_KEYWORDS)
                && experienceRelevance < 0.80) {
            weaknesses.add("Ứng viên chưa thể hiện kinh nghiệm "
                    + "BrSE/Project Leader/Business Analysis.");
        } else if (experienceRelevance < 0.50) {
            weaknesses.add("Kinh nghiệm làm việc có độ liên quan thấp "
                    + "với vai trò đang tuyển.");
        }
        if (projects.isEmpty()) {
            weaknesses.add("Chưa có dữ liệu dự án để đánh giá "
                    + "kinh nghiệm thực hành.");
        } else if (projectRelevance < 0.50) {
            weaknesses.add("Các dự án hiện có chưa chứng minh rõ kinh nghiệm "
                    + "đúng vai trò hoặc kỹ năng trọng tâm của JD.");
        }
        if (educations.isEmpty()) {
            weaknesses.add("Chưa có dữ liệu học vấn.");
        } else if (educationScore < EDUCATION_WEIGHT) {
            weaknesses.add("Thông tin học vấn chưa thể hiện rõ "
                    + "chuyên ngành liên quan IT.");
        }
        if (language.requiresJapanese && !language.hasJapaneseEvidence) {
            weaknesses.add("Ứng viên chưa có bằng chứng về tiếng Nhật "
                    + "hoặc chứng chỉ JLPT theo yêu cầu.");
        }
        if (language.requiresEnglish && !language.hasEnglishEvidence) {
            weaknesses.add("Ứng viên chưa có bằng chứng về khả năng "
                    + "tiếng Anh theo yêu cầu.");
        }
        return weaknesses.isEmpty()
                ? "Chưa ghi nhận điểm yếu đáng kể theo các tiêu chí rule-based."
                : String.join("\n", weaknesses);
    }

    private static String buildSummary(double totalScore,
            SkillMatch skillMatch, double experienceRelevance,
            double projectRelevance, LanguageAssessment language) {
        String level;
        if (totalScore >= 80.0) {
            level = "phù hợp cao";
        } else if (totalScore >= 65.0) {
            level = "phù hợp khá";
        } else if (totalScore >= 50.0) {
            level = "có thể cân nhắc";
        } else if (totalScore >= 35.0) {
            level = "chỉ nên cân nhắc ở mức thấp";
        } else {
            level = "phù hợp thấp";
        }

        List<String> observations = new ArrayList<>();
        if (skillMatch.directMatchCount == 0) {
            observations.add("CV chưa có kỹ năng trùng trực tiếp "
                    + "với nhóm kỹ năng chính của JD.");
        }
        if (experienceRelevance < 0.80) {
            observations.add("Kinh nghiệm mới đáp ứng một phần "
                    + "về lĩnh vực, chưa chứng minh đầy đủ đúng vai trò.");
        }
        if (projectRelevance < 0.50) {
            observations.add("Dự án có độ liên quan thấp đến vai trò trọng tâm.");
        }
        if (language.requiresJapanese && !language.hasJapaneseEvidence) {
            observations.add("CV thiếu bằng chứng tiếng Nhật/JLPT "
                    + "là yêu cầu quan trọng của JD.");
        }

        String detail = observations.isEmpty()
                ? "Các tiêu chí chính có độ liên quan tốt với JD."
                : String.join(" ", observations);
        return "Theo bộ quy tắc nghiêm ngặt, ứng viên ở mức "
                + level + " với vị trí này. " + detail
                + " Kết quả chỉ hỗ trợ sàng lọc ban đầu và cần được recruiter "
                + "đối chiếu với CV trước khi ra quyết định.";
    }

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

        if (language.requiresJapanese
                && !language.hasJapaneseEvidence
                && totalScore >= 35.0) {
            return "Cân nhắc thấp";
        }
        return recommendation;
    }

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

    private static int countMatches(String text, String... keywords) {
        int count = 0;
        for (String keyword : keywords) {
            if (containsKeyword(text, keyword)) {
                count++;
            }
        }
        return count;
    }

    private static boolean containsSoftwareEvidence(
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects) {
        return containsAny(buildExperienceText(experiences), SOFTWARE_KEYWORDS)
                || containsAny(buildProjectText(projects), SOFTWARE_KEYWORDS);
    }

    private static boolean requiresJapanese(String jobText) {
        return containsAny(jobText,
                "japanese", "japanese speaking", "jlpt",
                "tieng nhat", "n1", "n2", "n3");
    }

    private static boolean hasJapaneseEvidence(String cvText) {
        return containsAny(cvText,
                "japanese", "jlpt", "tieng nhat", "n1", "n2", "n3");
    }

    private static boolean requiresEnglish(String jobText) {
        return containsAny(jobText,
                "english", "conversational english", "tieng anh");
    }

    private static boolean hasEnglishEvidence(String cvText) {
        return containsAny(cvText,
                "english", "tieng anh", "ielts", "toeic", "toefl");
    }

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

    private static String extractNormalizedJobTitle(String jobText) {
        int markerIndex = jobText.indexOf("jobtitle ");
        if (markerIndex < 0) {
            return "";
        }
        String rest = jobText.substring(markerIndex + "jobtitle ".length());
        int end = rest.indexOf(" jobtextend ");
        return end < 0 ? rest : rest.substring(0, end);
    }

    private static String buildMatchedSkillText(SkillMatch skillMatch) {
        List<String> values = new ArrayList<>(skillMatch.matched);
        for (String partial : skillMatch.partial) {
            values.add(partial + " (liên quan một phần)");
        }
        return String.join(", ", values);
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (containsKeyword(text, keyword)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsKeyword(String text, String keyword) {
        String normalizedText = " " + normalizeText(text) + " ";
        String normalizedKeyword = normalizeText(keyword);
        return !normalizedKeyword.isEmpty()
                && normalizedText.contains(" " + normalizedKeyword + " ");
    }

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

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static String formatYears(double years) {
        if (years == Math.rint(years)) {
            return String.valueOf((int) years);
        }
        return String.format(Locale.ROOT, "%.1f", years);
    }

    private static double roundScore(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static <T> List<T> safeList(List<T> values) {
        return values == null ? new ArrayList<>() : values;
    }

    private static final class SkillMatch {

        private final double score;
        private final int directMatchCount;
        private final List<String> matched;
        private final List<String> partial;
        private final List<String> missing;

        private SkillMatch(double score, List<String> matched,
                List<String> partial, List<String> missing) {
            this.score = score;
            this.directMatchCount = matched.size();
            this.matched = matched;
            this.partial = partial;
            this.missing = missing;
        }
    }

    private static final class LanguageAssessment {

        private final double score;
        private final boolean requiresJapanese;
        private final boolean hasJapaneseEvidence;
        private final boolean requiresEnglish;
        private final boolean hasEnglishEvidence;

        private LanguageAssessment(double score,
                boolean requiresJapanese,
                boolean hasJapaneseEvidence,
                boolean requiresEnglish,
                boolean hasEnglishEvidence) {
            this.score = score;
            this.requiresJapanese = requiresJapanese;
            this.hasJapaneseEvidence = hasJapaneseEvidence;
            this.requiresEnglish = requiresEnglish;
            this.hasEnglishEvidence = hasEnglishEvidence;
        }
    }

    private static final class DateRange {

        private final LocalDate start;
        private LocalDate end;

        private DateRange(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }
    }
}
