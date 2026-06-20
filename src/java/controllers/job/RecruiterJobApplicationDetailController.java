package controllers.job;

import dal.cvapply.ActivityApplyDAO;
import dal.cvapply.AwardApplyDAO;
import dal.cvapply.CertificateApplyDAO;
import dal.cvapply.CvApplyDAO;
import dal.cvapply.EducationApplyDAO;
import dal.cvapply.ProjectApplyDAO;
import dal.cvapply.ReferenceApplyDAO;
import dal.cvapply.WorkExperienceApplyDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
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

            List<Skill> skills
                    = new SkillDAO().getSkillsByCvApplyId(cvApplyId);
            List<WorkExperienceApply> workExperiences
                    = new WorkExperienceApplyDAO().getByCvApplyId(cvApplyId);
            List<EducationApply> educations
                    = new EducationApplyDAO().getByCvApplyId(cvApplyId);
            List<ProjectApply> projects
                    = new ProjectApplyDAO().getByCvApplyId(cvApplyId);
            List<ActivityApply> activities
                    = new ActivityApplyDAO().getByCvApplyId(cvApplyId);
            List<CertificateApply> certificates
                    = new CertificateApplyDAO().getByCvApplyId(cvApplyId);
            List<AwardApply> awards
                    = new AwardApplyDAO().getByCvApplyId(cvApplyId);
            List<ReferenceApply> references
                    = new ReferenceApplyDAO().getByCvApplyId(cvApplyId);

            cvApplyDAO.markAsRead(cvApplyId, application.getJobId());
            application.setIsReading(true);

            request.setAttribute("job", job);
            request.setAttribute("cvApply", application);
            request.setAttribute("skills", skills);
            request.setAttribute("workExperiences", workExperiences);
            request.setAttribute("educations", educations);
            request.setAttribute("projects", projects);
            request.setAttribute("activities", activities);
            request.setAttribute("certificates", certificates);
            request.setAttribute("awards", awards);
            request.setAttribute("references", references);
            request.setAttribute("isProRecruiter",
                    RecruiterJobAccessUtils.hasActiveProMembership(recruiter));
            request.setAttribute("dateFormatter",
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            request.setAttribute("monthFormatter",
                    DateTimeFormatter.ofPattern("MM/yyyy"));
            request.setAttribute("dateTimeFormatter",
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
            request.setAttribute("websiteHref",
                    resolveWebsite(application.getWebsite()));
            request.setAttribute("attachmentHref",
                    resolveResourceUrl(request, application.getAttachmentUrl()));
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
}
