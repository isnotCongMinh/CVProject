package service.matching;

import dal.cv.CertificateDAO;
import dal.cv.CvDAO;
import dal.cv.EducationDAO;
import dal.cv.ProjectDAO;
import dal.cv.WorkExperienceDAO;
import dal.job.JobDAO;
import dal.matching.CandidateJobRecommendDAO;
import dal.skill.SkillDAO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import model.CvMatchResult;
import model.Job;
import model.JobMatchResult;
import model.Skill;
import model.AiJobAnalysisResult;
import model.cv.Certificate;
import model.cv.Cv;
import model.cv.Education;
import model.cv.Project;
import model.cv.WorkExperience;
import service.matching.CandidateJobAiAnalysisClient;

public class CandidateJobRecommendationService {

    private static final int PREFILTER_LIMIT = 1;

    private final CandidateJobRecommendDAO recommendDAO
            = new CandidateJobRecommendDAO();

    private final CvDAO cvDAO = new CvDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final SkillDAO skillDAO = new SkillDAO();

    private final WorkExperienceDAO workExperienceDAO
            = new WorkExperienceDAO();

    private final ProjectDAO projectDAO
            = new ProjectDAO();

    private final EducationDAO educationDAO
            = new EducationDAO();

    private final CertificateDAO certificateDAO
            = new CertificateDAO();

    private final CandidateJobAiAnalysisClient aiClient
            = new CandidateJobAiAnalysisClient();

    public List<JobMatchResult> recommendJobs(
            String cvId,
            int recommendLimit) throws Exception {

        Cv cv = cvDAO.getDetailCv(cvId);

        if (cv == null) {
            throw new IllegalArgumentException(
                    "Không tìm thấy CV."
            );
        }

        List<Skill> cvSkills
                = skillDAO.getListSkillByCvId(cvId);

        List<WorkExperience> experiences
                = workExperienceDAO
                        .getListWorkExperienceByCvId(cvId);

        List<Project> projects
                = projectDAO.getListProjectByCvId(cvId);

        List<Education> educations
                = educationDAO.getListEducationByCvId(cvId);

        List<Certificate> certificates
                = certificateDAO
                        .getListCertificateByCvId(cvId);

        List<JobMatchResult> preliminaryJobs
                = recommendDAO.getRecommendedJobsByCv(
                        cvId,
                        PREFILTER_LIMIT
                );
        
        System.out.println(
        "Số job lấy được trước khi gọi Gemini: "
        + (preliminaryJobs == null
                ? 0
                : preliminaryJobs.size())
);
        if (preliminaryJobs == null || preliminaryJobs.isEmpty()) {
            return new ArrayList<>();
        }

        List<JobMatchResult> analyzedJobs
                = new ArrayList<>();

        for (JobMatchResult preliminaryJob : preliminaryJobs) {
            try {
                Job job
                        = jobDAO.getJobById(
                                preliminaryJob.getJobId()
                        );

                if (job == null) {
                    continue;
                }

                List<Skill> jobSkills
                        = skillDAO.getJobSkills(
                                job.getJobId()
                        );

                AiJobAnalysisResult analysis
                        = aiClient.analyze(
                                job,
                                cv,
                                jobSkills,
                                cvSkills,
                                experiences,
                                projects,
                                educations,
                                certificates
                        );
                System.out.println("========== AI TEST ==========");
                System.out.println("Job ID: " + job.getJobId());
                System.out.println("Job title: " + job.getTitle());

                System.out.println(
                        "CV skills count: "
                        + (cvSkills == null ? 0 : cvSkills.size())
                );

                System.out.println(
                        "Job skills count: "
                        + (jobSkills == null ? 0 : jobSkills.size())
                );

                System.out.println(
                        "Experience count: "
                        + (experiences == null ? 0 : experiences.size())
                );

                System.out.println(
                        "Project count: "
                        + (projects == null ? 0 : projects.size())
                );

                System.out.println(
                        "Education count: "
                        + (educations == null ? 0 : educations.size())
                );

                System.out.println(
                        "Certificate count: "
                        + (certificates == null ? 0 : certificates.size())
                );

                System.out.println(
                        "Skill score: "
                        + analysis.getSkillScore()
                );

                System.out.println(
                        "Related skills: "
                        + analysis.getRelatedSkills()
                );

                System.out.println(
                        "Relevant projects: "
                        + analysis.getRelevantProjects()
                );

                System.out.println(
                        "Summary: "
                        + analysis.getSummary()
                );

                System.out.println("=============================");

                double overallScore
                        = calculateOverallScore(
                                job,
                                analysis
                        );

                analysis.setOverallScore(overallScore);
                analysis.setReadinessLevel(
                        determineReadiness(overallScore)
                );

                preliminaryJob.setMatchScore(
                        overallScore
                );

                preliminaryJob.setMatchedSkills(
                        analysis.getMatchedSkills()
                );

                preliminaryJob.setMissingSkills(
                        analysis.getMissingSkills()
                );

                preliminaryJob.setAiAnalysis(analysis);

                analyzedJobs.add(preliminaryJob);

            } catch (Exception e) {
//                System.err.println(
//                        "AI analysis failed for job "
//                        + preliminaryJob.getJobId()
//                        + ": "
//                        + e.getMessage()
//                );
//                e.printStackTrace();
 System.err.println(
            "========== GEMINI ANALYSIS ERROR =========="
    );

    System.err.println(
            "Lỗi phân tích công việc: "
            + e.getMessage()
    );

    e.printStackTrace();

    System.err.println(
            "=========================================="
    );

    throw e;
            }
        }

        analyzedJobs.sort(
                Comparator.comparingDouble(
                        JobMatchResult::getMatchScore
                ).reversed()
        );

        return analyzedJobs.stream()
                .limit(recommendLimit)
                .collect(Collectors.toList());
    }

    private double calculateOverallScore(
            Job job,
            AiJobAnalysisResult analysis) {

        /*
         * Có thể đổi theo field experienceLevel thực tế
         * trong Job model của bạn.
         */
        boolean noExperienceRequired
                = job.getExperience() != null
                && job.getExperience()
                        .toString()
                        .equalsIgnoreCase("NO_EXPERIENCE");

        double score;

        if (noExperienceRequired) {
            score
                    = clamp(analysis.getSkillScore()) * 0.40
                    + clamp(analysis.getExperienceScore()) * 0.10
                    + clamp(analysis.getProjectScore()) * 0.25
                    + clamp(analysis.getEducationScore()) * 0.15
                    + clamp(analysis.getCertificateScore()) * 0.10;
        } else {
            score
                    = clamp(analysis.getSkillScore()) * 0.35
                    + clamp(analysis.getExperienceScore()) * 0.30
                    + clamp(analysis.getProjectScore()) * 0.15
                    + clamp(analysis.getEducationScore()) * 0.10
                    + clamp(analysis.getCertificateScore()) * 0.10;
        }

        return Math.round(score * 10.0) / 10.0;
    }

    private double clamp(double score) {
        return Math.max(0, Math.min(100, score));
    }

    private String determineReadiness(double score) {
        if (score >= 80) {
            return "READY_TO_APPLY";
        }

        if (score >= 60) {
            return "POTENTIAL_MATCH";
        }

        return "NEED_IMPROVEMENT";
    }
}
