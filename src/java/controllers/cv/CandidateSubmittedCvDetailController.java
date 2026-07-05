package controllers.cv;

import dal.candidate.CandidateDAO;
import dal.cvapply.ActivityApplyDAO;
import dal.cvapply.AwardApplyDAO;
import dal.cvapply.CertificateApplyDAO;
import dal.cvapply.CvApplyDAO;
import dal.cvapply.EducationApplyDAO;
import dal.cvapply.ProjectApplyDAO;
import dal.cvapply.ReferenceApplyDAO;
import dal.cvapply.WorkExperienceApplyDAO;
import dal.skill.SkillDAO;
import enums.ApplyType;
import enums.CvStatus;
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

@WebServlet(urlPatterns = {"/candidate/submitted-cv-detail"})
public class CandidateSubmittedCvDetailController extends HttpServlet {

    private static final String VIEW = "/view/candidate/cv/submitted-cv-detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null || user.getRole() == null
                || !"candidate".equalsIgnoreCase(user.getRole().getValue())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String cvApplyId = trimToNull(request.getParameter("cvApplyId"));
        if (cvApplyId == null) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Khong tim thay CV da nop.");
            request.getRequestDispatcher(VIEW).forward(request, response);
            return;
        }

        Candidate candidate = new CandidateDAO().getCandidateDetailByUserId(user.getUserId());
        if (candidate == null || candidate.getCandidateId() == null) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Khong tim thay thong tin ung vien.");
            request.getRequestDispatcher(VIEW).forward(request, response);
            return;
        }

        CvApply application = new CvApplyDAO().getById(cvApplyId);
        if (application == null
                || !candidate.getCandidateId().equals(application.getCandidateId())) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "CV da nop khong ton tai hoac ban khong co quyen xem.");
            request.getRequestDispatcher(VIEW).forward(request, response);
            return;
        }

        if (application.getApplyType() == ApplyType.ATTACHED_CV) {
            String attachmentUrl = resolveResourceUrl(request, application.getAttachmentUrl());
            if (attachmentUrl != null) {
                response.sendRedirect(attachmentUrl);
                return;
            }
        }

        List<Skill> skills = Collections.emptyList();
        List<WorkExperienceApply> workExperiences = Collections.emptyList();
        List<EducationApply> educations = Collections.emptyList();
        List<ProjectApply> projects = Collections.emptyList();
        List<ActivityApply> activities = Collections.emptyList();
        List<CertificateApply> certificates = Collections.emptyList();
        List<AwardApply> awards = Collections.emptyList();
        List<ReferenceApply> references = Collections.emptyList();

        if (application.getApplyType() == ApplyType.SYSTEM_CV) {
            skills = new SkillDAO().getSkillsByCvApplyId(cvApplyId);
            workExperiences = new WorkExperienceApplyDAO().getByCvApplyId(cvApplyId);
            educations = new EducationApplyDAO().getByCvApplyId(cvApplyId);
            projects = new ProjectApplyDAO().getByCvApplyId(cvApplyId);
            activities = new ActivityApplyDAO().getByCvApplyId(cvApplyId);
            certificates = new CertificateApplyDAO().getByCvApplyId(cvApplyId);
            awards = new AwardApplyDAO().getByCvApplyId(cvApplyId);
            references = new ReferenceApplyDAO().getByCvApplyId(cvApplyId);
        }

        request.setAttribute("cvApply", application);
        request.setAttribute("displayAvatarUrl",
                resolveResourceUrl(request, application.getAvatarUrl()));
        request.setAttribute("hasCareerObjective",
                hasDisplayText(application.getCareerObjective()));
        request.setAttribute("hasHobby", hasDisplayText(application.getHobby()));
        String websiteDisplayText = trimToNull(application.getWebsite());
        request.setAttribute("websiteDisplayText", websiteDisplayText);
        request.setAttribute("websiteHref", buildWebsiteHref(websiteDisplayText));
        request.setAttribute("submittedCvStatusText",
                formatCvStatus(application.getCvStatusSnapshot()));
        request.setAttribute("submittedCvStatusBadgeClass",
                getCvStatusBadgeClass(application.getCvStatusSnapshot()));
        request.setAttribute("skills", skills);
        request.setAttribute("workExperiences", workExperiences);
        request.setAttribute("educations", educations);
        request.setAttribute("projects", projects);
        request.setAttribute("activities", activities);
        request.setAttribute("certificates", certificates);
        request.setAttribute("awards", awards);
        request.setAttribute("references", references);
        request.setAttribute("dateFormatter", DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        request.setAttribute("monthFormatter", DateTimeFormatter.ofPattern("MM/yyyy"));
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private boolean hasDisplayText(String value) {
        return trimToNull(value) != null;
    }

    private String buildWebsiteHref(String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return null;
        }

        String lowerValue = normalized.toLowerCase(Locale.ROOT);
        if (lowerValue.startsWith("http://") || lowerValue.startsWith("https://")) {
            return normalized;
        }
        return "https://" + normalized;
    }

    private String formatCvStatus(CvStatus status) {
        return status == CvStatus.PUBLIC ? "Công khai" : "Riêng tư";
    }

    private String getCvStatusBadgeClass(CvStatus status) {
        return status == CvStatus.PUBLIC
                ? "bg-success-subtle text-success"
                : "bg-danger-subtle text-danger";
    }

    private String resolveResourceUrl(HttpServletRequest request, String value) {
        String normalized = trimToNull(value);
        if (normalized == null) {
            return null;
        }
        if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
            return normalized;
        }

        String contextPath = request.getContextPath();
        if (!contextPath.isBlank()
                && (normalized.equals(contextPath)
                || normalized.startsWith(contextPath + "/"))) {
            return normalized;
        }

        String contextName = contextPath.startsWith("/")
                ? contextPath.substring(1)
                : contextPath;
        if (!contextName.isBlank() && normalized.startsWith(contextName + "/")) {
            return "/" + normalized;
        }
        if (normalized.startsWith("/")) {
            return contextPath + normalized;
        }
        return contextPath + "/" + normalized;
    }
}
