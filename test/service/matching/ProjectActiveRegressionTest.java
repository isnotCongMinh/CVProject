package service.matching;

import enums.MatchingCriterion;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import model.CriterionScore;
import model.CriterionWeight;
import model.CvMatchResult;
import model.Job;
import model.Skill;
import model.cv.Cv;
import model.cvapply.CvApply;
import service.matching.semantic.SemanticSkillRelationClient;

/** Dependency-free regression coverage for Project Experience activation. */
public final class ProjectActiveRegressionTest {

    private static final double EPSILON = 0.000001;
    private static int assertions;

    private ProjectActiveRegressionTest() {
    }

    public static void main(String[] args) throws Exception {
        detectsExplicitVietnameseProjectExperience();
        detectsExplicitEnglishProjectExperience();
        rejectsFutureOrEnvironmentalProjectText();
        usesOnlyCandidateRequirements();
        keepsTechnicalAndProjectIndependent();
        masksTamperedProjectImportance();
        preservesDynamicWeightAndScoreRules();
        keepsCandidateAndRecruiterScoringInParity();
        verifiesCreateAndUpdateUiAndServerBindings();
        System.out.println("ProjectActiveRegressionTest: PASS ("
                + assertions + " assertions)");
    }

    private static void detectsExplicitVietnameseProjectExperience() {
        assertDetected(true, "Có kinh nghiệm tham gia dự án thực tế.");
        assertDetected(true, "Đã từng tham gia dự án phần mềm.");
        assertDetected(true, "Có kinh nghiệm làm dự án Angular.");
        assertDetected(true, "Đã thực hiện ít nhất một dự án.");
        assertDetected(true, "Đã phát triển dự án web thực tế.");
        assertDetected(true, "Có kinh nghiệm triển khai dự án.");
        assertDetected(true, "Có ít nhất hai dự án cá nhân.");
        assertDetected(true, "Có dự án thực tế sử dụng Java.");
        assertDetected(true, "Đã hoàn thành các dự án phần mềm.");
        assertDetected(true, "Có kinh nghiệm làm việc trong dự án Agile.");
    }

    private static void detectsExplicitEnglishProjectExperience() {
        assertDetected(true, "Have project experience.");
        assertDetected(true, "Experience working on software projects.");
        assertDetected(true, "Participated in at least one real project.");
        assertDetected(true, "Developed real-world web projects.");
        assertDetected(true, "Built at least two personal projects.");
        assertDetected(true, "Experience implementing enterprise projects.");
        assertDetected(true, "Delivered software projects using Angular.");
    }

    private static void rejectsFutureOrEnvironmentalProjectText() {
        assertDetected(false, "Sẵn sàng tham gia các dự án của công ty.");
        assertDetected(false, "Làm việc với các thành viên trong dự án.");
        assertDetected(false, "Thực hiện công việc được giao trong dự án.");
        assertDetected(false, "Công ty có nhiều dự án lớn.");
        assertDetected(false, "Môi trường dự án chuyên nghiệp.");
        assertDetected(false, "Có tinh thần học hỏi khi tham gia dự án.");
        assertDetected(false, "Willing to join company projects.");
        assertDetected(false, "Work with project team members.");
        assertDetected(false, "Support ongoing projects.");
        assertDetected(false, "No project experience required.");
    }

    private static void usesOnlyCandidateRequirements() {
        Job job = newJob("");
        job.setDescription("Đã phát triển dự án Angular thực tế.");
        assertFalse(projectActive(job, Collections.emptyList()),
                "Description must not activate Project");
        job.setRequirements("Đã phát triển dự án Angular thực tế.");
        assertTrue(projectActive(job, Collections.emptyList()),
                "Candidate requirements must activate Project");
    }

    private static void keepsTechnicalAndProjectIndependent() {
        Skill angular = technicalSkill("Angular");
        Job technicalOnly = newJob("");
        Map<MatchingCriterion, Boolean> technicalActive
                = JobMatchingCriteria.resolveActive(
                        technicalOnly, List.of(angular));
        assertTrue(technicalActive.get(MatchingCriterion.TECHNICAL),
                "Angular must activate Technical");
        assertFalse(technicalActive.get(MatchingCriterion.PROJECT),
                "Angular must not activate Project");

        Job projectOnly = newJob(
                "Có kinh nghiệm tham gia ít nhất một dự án phần mềm thực tế.");
        Map<MatchingCriterion, Boolean> projectActive
                = JobMatchingCriteria.resolveActive(
                        projectOnly, Collections.emptyList());
        assertFalse(projectActive.get(MatchingCriterion.TECHNICAL),
                "Project requirement must not activate Technical");
        assertTrue(projectActive.get(MatchingCriterion.PROJECT),
                "Explicit project experience must activate Project");
    }

    private static void masksTamperedProjectImportance() {
        Job job = newJob("Sẵn sàng tham gia các dự án của công ty.");
        job.setProjectImportant(true);
        JobMatchingCriteria.normalizeImportance(
                job, List.of(technicalSkill("Angular")));
        assertFalse(job.isProjectImportant(),
                "Create/Update normalization must mask a tampered flag");

        Map<MatchingCriterion, Boolean> active
                = JobMatchingCriteria.resolveActive(
                        job, List.of(technicalSkill("Angular")));
        job.setProjectImportant(true);
        assertFalse(JobMatchingCriteria.resolveImportant(job, active)
                .get(MatchingCriterion.PROJECT),
                "Scoring must also mask a stale inactive flag");
    }

    private static void preservesDynamicWeightAndScoreRules() {
        Skill angular = technicalSkill("Angular");
        CvMatchResult technicalOnly = score(newJob(""), List.of(angular));
        CriterionScore inactiveProject = technicalOnly.getCriterionScore(
                MatchingCriterion.PROJECT);
        assertFalse(inactiveProject.isActive(),
                "Technical-only Project criterion must be inactive");
        assertClose(0.0, inactiveProject.getRawMatchRatio(),
                "Inactive Project raw ratio");
        assertClose(0.0, inactiveProject.getAdjustedMatchRatio(),
                "Inactive Project adjusted ratio");
        assertClose(0.0, inactiveProject.getEffectiveWeight(),
                "Inactive Project effective weight");
        assertClose(0.0, inactiveProject.getComponentScore(),
                "Inactive Project score");
        assertClose(100.0, effectiveWeightSum(technicalOnly),
                "Technical-only effective weights");
        Map<MatchingCriterion, Boolean> technicalOnlyActive
                = JobMatchingCriteria.resolveActive(
                        newJob(""), List.of(angular));
        Map<MatchingCriterion, CriterionWeight> technicalOnlyWeights
                = DynamicScoringWeightResolver.resolve(
                        technicalOnlyActive,
                        JobMatchingCriteria.resolveImportant(
                                newJob(""), technicalOnlyActive));
        assertClose(0.0, technicalOnlyWeights.get(MatchingCriterion.PROJECT)
                .getImportanceMultiplier(), "Inactive Project multiplier");
        assertClose(0.0, technicalOnlyWeights.get(MatchingCriterion.PROJECT)
                .getEffectiveWeight(), "Inactive Project normalized weight");

        Job projectOnlyJob = newJob("Have project experience.");
        CvMatchResult projectOnly = score(
                projectOnlyJob, Collections.emptyList());
        CriterionScore optionalProject = projectOnly.getCriterionScore(
                MatchingCriterion.PROJECT);
        assertTrue(optionalProject.isActive(),
                "Project-only criterion must be active");
        assertFalse(optionalProject.isImportant(),
                "Unchecked Project must not be important");
        assertClose(0.50, optionalProject.getAdjustedMatchRatio(),
                "Active non-important Project baseline");
        assertClose(100.0, optionalProject.getEffectiveWeight(),
                "Project-only effective weight");
        assertClose(50.0, optionalProject.getComponentScore(),
                "Project-only non-important score");

        Job importantJob = newJob("Have project experience.");
        importantJob.setProjectImportant(true);
        CvMatchResult importantProject = score(
                importantJob, Collections.emptyList());
        CriterionScore strictProject = importantProject.getCriterionScore(
                MatchingCriterion.PROJECT);
        assertTrue(strictProject.isImportant(),
                "Active checked Project must be important");
        assertClose(strictProject.getRawMatchRatio(),
                strictProject.getAdjustedMatchRatio(),
                "Important Project adjusted ratio");
        Map<MatchingCriterion, Boolean> importantActive
                = JobMatchingCriteria.resolveActive(
                        importantJob, Collections.emptyList());
        Map<MatchingCriterion, CriterionWeight> importantWeights
                = DynamicScoringWeightResolver.resolve(
                        importantActive, JobMatchingCriteria.resolveImportant(
                                importantJob, importantActive));
        assertClose(1.5, importantWeights.get(MatchingCriterion.PROJECT)
                .getImportanceMultiplier(), "Important Project multiplier");

        Map<MatchingCriterion, Boolean> bothActive
                = JobMatchingCriteria.resolveActive(
                        newJob("Đã phát triển dự án Angular thực tế."),
                        List.of(angular));
        Map<MatchingCriterion, Boolean> neitherImportant
                = JobMatchingCriteria.resolveImportant(
                        newJob("Đã phát triển dự án Angular thực tế."),
                        bothActive);
        Map<MatchingCriterion, CriterionWeight> weights
                = DynamicScoringWeightResolver.resolve(
                        bothActive, neitherImportant);
        assertClose(0.75, weights.get(MatchingCriterion.PROJECT)
                .getImportanceMultiplier(), "Optional Project multiplier");
        assertClose(100.0, weights.values().stream()
                .mapToDouble(CriterionWeight::getEffectiveWeight).sum(),
                "Technical plus Project effective weights");
    }

    private static void keepsCandidateAndRecruiterScoringInParity() {
        Skill angular = technicalSkill("Angular");
        Job job = newJob("Willing to join company projects.");
        CvApply recruiterCv = new CvApply();
        recruiterCv.setCvId("cv-parity");
        CvMatchResult recruiter = CvMatchingService.calculateRuleBased(
                job, recruiterCv, List.of(angular), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(), noAi());

        Cv candidateCv = new Cv();
        candidateCv.setCvId("cv-parity");
        CvMatchResult candidate = CvMatchingService.matchSystemCv(
                job, candidateCv, List.of(angular), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList());

        assertEquals(recruiter.isProjectActive(), candidate.isProjectActive(),
                "Candidate/Recruiter Project active parity");
        assertClose(recruiter.getProjectWeight(), candidate.getProjectWeight(),
                "Candidate/Recruiter Project weight parity");
        assertClose(recruiter.getProjectScore(), candidate.getProjectScore(),
                "Candidate/Recruiter Project score parity");
        assertClose(100.0, effectiveWeightSum(recruiter),
                "Recruiter active effective weights");
        assertClose(100.0, effectiveWeightSum(candidate),
                "Candidate active effective weights");

        Job projectJob = newJob(
                "Có kinh nghiệm tham gia dự án Angular thực tế.");
        projectJob.setProjectImportant(true);
        CvMatchResult recruiterWithProject = CvMatchingService
                .calculateRuleBased(projectJob, recruiterCv, List.of(angular),
                        Collections.emptyList(), Collections.emptyList(),
                        Collections.emptyList(), Collections.emptyList(),
                        Collections.emptyList(), noAi());
        CvMatchResult candidateWithProject = CvMatchingService.matchSystemCv(
                projectJob, candidateCv, List.of(angular),
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList());
        assertTrue(recruiterWithProject.isProjectActive(),
                "Recruiter must activate explicit Project requirement");
        assertTrue(candidateWithProject.isProjectActive(),
                "Candidate must activate explicit Project requirement");
        assertEquals(recruiterWithProject.isProjectImportant(),
                candidateWithProject.isProjectImportant(),
                "Candidate/Recruiter Project importance parity");
        assertClose(recruiterWithProject.getProjectWeight(),
                candidateWithProject.getProjectWeight(),
                "Candidate/Recruiter active Project weight parity");
        assertClose(recruiterWithProject.getProjectScore(),
                candidateWithProject.getProjectScore(),
                "Candidate/Recruiter active Project score parity");
        assertClose(100.0, effectiveWeightSum(recruiterWithProject),
                "Recruiter Project-active effective weights");
        assertClose(100.0, effectiveWeightSum(candidateWithProject),
                "Candidate Project-active effective weights");
    }

    private static void verifiesCreateAndUpdateUiAndServerBindings()
            throws Exception {
        for (String page : List.of(
                "web/view/recruiter/createjob.jsp",
                "web/view/recruiter/edit-job.jsp")) {
            String source = Files.readString(Path.of(page));
            assertContains(source,
                    "const hasProject = hasProjectExperienceRequirement(\n"
                    + "                        requirements ? "
                    + "requirements.value : '');",
                    page + " must read Project from candidate requirements");
            assertNotContains(source, "const hasProject = hasTechnical",
                    page + " must not derive Project from Technical");
            assertContains(source, "checkbox.checked = false;",
                    page + " must uncheck an inactive criterion");
            assertContains(source,
                    "'change', syncMatchingImportanceCheckboxes",
                    page + " must react to field changes");
        }

        for (String controller : List.of(
                "src/java/controllers/job/RecruiterCreateJobController.java",
                "src/java/controllers/job/EditJobController.java")) {
            String source = Files.readString(Path.of(controller));
            assertContains(source,
                    "applyRequestedImportance(request, job);",
                    controller + " must read requested importance");
            assertContains(source,
                    "JobMatchingCriteria.normalizeImportance(job,",
                    controller + " must mask inactive importance");
        }
    }

    private static CvMatchResult score(Job job, List<Skill> jobSkills) {
        CvApply cv = new CvApply();
        cv.setCvId("cv-test");
        return CvMatchingService.calculateRuleBased(
                job, cv, jobSkills, Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(), noAi());
    }

    private static SemanticSkillRelationClient noAi() {
        return request -> {
            throw new AssertionError("Semantic AI must not be called");
        };
    }

    private static Job newJob(String requirements) {
        Job job = new Job();
        job.setJobId("job-test");
        job.setTitle("Developer");
        job.setDescription("");
        job.setRequirements(requirements);
        return job;
    }

    private static Skill technicalSkill(String name) {
        Skill skill = new Skill();
        skill.setSkillId("skill-" + name);
        skill.setName(name);
        skill.setCategoryType("TECHNICAL");
        return skill;
    }

    private static boolean projectActive(Job job, List<Skill> skills) {
        return Boolean.TRUE.equals(JobMatchingCriteria.resolveActive(
                job, skills).get(MatchingCriterion.PROJECT));
    }

    private static double effectiveWeightSum(CvMatchResult result) {
        return result.getCriterionScores().values().stream()
                .mapToDouble(CriterionScore::getEffectiveWeight).sum();
    }

    private static void assertDetected(boolean expected, String value) {
        assertEquals(expected,
                JobMatchingCriteria.hasProjectExperienceRequirement(value),
                value);
    }

    private static void assertTrue(Boolean actual, String message) {
        assertions++;
        if (!Boolean.TRUE.equals(actual)) {
            throw new AssertionError(message + ": expected true, got "
                    + actual);
        }
    }

    private static void assertFalse(Boolean actual, String message) {
        assertions++;
        if (!Boolean.FALSE.equals(actual)) {
            throw new AssertionError(message + ": expected false, got "
                    + actual);
        }
    }

    private static void assertEquals(boolean expected, boolean actual,
            String message) {
        assertions++;
        if (expected != actual) {
            throw new AssertionError(message + ": expected " + expected
                    + ", got " + actual);
        }
    }

    private static void assertClose(double expected, double actual,
            String message) {
        assertions++;
        if (Math.abs(expected - actual) > EPSILON) {
            throw new AssertionError(message + ": expected " + expected
                    + ", got " + actual);
        }
    }

    private static void assertContains(String source, String expected,
            String message) {
        assertions++;
        if (!source.contains(expected)) {
            throw new AssertionError(message);
        }
    }

    private static void assertNotContains(String source, String unexpected,
            String message) {
        assertions++;
        if (source.contains(unexpected)) {
            throw new AssertionError(message);
        }
    }
}
