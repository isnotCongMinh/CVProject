package service.matching;

import dal.cv.CertificateDAO;
import dal.cv.CvDAO;
import dal.cv.EducationDAO;
import dal.cv.ProjectDAO;
import dal.cv.WorkExperienceDAO;
import dal.job.JobDAO;
import dal.matching.CandidateJobRecommendDAO;
import dal.skill.SkillDAO;
import enums.MatchingCriterion;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.CvMatchResult;
import model.Job;
import model.JobMatchResult;
import model.Skill;
import model.cv.Certificate;
import model.cv.Cv;
import model.cv.Education;
import model.cv.Project;
import model.cv.WorkExperience;
import service.matching.semantic.SemanticSkillRelationClient;

/** Candidate job ranking backed exclusively by the shared CV matching core. */
public class CandidateJobRecommendationService {

    private static final Logger LOGGER = Logger.getLogger(
            CandidateJobRecommendationService.class.getName());

    private static final Comparator<JobMatchResult> RANKING = Comparator
            .comparingDouble(JobMatchResult::getMatchScore).reversed()
            .thenComparing(JobMatchResult::getCreatedAt,
                    Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(JobMatchResult::getJobId,
                    Comparator.nullsLast(String::compareTo));

    private final CandidateJobRecommendDAO recommendDAO
            = new CandidateJobRecommendDAO();
    private final CvDAO cvDAO = new CvDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final WorkExperienceDAO workExperienceDAO
            = new WorkExperienceDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final EducationDAO educationDAO = new EducationDAO();
    private final CertificateDAO certificateDAO = new CertificateDAO();

    public List<JobMatchResult> recommendJobs(String cvId,
            int recommendLimit) {
        Cv cv = cvDAO.getDetailCv(cvId);
        if (cv == null) {
            throw new IllegalArgumentException("Không tìm thấy CV.");
        }

        List<Skill> cvSkills = skillDAO.getListSkillByCvId(cvId);
        List<WorkExperience> experiences
                = workExperienceDAO.getListWorkExperienceByCvId(cvId);
        List<Project> projects = projectDAO.getListProjectByCvId(cvId);
        List<Education> educations = educationDAO
                .getListEducationByCvId(cvId);
        List<Certificate> certificates = certificateDAO
                .getListCertificateByCvId(cvId);

        List<JobMatchResult> candidates = recommendDAO.getRecommendableJobs();
        List<JobMatchResult> scored = new ArrayList<>();
        for (JobMatchResult candidate : safeList(candidates)) {
            scoreCandidate(candidate, cv, cvSkills, experiences, projects,
                    educations, certificates, scored);
        }
        return rankAndLimit(scored, recommendLimit);
    }

    private void scoreCandidate(JobMatchResult candidate, Cv cv,
            List<Skill> cvSkills, List<WorkExperience> experiences,
            List<Project> projects, List<Education> educations,
            List<Certificate> certificates, List<JobMatchResult> scored) {
        if (candidate == null || candidate.getJobId() == null) {
            return;
        }

        Job job = jobDAO.getJobById(candidate.getJobId());
        if (job == null) {
            LOGGER.log(Level.WARNING,
                    "Candidate recommendation skipped jobId={0}: job detail not found.",
                    candidate.getJobId());
            return;
        }

        List<Skill> jobSkills = skillDAO.getJobSkills(job.getJobId());
        Map<MatchingCriterion, Boolean> activeCriteria
                = JobMatchingCriteria.resolveActive(job, jobSkills);
        if (activeCriteria.values().stream().noneMatch(Boolean.TRUE::equals)) {
            LOGGER.log(Level.WARNING,
                    "Candidate recommendation skipped jobId={0}: {1}",
                    new Object[]{job.getJobId(),
                        JobMatchingCriteria.NO_ACTIVE_CRITERIA_MESSAGE});
            return;
        }

        CvMatchResult matchResult = scoreSystemCv(job, cv, jobSkills,
                cvSkills, experiences, projects, educations, certificates);
        candidate.setTitle(job.getTitle());
        candidate.setCreatedAt(job.getCreatedAt());
        candidate.setMatchResult(matchResult);
        candidate.setMatchScore(matchResult.getTotalScore());
        candidate.setMatchLevel(resolveMatchLevel(matchResult.getTotalScore()));
        scored.add(candidate);
    }

    static CvMatchResult scoreSystemCv(Job job, Cv cv,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<WorkExperience> experiences, List<Project> projects,
            List<Education> educations, List<Certificate> certificates) {
        return CvMatchingService.matchSystemCv(job, cv, jobSkills, cvSkills,
                experiences, projects, educations, certificates);
    }

    static CvMatchResult scoreSystemCv(Job job, Cv cv,
            List<Skill> jobSkills, List<Skill> cvSkills,
            List<WorkExperience> experiences, List<Project> projects,
            List<Education> educations, List<Certificate> certificates,
            SemanticSkillRelationClient semanticSkillRelationClient) {
        return CvMatchingService.matchSystemCv(job, cv, jobSkills, cvSkills,
                experiences, projects, educations, certificates,
                semanticSkillRelationClient);
    }

    static List<JobMatchResult> rankAndLimit(List<JobMatchResult> results,
            int recommendLimit) {
        List<JobMatchResult> ranked = new ArrayList<>(safeList(results));
        ranked.sort(RANKING);
        int safeLimit = Math.max(0, recommendLimit);
        if (ranked.size() <= safeLimit) {
            return ranked;
        }
        return new ArrayList<>(ranked.subList(0, safeLimit));
    }

    static String resolveMatchLevel(double score) {
        if (score >= 80.0) {
            return "Phù hợp cao";
        }
        if (score >= 65.0) {
            return "Phù hợp khá";
        }
        if (score >= 50.0) {
            return "Cân nhắc";
        }
        if (score >= 35.0) {
            return "Cân nhắc thấp";
        }
        return "Phù hợp thấp";
    }

    private static <T> List<T> safeList(List<T> values) {
        return values == null ? new ArrayList<>() : values;
    }
}
