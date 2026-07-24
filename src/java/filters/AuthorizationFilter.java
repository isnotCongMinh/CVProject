package filters;

import dal.NotificationDAO;
import dal.company.CompanyDAO;
import enums.CompanyStatus;
import enums.NotificationType;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import model.Company;
import model.User;
import service.NotificationService;
import utils.NotificationRoutes;
import dal.job.JobDAO;

@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();

    @Override
    public void doFilter(ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        Company company = getCompany(user);
        String uri = req.getRequestURI();
        String path = uri.substring(req.getContextPath().length());
        // Bỏ qua tài nguyên tĩnh
        if (uri.contains(".css")
                || uri.contains(".js")
                || uri.contains(".png")
                || uri.contains(".jpg")
                || uri.contains(".jpeg")
                || uri.contains(".gif")
                || uri.contains("access-denied.jsp")) {
            chain.doFilter(request, response);
            return;
        }
        boolean companyLocked
                = isRecruiter(user)
                && company != null
                && company.getStatus() == CompanyStatus.LOCKED;

// Truyền sang JSP để ẩn nút tạo tin và các khu vực CV
        request.setAttribute("companyLocked", companyLocked);
        if (user != null && user.getUserId() != null) {
            notifyPackageExpiredIfNeeded(user);
            request.setAttribute("headerNotifications",
                    notificationDAO.getLatestByUserId(user.getUserId(), 5));
            request.setAttribute("headerUnreadNotifications",
                    notificationDAO.countUnreadByUserId(user.getUserId()));
            request.setAttribute("sidebarUnreadNotifications",
                    notificationDAO.countUnreadByUserId(user.getUserId()));
        }

        boolean authorized = AuthorizationPolicy.isAuthorized(
                path,
                user == null ? null : user.getRole(),
                company == null ? null : company.getStatus());
        /*
 * Công ty bị khóa chỉ được xem,
 * không được thực hiện thao tác job và không được truy cập CV.
         */
        boolean deniedBecauseCompanyLocked = authorized
                && companyLocked
                && isLockedCompanyRestrictedPath(path);

        if (deniedBecauseCompanyLocked) {
            authorized = false;
        }
        if (authorized
                && isRecruiter(user)
                && company != null) {

            if (path.equals("/recruiter/edit-job")
                    || path.equals("/recruiter/detail-job")
                    || path.equals("/recruiter/delete-job")) {

                authorized = canManageRecruiterJob(req,
                        user,
                        company);
            }
        }
        // Nếu không có quyền
        if (!authorized) {
            if (deniedBecauseCompanyLocked) {
                session.setAttribute("lastValidPage",
                        req.getContextPath() + "/recruiter/dashboard");
                AccessDeniedUtils.accessDenied(
                        req,
                        resp,
                        "Công ty của bạn đang bị cấm. "
                        + "Bạn không được phép xem hoặc thao tác tại mục này.");
                return;
            }
            if (isRecruiter(user)
                    && company != null
                    && company.getStatus() == CompanyStatus.REJECTED) {
                session.setAttribute("lastValidPage",
                        req.getContextPath() + "/resubmit-company");
            }
            AccessDeniedUtils.accessDenied(req, resp);
            return;
        }

        /*
 * Chỉ lưu trang hợp lệ để quay lại
         */
        chain.doFilter(request, response);

        /*
         * Chỉ lưu URL sau khi controller đã xử lý thành công. Một route có thể
         * đúng role nhưng sai ownership; lưu trước chain sẽ khiến URL bị từ
         * chối trở thành backUrl và gây vòng lặp Access Denied.
         */
        if ("GET".equalsIgnoreCase(req.getMethod())
                && !Boolean.TRUE.equals(
                        request.getAttribute("accessDenied"))
                && resp.getStatus() < HttpServletResponse.SC_BAD_REQUEST) {
            HttpSession currentSession = req.getSession(false);
            if (currentSession != null) {
                String currentUrl = req.getRequestURI();
                if (req.getQueryString() != null) {
                    currentUrl += "?" + req.getQueryString();
                }
                currentSession.setAttribute("lastValidPage", currentUrl);
            }
        }
    }

    private boolean isAdmin(User user) {

        return user != null
                && user.getRole() != null
                && user.getRole()
                        .getValue()
                        .equalsIgnoreCase("system_admin");
    }

    private boolean isRecruiter(User user) {

        return user != null
                && user.getRole() != null
                && user.getRole()
                        .getValue()
                        .equalsIgnoreCase("recruiter");
    }

    private boolean isCandidate(User user) {

        return user != null
                && user.getRole() != null
                && user.getRole()
                        .getValue()
                        .equalsIgnoreCase("candidate");
    }

    private Company getCompany(User user) {
        if (user == null) {
            return null;
        }
        CompanyDAO dao = new CompanyDAO();
        return dao.getCompanyByUserID(user.getUserId());
    }

    private void notifyPackageExpiredIfNeeded(User user) {
        if (user.getMembershipExpiredAt() == null
                || user.getMembershipExpiredAt().isAfter(LocalDateTime.now())
                || user.getMembershipLevel() == null
                || user.getMembershipLevel().equalsIgnoreCase("FREE")) {
            return;
        }

        boolean existed = notificationDAO.existsByUserIdAndTypeAfter(
                user.getUserId(),
                NotificationType.PACKAGE_EXPIRED.name(),
                user.getMembershipExpiredAt()
        );
        if (existed) {
            return;
        }

        notificationService.send(
                user.getUserId(),
                null,
                NotificationType.PACKAGE_EXPIRED,
                "Gói đã hết hạn",
                "Gói " + user.getMembershipLevel() + " của bạn đã hết hạn.",
                getPackageUrl(user)
        );
    }

    private String getPackageUrl(User user) {
        String role = user != null && user.getRole() != null
                ? user.getRole().name() : null;
        return NotificationRoutes.packagePage(role);
    }

    private boolean canManageRecruiterJob(HttpServletRequest req,
            User user,
            Company company) {

        String jobId = req.getParameter("id");

        if (jobId == null || jobId.isBlank()) {
            jobId = req.getParameter("jobId");
        }

        if (jobId == null || jobId.isBlank()) {
            return false;
        }

        JobDAO dao = new JobDAO();

        return dao.canRecruiterManageJob(
                jobId,
                user.getUserId(),
                company.getCompanyId());
    }

    private boolean isLockedCompanyRestrictedPath(String path) {

        return isRecruiterJobActionPath(path)
                || isRecruiterCvPath(path);
    }

    private boolean isRecruiterJobActionPath(String path) {

        return path.equals("/recruiter/createjob")
                || path.equals("/recruiter/edit-job")
                || path.equals("/recruiter/delete-job");
    }

    private boolean isRecruiterCvPath(String path) {

        return path.equals("/recruiter/job-applications")
                || path.equals("/recruiter/job-application-detail")
                || path.equals("/find-cv-detail")
                || path.equals("/recruiter/approve-application")
                || path.equals("/recruiter/reject-application")
                || path.equals("/recruiter/approve-cv")
                || path.equals("/recruiter/reject-cv")
                || path.equals("/recruiter/find-cv")
                || path.equals("/recruiter/invite-candidate")
                || path.equals("/recruiter/cv")
                || path.startsWith("/recruiter/cv/");
    }

}
