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
    private static final Pattern[] PROJECT_EXPERIENCE_PATTERNS = {
        Pattern.compile("\\bco kinh nghiem (?:ve )?du an\\b"),
        Pattern.compile("\\bco kinh nghiem (?:da )?(?:tung )?"
                + "(?:tham gia|lam viec (?:trong|voi)|lam|thuc hien|"
                + "phat trien|trien khai|hoan thanh|xay dung)\\b"
                + ".{0,80}\\bdu an\\b"),
        Pattern.compile("\\bda (?:tung )?(?:tham gia|thuc hien|phat trien|"
                + "trien khai|hoan thanh|xay dung)\\b.{0,80}\\bdu an\\b"),
        Pattern.compile("\\bda (?:tung )?lam (?:it nhat )?"
                + "(?:(?:mot|hai|ba|bon|nam|sau|bay|tam|chin|muoi|\\d+) )?"
                + "(?:cac )?du an\\b"),
        Pattern.compile("\\bco (?:it nhat )?"
                + "(?:(?:mot|hai|ba|bon|nam|sau|bay|tam|chin|muoi|\\d+) )?"
                + "(?:cac )?du an (?:thuc te|ca nhan)\\b"),
        Pattern.compile("\\b(?:must )?(?:have|has) (?:proven )?"
                + "project experience\\b"),
        Pattern.compile("\\bexperience (?:in |of )?"
                + "(?:working|participating|developing|building|implementing|"
                + "delivering|deploying|completing)\\b.{0,80}\\bprojects?\\b"),
        Pattern.compile("\\b(?:participated|developed|built|implemented|"
                + "delivered|completed|deployed)\\b.{0,80}\\bprojects?\\b"),
        Pattern.compile("\\bworked (?:on|in)\\b.{0,80}\\bprojects?\\b")
    };
    private static final Pattern[] PROJECT_EXPERIENCE_NEGATIVE_PATTERNS = {
        Pattern.compile("\\bkhong (?:yeu cau|can|bat buoc)\\b.{0,80}"
                + "\\b(?:kinh nghiem.{0,30})?du an\\b"),
        Pattern.compile("\\b(?:no|not|without)\\b.{0,50}"
                + "\\bproject experience\\b"),
        Pattern.compile("\\bproject experience\\b.{0,40}"
                + "\\b(?:not required|optional)\\b")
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
                hasProjectExperienceRequirement(job == null
                        ? null : job.getRequirements()));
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

    static boolean hasProjectExperienceRequirement(String requirements) {
        if (requirements == null || requirements.isBlank()) {
            return false;
        }
        for (String segment : requirements.split("[\\r\\n.!?;•]+")) {
            String normalized = normalize(segment).replace('đ', 'd');
            if (normalized.isEmpty()
                    || matchesAny(normalized,
                            PROJECT_EXPERIENCE_NEGATIVE_PATTERNS)) {
                continue;
            }
            if (matchesAny(normalized, PROJECT_EXPERIENCE_PATTERNS)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAny(String value, Pattern... patterns) {
        for (Pattern pattern : patterns) {
            if (pattern.matcher(value).find()) {
                return true;
            }
        }
        return false;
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
