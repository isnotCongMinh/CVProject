package service.matching;

import enums.JobExperience;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.CvMatchResult;
import model.Job;
import model.Skill;
import model.cvapply.CertificateApply;
import model.cvapply.CvApply;
import model.cvapply.EducationApply;
import model.cvapply.ProjectApply;
import model.cvapply.WorkExperienceApply;

public class CvMatchingServiceRuleTest {

    public static void main(String[] args) {
        testBackendCvMatchesBackendJob();
        testBackendCvAgainstBrseJapaneseJob();
        testJapaneseRequirementWithoutEvidenceIsCapped();
        testNoLanguageRequirementKeepsDefaultScore();
        System.out.println("CvMatchingServiceRuleTest: ALL TESTS PASSED");
    }

    private static void testBackendCvMatchesBackendJob() {
        Job job = job("backend-job", "Backend Java Developer",
                "Phát triển RESTful API và hệ thống web backend.",
                "Java, SQL, Web API", JobExperience.TWO_YEARS);
        CvApply cv = cv("backend-cv", "Backend Developer",
                "Phát triển hệ thống backend bằng Java và Spring Boot.");

        CvMatchResult result = calculate(job, cv,
                skills("Java", "SQL", "Web API"),
                skills("Java", "SQL"),
                experiences("Backend Developer",
                        "Java Spring Boot RESTful API SQL", 3),
                projects("Backend API", "Backend Developer",
                        "Java RESTful API SQL Server", 2),
                educations("Công nghệ thông tin"),
                Collections.emptyList());

        assertBetween("backend total", result.getTotalScore(), 80.0, 100.0);
        assertBetween("backend experience",
                result.getExperienceScore(), 17.0, 20.0);
        assertBetween("backend project",
                result.getProjectScore(), 16.0, 20.0);
        printResult("Backend CV -> Backend JD", result);
    }

    private static void testBackendCvAgainstBrseJapaneseJob() {
        Job job = job("brse-job",
                "BrSE / Project Leader (Japanese Speaking)",
                "Làm việc với khách hàng Nhật Bản và quản lý dự án.",
                "Japanese N2, business analysis, project management",
                JobExperience.TWO_YEARS);
        CvApply cv = cv("backend-cv", "Backend Developer",
                "Phát triển web backend bằng Java Servlet JSP.");

        CvMatchResult result = calculate(job, cv,
                skills("Bridge Engineer", "Business Analysis",
                        "Project Management", "Japanese", "Web API"),
                skills("JavaScript", "SQL"),
                experiences("Backend Developer",
                        "Java Spring Boot RESTful API SQL Server", 3),
                projects("Web Backend", "Backend Developer",
                        "Java Servlet JSP RESTful API", 2),
                educations("Công nghệ thông tin"),
                Collections.emptyList());

        assertBetween("BrSE skill", result.getSkillScore(), 0.0, 8.0);
        assertBetween("BrSE experience",
                result.getExperienceScore(), 10.0, 14.0);
        assertBetween("BrSE project",
                result.getProjectScore(), 5.0, 8.0);
        assertEquals("BrSE language", 0.0, result.getLanguageScore());
        assertBetween("BrSE total", result.getTotalScore(), 30.0, 40.0);
        assertTrue("BrSE recommendation",
                "Phù hợp thấp".equals(result.getRecommendation())
                || "Cân nhắc thấp".equals(result.getRecommendation()));
        printResult("Backend CV -> BrSE/Japanese JD", result);
    }

    private static void testJapaneseRequirementWithoutEvidenceIsCapped() {
        Job job = job("jp-job", "Java Developer Japanese N2",
                "Phát triển hệ thống cho khách hàng Nhật.",
                "JLPT N2 bắt buộc", JobExperience.ONE_YEAR);
        CvApply cv = cv("java-cv", "Java Developer",
                "Java backend developer.");

        CvMatchResult result = calculate(job, cv,
                skills("Java"), skills("Java"),
                experiences("Java Developer", "Java Spring API", 2),
                projects("Java API", "Developer", "Java Spring API", 2),
                educations("Information Technology"),
                Collections.emptyList());

        assertEquals("Japanese missing language", 0.0,
                result.getLanguageScore());
        assertTrue("Japanese missing cap", result.getTotalScore() <= 45.0);
        assertTrue("Japanese missing recommendation cap",
                "Cân nhắc thấp".equals(result.getRecommendation())
                || "Phù hợp thấp".equals(result.getRecommendation()));
        printResult("Japanese required, no evidence", result);
    }

    private static void testNoLanguageRequirementKeepsDefaultScore() {
        Job job = job("plain-job", "Backend Developer",
                "Phát triển web backend.", "Java SQL",
                JobExperience.ONE_YEAR);
        CvApply cv = cv("plain-cv", "Backend Developer", "Java backend.");

        CvMatchResult result = calculate(job, cv,
                skills("Java"), skills("Java"),
                experiences("Backend Developer", "Java API", 2),
                projects("Backend", "Developer", "Java API", 1),
                educations("Computer Science"),
                Collections.emptyList());

        assertEquals("No language requirement", 10.0,
                result.getLanguageScore());
        printResult("No language requirement", result);
    }

    private static CvMatchResult calculate(Job job, CvApply cv,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<WorkExperienceApply> experiences,
            List<ProjectApply> projects,
            List<EducationApply> educations,
            List<CertificateApply> certificates) {
        return CvMatchingService.calculateRuleBased(job, cv,
                jobSkills, cvSkills, experiences, projects,
                educations, certificates);
    }

    private static Job job(String id, String title, String description,
            String requirements, JobExperience experience) {
        Job job = new Job();
        job.setJobId(id);
        job.setTitle(title);
        job.setDescription(description);
        job.setRequirements(requirements);
        job.setExperience(experience);
        return job;
    }

    private static CvApply cv(String id, String title, String objective) {
        CvApply cv = new CvApply();
        cv.setCvId(id);
        cv.setExpectedJobTitle(title);
        cv.setCareerObjective(objective);
        return cv;
    }

    private static List<Skill> skills(String... names) {
        List<Skill> skills = new ArrayList<>();
        for (String name : names) {
            Skill skill = new Skill();
            skill.setName(name);
            skills.add(skill);
        }
        return skills;
    }

    private static List<WorkExperienceApply> experiences(
            String position, String description, int years) {
        WorkExperienceApply experience = new WorkExperienceApply();
        experience.setPosition(position);
        experience.setDescription(description);
        experience.setDateStart(LocalDateTime.now().minusYears(years));
        experience.setDateEnd(LocalDateTime.now());
        return Collections.singletonList(experience);
    }

    private static List<ProjectApply> projects(String name,
            String position, String description, int count) {
        List<ProjectApply> projects = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            ProjectApply project = new ProjectApply();
            project.setProjectName(name + " " + (i + 1));
            project.setPosition(position);
            project.setDescription(description);
            projects.add(project);
        }
        return projects;
    }

    private static List<EducationApply> educations(String major) {
        EducationApply education = new EducationApply();
        education.setMajor(major);
        return Collections.singletonList(education);
    }

    private static void assertBetween(String name, double actual,
            double min, double max) {
        if (actual < min || actual > max) {
            throw new AssertionError(name + " expected between "
                    + min + " and " + max + " but was " + actual);
        }
    }

    private static void assertEquals(String name, double expected,
            double actual) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(name + " expected "
                    + expected + " but was " + actual);
        }
    }

    private static void assertTrue(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError(name + " failed");
        }
    }

    private static void printResult(String caseName, CvMatchResult result) {
        System.out.println(caseName
                + " | skill=" + result.getSkillScore()
                + " experience=" + result.getExperienceScore()
                + " project=" + result.getProjectScore()
                + " education=" + result.getEducationScore()
                + " language=" + result.getLanguageScore()
                + " total=" + result.getTotalScore()
                + " recommendation=" + result.getRecommendation());
    }
}
