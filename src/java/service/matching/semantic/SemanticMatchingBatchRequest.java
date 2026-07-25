package service.matching.semantic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Strict, source-separated semantic payload for a single CV. */
public final class SemanticMatchingBatchRequest {

    private final transient String cvApplyId;
    private final JobContext job;
    private final PairSection technical;
    private final ExperienceSection experience;
    private final PairSection project;
    private final EducationSection education;
    private final PairSection language;

    public SemanticMatchingBatchRequest(String cvApplyId, JobContext job,
            PairSection technical, ExperienceSection experience,
            PairSection project, EducationSection education,
            PairSection language) {
        this.cvApplyId = cvApplyId;
        this.job = job == null ? new JobContext(null, null, null, List.of()) : job;
        this.technical = safe(technical);
        this.experience = experience == null
                ? new ExperienceSection(false, 0.0, List.of()) : experience;
        this.project = safe(project);
        this.education = education == null
                ? new EducationSection(false, false, null, List.of(), false,
                        List.of()) : education;
        this.language = safe(language);
    }

    private PairSection safe(PairSection section) {
        return section == null ? new PairSection(List.of(), List.of()) : section;
    }

    public String getCvApplyId() { return cvApplyId; }
    public JobContext getJob() { return job; }
    public PairSection getTechnical() { return technical; }
    public ExperienceSection getExperience() { return experience; }
    public PairSection getProject() { return project; }
    public EducationSection getEducation() { return education; }
    public PairSection getLanguage() { return language; }

    public boolean hasSemanticWork() {
        return hasPairs(technical) || (experience.isActive()
                && !experience.getCvExperiences().isEmpty())
                || hasPairs(project) || education.isAnalyzeMajorRequirement()
                || (!education.getRequiredMajors().isEmpty()
                    && !education.getCvMajors().isEmpty())
                || hasPairs(language);
    }

    private boolean hasPairs(PairSection section) {
        return !section.getRequirements().isEmpty()
                && !section.getCvEvidence().isEmpty();
    }

    public static final class JobContext {
        private final String title;
        private final String description;
        private final String candidateRequirements;
        private final List<String> technicalRequirements;

        public JobContext(String title, String description,
                String candidateRequirements,
                List<String> technicalRequirements) {
            this.title = title;
            this.description = description;
            this.candidateRequirements = candidateRequirements;
            this.technicalRequirements = copy(technicalRequirements);
        }

        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getCandidateRequirements() { return candidateRequirements; }
        public List<String> getTechnicalRequirements() {
            return technicalRequirements;
        }
    }

    public static final class PairSection {
        private final List<String> requirements;
        private final List<String> cvEvidence;

        public PairSection(List<String> requirements,
                List<String> cvEvidence) {
            this.requirements = copy(requirements);
            this.cvEvidence = copy(cvEvidence);
        }

        public List<String> getRequirements() { return requirements; }
        public List<String> getCvEvidence() { return cvEvidence; }
    }

    public static final class ExperienceSection {
        private final boolean active;
        private final double requiredMonths;
        private final List<ExperienceEvidence> cvExperiences;

        public ExperienceSection(boolean active, double requiredMonths,
                List<ExperienceEvidence> cvExperiences) {
            this.active = active;
            this.requiredMonths = Math.max(0.0, requiredMonths);
            this.cvExperiences = copy(cvExperiences);
        }

        public boolean isActive() { return active; }
        public double getRequiredMonths() { return requiredMonths; }
        public List<ExperienceEvidence> getCvExperiences() {
            return cvExperiences;
        }
    }

    public static final class ExperienceEvidence {
        private final String cvExperienceId;
        private final String position;
        private final String description;

        public ExperienceEvidence(String cvExperienceId, String position,
                String description) {
            this.cvExperienceId = cvExperienceId;
            this.position = position;
            this.description = description;
        }

        public String getCvExperienceId() { return cvExperienceId; }
        public String getPosition() { return position; }
        public String getDescription() { return description; }
    }

    public static final class EducationSection {
        private final boolean active;
        private final boolean analyzeMajorRequirement;
        private final String structuredDegreeRequirement;
        private final List<String> requiredMajors;
        private final boolean allowsRelatedMajors;
        private final List<String> cvMajors;

        public EducationSection(boolean active,
                boolean analyzeMajorRequirement,
                String structuredDegreeRequirement,
                List<String> requiredMajors, boolean allowsRelatedMajors,
                List<String> cvMajors) {
            this.active = active;
            this.analyzeMajorRequirement = analyzeMajorRequirement;
            this.structuredDegreeRequirement = structuredDegreeRequirement;
            this.requiredMajors = copy(requiredMajors);
            this.allowsRelatedMajors = allowsRelatedMajors;
            this.cvMajors = copy(cvMajors);
        }

        public boolean isActive() { return active; }
        public boolean isAnalyzeMajorRequirement() {
            return analyzeMajorRequirement;
        }
        public String getStructuredDegreeRequirement() {
            return structuredDegreeRequirement;
        }
        public List<String> getRequiredMajors() { return requiredMajors; }
        public boolean isAllowsRelatedMajors() { return allowsRelatedMajors; }
        public List<String> getCvMajors() { return cvMajors; }
    }

    private static <T> List<T> copy(List<T> values) {
        return Collections.unmodifiableList(values == null
                ? new ArrayList<>() : new ArrayList<>(values));
    }
}
