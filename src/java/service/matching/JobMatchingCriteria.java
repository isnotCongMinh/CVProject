package service.matching;

import enums.JobExperience;
import enums.MatchingCriterion;
import java.text.Normalizer;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import model.Job;
import model.Skill;

/** Canonical backend rules for active criteria and importance validation. */
public final class JobMatchingCriteria {

    public static final String NO_ACTIVE_CRITERIA_MESSAGE
            = "Tin tuyển dụng chưa có tiêu chí đánh giá cho AI Matching.";
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final String[] EDUCATION_REQUIREMENT_KEYWORDS = {
        "education", "degree", "bachelor", "university", "college",
        "computer science", "information technology", "hoc van",
        "bang cap", "tot nghiep", "dai hoc", "cao dang", "chuyen nganh"
    };
    private static final String[] PROJECT_REQUIREMENT_KEYWORDS = {
        "project", "portfolio", "hands on", "hands-on",
        "practical experience", "du an", "san pham thuc te",
        "kinh nghiem thuc hanh", "project manager", "project leader",
        "brse", "business analysis", "business analyst"
    };
    private static final String[] LANGUAGE_REQUIREMENT_KEYWORDS = {
        "english", "japanese", "jlpt", "toeic", "ielts", "foreign language",
        "ngoai ngu", "tieng anh", "tieng nhat"
    };

    private JobMatchingCriteria() {
    }

    public static Map<MatchingCriterion, Boolean> resolveActive(
            Job job, List<Skill> jobSkills) {
        EnumMap<MatchingCriterion, Boolean> active
                = new EnumMap<>(MatchingCriterion.class);
        boolean technical = hasSkillType(jobSkills, "TECHNICAL");
        boolean languageSkills = hasSkillType(jobSkills, "LANGUAGE");
        String requirementText = normalize(join(job == null
                ? null : job.getDescription(), job == null
                ? null : job.getRequirements()));

        active.put(MatchingCriterion.TECHNICAL, technical);
        active.put(MatchingCriterion.EXPERIENCE,
                job != null && job.getExperience() != null
                && job.getExperience() != JobExperience.NO_EXPERIENCE);
        active.put(MatchingCriterion.PROJECT,
                technical || containsAny(requirementText,
                        PROJECT_REQUIREMENT_KEYWORDS));
        active.put(MatchingCriterion.EDUCATION,
                containsAny(requirementText,
                        EDUCATION_REQUIREMENT_KEYWORDS));
        active.put(MatchingCriterion.LANGUAGE,
                languageSkills || containsAny(requirementText,
                        LANGUAGE_REQUIREMENT_KEYWORDS));
        return active;
    }

    public static Map<MatchingCriterion, Boolean> resolveImportant(Job job,
            Map<MatchingCriterion, Boolean> active) {
        EnumMap<MatchingCriterion, Boolean> important
                = new EnumMap<>(MatchingCriterion.class);
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            important.put(criterion,
                    Boolean.TRUE.equals(active.get(criterion))
                    && isImportant(job, criterion));
        }
        return important;
    }

    public static void normalizeImportance(Job job, List<Skill> jobSkills) {
        Map<MatchingCriterion, Boolean> active = resolveActive(job, jobSkills);
        job.setTechnicalImportant(Boolean.TRUE.equals(
                active.get(MatchingCriterion.TECHNICAL))
                && job.isTechnicalImportant());
        job.setExperienceImportant(Boolean.TRUE.equals(
                active.get(MatchingCriterion.EXPERIENCE))
                && job.isExperienceImportant());
        job.setProjectImportant(Boolean.TRUE.equals(
                active.get(MatchingCriterion.PROJECT))
                && job.isProjectImportant());
        job.setEducationImportant(Boolean.TRUE.equals(
                active.get(MatchingCriterion.EDUCATION))
                && job.isEducationImportant());
        job.setLanguageImportant(Boolean.TRUE.equals(
                active.get(MatchingCriterion.LANGUAGE))
                && job.isLanguageImportant());
    }

    public static void requireAnyActive(Job job, List<Skill> jobSkills) {
        if (resolveActive(job, jobSkills).values().stream()
                .noneMatch(Boolean.TRUE::equals)) {
            throw new IllegalArgumentException(NO_ACTIVE_CRITERIA_MESSAGE);
        }
    }

    public static boolean isImportant(Job job,
            MatchingCriterion criterion) {
        if (job == null) {
            return false;
        }
        return switch (criterion) {
            case TECHNICAL -> job.isTechnicalImportant();
            case EXPERIENCE -> job.isExperienceImportant();
            case PROJECT -> job.isProjectImportant();
            case EDUCATION -> job.isEducationImportant();
            case LANGUAGE -> job.isLanguageImportant();
        };
    }

    private static boolean hasSkillType(List<Skill> skills, String type) {
        if (skills == null) {
            return false;
        }
        for (Skill skill : skills) {
            if (skill != null && type.equalsIgnoreCase(
                    skill.getCategoryType())) {
                return true;
            }
        }
        return false;
    }

    private static String join(String first, String second) {
        return (first == null ? "" : first) + " "
                + (second == null ? "" : second);
    }

    private static String normalize(String value) {
        String normalized = Normalizer.normalize(
                value == null ? "" : value, Normalizer.Form.NFD);
        return DIACRITICS.matcher(normalized).replaceAll("")
                .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    private static boolean containsAny(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
