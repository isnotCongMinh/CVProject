package controllers.cv;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;
import service.CandidateInvitationService;
import service.CandidateInvitationService.InviteCommand;
import service.CandidateInvitationService.InviteResult;
import service.CandidateInvitationService.ResultType;

@WebServlet(urlPatterns = {"/recruiter/invite-candidate"})
public class RecruiterInviteCandidateController extends HttpServlet {

    public static final String FLASH_TYPE = "inviteFlashType";
    public static final String FLASH_MESSAGE = "inviteFlashMessage";
    public static final String FLASH_CANDIDATE_ID = "inviteFormCandidateId";
    public static final String FLASH_CV_ID = "inviteFormCvId";
    public static final String FLASH_JOB_ID = "inviteFormJobId";
    public static final String FLASH_SUBJECT = "inviteFormSubject";
    public static final String FLASH_BODY = "inviteFormMessage";

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        User sessionUser = session != null
                && session.getAttribute("user") instanceof User
                ? (User) session.getAttribute("user") : null;

        String candidateId = request.getParameter("candidateId");
        String cvId = request.getParameter("cvId");
        String jobId = request.getParameter("jobId");
        String subject = request.getParameter("subject");
        String message = request.getParameter("message");

        InviteResult result;
        try {
            result = new CandidateInvitationService().invite(new InviteCommand(
                    sessionUser == null ? null : sessionUser.getUserId(),
                    candidateId,
                    cvId,
                    jobId,
                    subject,
                    message,
                    buildApplicationBaseUrl(request)));
        } catch (RuntimeException e) {
            System.err.println("Candidate invitation request failed: "
                    + e.getClass().getSimpleName() + ": " + e.getMessage());
            result = new InviteResult(
                    ResultType.SYSTEM_ERROR,
                    "Hệ thống chưa thể gửi lời mời lúc này. "
                    + "Vui lòng thử lại sau.",
                    null);
        }

        if (session == null) {
            session = request.getSession(true);
        }
        session.setAttribute(FLASH_TYPE,
                result.isSuccess() ? "success" : "error");
        session.setAttribute(FLASH_MESSAGE, result.message());

        if (result.isSuccess()) {
            clearFormFlash(session);
        } else {
            session.setAttribute(FLASH_CANDIDATE_ID, safe(candidateId));
            session.setAttribute(FLASH_CV_ID, safe(cvId));
            session.setAttribute(FLASH_JOB_ID, safe(jobId));
            session.setAttribute(FLASH_SUBJECT, safe(subject));
            session.setAttribute(FLASH_BODY, safe(message));
        }

        if (result.type() == ResultType.UNAUTHENTICATED) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        response.sendRedirect(
                request.getContextPath() + "/recruiter/find-cv");
    }

    private String buildApplicationBaseUrl(HttpServletRequest request) {
        StringBuilder baseUrl = new StringBuilder()
                .append(request.getScheme())
                .append("://")
                .append(request.getServerName());
        int port = request.getServerPort();
        boolean defaultPort = ("http".equalsIgnoreCase(request.getScheme())
                && port == 80)
                || ("https".equalsIgnoreCase(request.getScheme())
                && port == 443);
        if (!defaultPort) {
            baseUrl.append(':').append(port);
        }
        baseUrl.append(request.getContextPath());
        return baseUrl.toString();
    }

    private void clearFormFlash(HttpSession session) {
        session.removeAttribute(FLASH_CANDIDATE_ID);
        session.removeAttribute(FLASH_CV_ID);
        session.removeAttribute(FLASH_JOB_ID);
        session.removeAttribute(FLASH_SUBJECT);
        session.removeAttribute(FLASH_BODY);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
