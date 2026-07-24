package service.matching;

import enums.JobEducation;
import enums.JobExperience;
import enums.MatchingCriterion;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import model.Job;
import model.Skill;

/** Canonical backend rules for active criteria and importance validation. */
public final class JobMatchingCriteria {

    public static final String NO_ACTIVE_CRITERIA_MESSAGE
            = "Tin tuyển dụng chưa có tiêu chí đánh giá cho AI Matching.";
    private JobMatchingCriteria() {
    }

    public static JobEducation parseEducationRequirement(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Yeu cau hoc van khong hop le.");
        }
        try {
            return JobEducation.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Yeu cau hoc van khong hop le.", exception);
        }
    }

    public static Map<MatchingCriterion, Boolean> resolveActive(
            Job job, List<Skill> jobSkills) {
        EnumMap<MatchingCriterion, Boolean> active
                = new EnumMap<>(MatchingCriterion.class);
        boolean technical = hasSkillType(jobSkills, "TECHNICAL");
        boolean language = hasSkillType(jobSkills, "LANGUAGE");
        active.put(MatchingCriterion.TECHNICAL, technical);
        active.put(MatchingCriterion.EXPERIENCE,
                job != null && job.getExperience() != null
                && job.getExperience() != JobExperience.NO_EXPERIENCE);
        active.put(MatchingCriterion.PROJECT, technical || language);
        active.put(MatchingCriterion.EDUCATION,
                job != null && job.getEducation() != null
                && job.getEducation() != JobEducation.NO_REQUIREMENT);
        active.put(MatchingCriterion.LANGUAGE, language);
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

}
