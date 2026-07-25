package controllers.job;

import dal.CandidateDAO;
import dal.cvapply.ActivityApplyDAO;
import dal.cvapply.AwardApplyDAO;
import dal.cvapply.CertificateApplyDAO;
import dal.cvapply.CvApplyDAO;
import dal.cvapply.EducationApplyDAO;
import dal.cvapply.ProjectApplyDAO;
import dal.cvapply.ReferenceApplyDAO;
import dal.cvapply.WorkExperienceApplyDAO;
import dal.job.JobDAO;
import dal.matching.CvMatchResultDAO;
import dal.skill.SkillDAO;
import enums.ApplyType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import model.Candidate;
import model.CvMatchResult;
import model.Job;
import model.Skill;
import model.User;
import model.cvapply.ActivityApply;
import model.cvapply.AwardApply;
import model.cvapply.CertificateApply;
import model.cvapply.CvApply;
import model.cvapply.EducationApply;
import model.cvapply.ProjectApply;
import model.cvapply.ReferenceApply;
import model.cvapply.WorkExperienceApply;
import utils.AiMatchingDisplayTextFormatter;
import utils.RecruiterJobAccessUtils;

@WebServlet(urlPatterns = {"/recruiter/job-application-detail"})
public class RecruiterJobApplicationDetailController extends HttpServlet {

    private static final String VIEW
            = "/view/recruiter/job-application-detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
        User recruiter = RecruiterJobAccessUtils
                .getAuthenticatedRecruiter(request);
        if (recruiter == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String cvApplyId = trimToNull(request.getParameter("cvApplyId"));
        if (cvApplyId == null) {
            redirectToJobList(request, response);
            return;
        }

        try {
            CvApplyDAO cvApplyDAO = new CvApplyDAO();
            CvApply application = cvApplyDAO.getById(cvApplyId);
            if (application == null) {
                redirectToJobList(request, response);
                return;
            }

            JobDAO jobDAO = new JobDAO();
            if (!RecruiterJobAccessUtils.canManageJob(
                    request, jobDAO, application.getJobId(), recruiter)) {
                redirectToJobList(request, response);
                return;
            }

            Job job = jobDAO.getJobDetail(application.getJobId());
            if (job == null) {
                redirectToJobList(request, response);
                return;
            }

            boolean isUploadedCv
                    = application.getApplyType() == ApplyType.ATTACHED_CV;
            CvMatchResult matchResult = new CvMatchResultDAO()
                    .getByCvApplyIdAndJobId(cvApplyId,
                            application.getJobId());
            if (application.getScore() != null
                    && (matchResult == null
                    || matchResult.getTotalScore() == null)) {
                System.err.println("AI Matching warning: tb_cv_apply.score exists but "
                        + "tb_cv_match_results is missing for cvApplyId="
                        + cvApplyId + ", jobId=" + application.getJobId());
            }

            List<Skill> skills = Collections.emptyList();
            List<WorkExperienceApply> workExperiences = Collections.emptyList();
            List<EducationApply> educations = Collections.emptyList();
            List<ProjectApply> projects = Collections.emptyList();
            List<ActivityApply> activities = Collections.emptyList();
            List<CertificateApply> certificates = Collections.emptyList();
            List<AwardApply> awards = Collections.emptyList();
            List<ReferenceApply> references = Collections.emptyList();

            String displayAvatarUrl = application.getAvatarUrl();
            String displayExpectedJobTitle = application.getExpectedJobTitle();
            String displayAddress = application.getAddress();
            String displayLinkedinUrl = null;
            String displayGithubUrl = null;
            String displayPortfolioUrl = application.getWebsite();

            CandidateDAO candidateDAO = new CandidateDAO();
            Candidate candidateProfile = candidateDAO
                    .getCandidateById(application.getCandidateId());
            User profileUser = candidateProfile == null
                    || trimToNull(candidateProfile.getUserId()) == null
                    ? null
                    : candidateDAO.getUserById(candidateProfile.getUserId());

            if (candidateProfile != null) {
                displayLinkedinUrl = trimToNull(candidateProfile.getLinkedinUrl());
                displayGithubUrl = trimToNull(candidateProfile.getGithubUrl());
                displayPortfolioUrl = firstNonBlank(
                        displayPortfolioUrl,
                        candidateProfile.getPortfolioUrl());
            }

            if (isUploadedCv) {
                displayAvatarUrl = firstNonBlank(
                        profileUser == null ? null : profileUser.getAvatarUrl(),
                        displayAvatarUrl);
                displayExpectedJobTitle = firstNonBlank(
                        candidateProfile == null ? null : candidateProfile.getJobTitle(),
                        displayExpectedJobTitle);
                displayAddress = firstNonBlank(
                        profileUser == null ? null : profileUser.getAddress(),
                        displayAddress);
            } else {
                skills = new SkillDAO().getSkillsByCvApplyId(cvApplyId);
                workExperiences = new WorkExperienceApplyDAO().getByCvApplyId(cvApplyId);
                educations = new EducationApplyDAO().getByCvApplyId(cvApplyId);
                projects = new ProjectApplyDAO().getByCvApplyId(cvApplyId);
                activities = new ActivityApplyDAO().getByCvApplyId(cvApplyId);
                certificates = new CertificateApplyDAO().getByCvApplyId(cvApplyId);
                awards = new AwardApplyDAO().getByCvApplyId(cvApplyId);
                references = new ReferenceApplyDAO().getByCvApplyId(cvApplyId);
            }

            application.setLinkedinUrl(displayLinkedinUrl);
            application.setGithubUrl(displayGithubUrl);
            application.setPortfolioUrl(displayPortfolioUrl);

            cvApplyDAO.markAsRead(cvApplyId, application.getJobId());
            application.setIsReading(true);

            request.setAttribute("job", job);
            request.setAttribute("cvApply", application);
            request.setAttribute("isUploadedCv", isUploadedCv);
            request.setAttribute("displayAvatarUrl", displayAvatarUrl);
            request.setAttribute("displayExpectedJobTitle", displayExpectedJobTitle);
            request.setAttribute("displayAddress", displayAddress);
            request.setAttribute("displayLinkedinUrl", displayLinkedinUrl);
            request.setAttribute("displayGithubUrl", displayGithubUrl);
            request.setAttribute("displayPortfolioUrl", displayPortfolioUrl);
            request.setAttribute("hasMatchingScore",
                    matchResult != null && matchResult.getTotalScore() != null);
            request.setAttribute("matchResult", matchResult);
            request.setAttribute("displayMatchedSkills",
                    AiMatchingDisplayTextFormatter.formatMatchedSkills(matchResult));
            request.setAttribute("displayMissingSkills",
                    AiMatchingDisplayTextFormatter.formatMissingSkills(matchResult));
            request.setAttribute("displayRelatedSkillItems",
                    AiMatchingDisplayTextFormatter.formatRelatedSkillItems(matchResult));
            request.setAttribute("displayEvidenceItems",
                    AiMatchingDisplayTextFormatter.formatEvidenceItems(matchResult));
            request.setAttribute("displayStrengths",
                    AiMatchingDisplayTextFormatter.formatStrengths(matchResult));
            request.setAttribute("displayStrengthItems",
                    AiMatchingDisplayTextFormatter.formatStrengthItems(matchResult));
            request.setAttribute("displayWeaknesses",
                    AiMatchingDisplayTextFormatter.formatWeaknesses(matchResult));
            request.setAttribute("displayWeaknessItems",
                    AiMatchingDisplayTextFormatter.formatWeaknessItems(matchResult));
            request.setAttribute("displayAiSummary",
                    AiMatchingDisplayTextFormatter.formatSummary(matchResult));
            request.setAttribute("displayOverview",
                    AiMatchingDisplayTextFormatter.formatOverview(matchResult));
            request.setAttribute("skills", skills);
            request.setAttribute("workExperiences", workExperiences);
            request.setAttribute("educations", educations);
            request.setAttribute("projects", projects);
            request.setAttribute("activities", activities);
            request.setAttribute("certificates", certificates);
            request.setAttribute("awards", awards);
            request.setAttribute("references", references);
            request.setAttribute("dateFormatter",
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            request.setAttribute("monthFormatter",
                    DateTimeFormatter.ofPattern("MM/yyyy"));
            request.setAttribute("dateTimeFormatter",
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            request.setAttribute("linkedinHref",
                    resolveWebsite(displayLinkedinUrl));
            request.setAttribute("githubHref",
                    resolveWebsite(displayGithubUrl));
            request.setAttribute("portfolioHref",
                    resolveWebsite(displayPortfolioUrl));
            request.setAttribute("attachmentHref",
                    isUploadedCv
                            ? resolveUploadedCvUrl(request, application.getAttachmentUrl())
                            : resolveResourceUrl(request, application.getAttachmentUrl()));
            request.setAttribute("attachmentFileType",
                    resolveAttachmentFileType(application.getAttachmentUrl()));
            request.getRequestDispatcher(VIEW).forward(request, response);
        } catch (RuntimeException e) {
            redirectToJobList(request, response);
        }
    }

    private void redirectToJobList(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/recruiter/job-list");
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String resolveWebsite(String website) {
        if (website == null || website.isBlank()) {
            return null;
        }
        String normalized = website.trim();
        if (normalized.startsWith("https://")
                || normalized.startsWith("http://")) {
            return normalized;
        }
        return null;
    }

    private String resolveResourceUrl(HttpServletRequest request, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.startsWith("https://")
                || normalized.startsWith("http://")) {
            return normalized;
        }
        if (normalized.startsWith("/")) {
            return request.getContextPath() + normalized;
        }
        return request.getContextPath() + "/" + normalized;
    }

    private String resolveUploadedCvUrl(HttpServletRequest request, String value) {
        String normalized = trimToNull(value);
        if (normalized == null || !hasSupportedCvExtension(normalized)) {
            return null;
        }
        return resolveResourceUrl(request, normalized);
    }

    private boolean hasSupportedCvExtension(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        int queryIndex = normalized.indexOf('?');
        if (queryIndex >= 0) {
            normalized = normalized.substring(0, queryIndex);
        }
        int fragmentIndex = normalized.indexOf('#');
        if (fragmentIndex >= 0) {
            normalized = normalized.substring(0, fragmentIndex);
        }
        return normalized.endsWith(".pdf")
                || normalized.endsWith(".doc")
                || normalized.endsWith(".docx");
    }

    private String resolveAttachmentFileType(String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return "other";
        }

        normalized = normalized.toLowerCase(Locale.ROOT);
        int suffixIndex = normalized.length();
        int queryIndex = normalized.indexOf('?');
        int fragmentIndex = normalized.indexOf('#');

        if (queryIndex >= 0) {
            suffixIndex = Math.min(suffixIndex, queryIndex);
        }
        if (fragmentIndex >= 0) {
            suffixIndex = Math.min(suffixIndex, fragmentIndex);
        }

        String filePath = normalized.substring(0, suffixIndex);
        if (filePath.endsWith(".pdf")) {
            return "pdf";
        }
        if (filePath.endsWith(".docx")) {
            return "docx";
        }
        return "other";
    }

    private String firstNonBlank(String preferred, String fallback) {
        String normalizedPreferred = trimToNull(preferred);
        return normalizedPreferred == null ? trimToNull(fallback) : normalizedPreferred;
    }
}
