package filters;

import dal.NotificationDAO;
import dal.company.CompanyDAO;
import enums.CompanyStatus;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import model.Company;
import model.User;

@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    private final NotificationDAO notificationDAO = new NotificationDAO();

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

        if (user != null && user.getUserId() != null) {
            notifyPackageExpiredIfNeeded(user);
            request.setAttribute("headerNotifications",
                    notificationDAO.getLatestByUserId(user.getUserId(), 5));
            request.setAttribute("headerUnreadNotifications",
                    notificationDAO.countUnreadByUserId(user.getUserId()));
            request.setAttribute("sidebarUnreadNotifications",
                    notificationDAO.countUnreadByUserId(user.getUserId()));
        }

        boolean authorized = true;
        if (isCandidateGuestPage(path)) {

            if (isAdmin(user)|| isRecruiter(user)) {

                authorized = false;
            }
        }
        if (uri.contains("/admin/")) {

            authorized = isAdmin(user);

        } else if (uri.contains("/recruiter/")) {

            authorized = isRecruiter(user);

        } else if (uri.contains("/candidate/")) {

            authorized = isCandidate(user);

        } else if (uri.contains("/resubmit-company")) {

            authorized = isRecruiter(user);
        }
        if (isRecruiter(user)
                && company != null
                && company.getStatus()
                == CompanyStatus.REJECTED) {

            boolean allowed
                    = uri.contains("/resubmit-company")
                    || path.equals("/logout");
                    

            if (!allowed) {
                authorized = false;
            }
        }
        // Nếu không có quyền
        if (!authorized) {
            request.setAttribute("backUrl", session.getAttribute("lastValidPage"));
            request.getRequestDispatcher("/view/public/access-denied.jsp").forward(request, response);
            return;
        }
        session.setAttribute("lastValidPage", req.getRequestURI());
        chain.doFilter(request, response);

    }

    private boolean isAdmin(User user) {

        return user != null
                && user.getRole()
                        .getValue()
                        .equalsIgnoreCase("system_admin");
    }

    private boolean isRecruiter(User user) {

        return user != null
                && user.getRole()
                        .getValue()
                        .equalsIgnoreCase("recruiter");
    }

    private boolean isCandidate(User user) {

        return user != null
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
                "PACKAGE_EXPIRED",
                user.getMembershipExpiredAt()
        );
        if (existed) {
            return;
        }

        notificationDAO.createNotification(
                user.getUserId(),
                null,
                "PACKAGE_EXPIRED",
                "Goi da het han",
                "Goi " + user.getMembershipLevel() + " cua ban da het han.",
                getPackageUrl(user)
        );
    }

    private String getPackageUrl(User user) {
        if (isRecruiter(user)) {
            return "/recruiter/packagesRecruiter";
        }
        return "/packages";
    }

    private boolean isCandidateGuestPage(String path) {

        return path.equals("/home")
                || path.equals("/jobs")
                || path.equals("/companies")
                || path.equals("/blog")
                || path.equals("/packages")
                || path.equals("/cv");
    }
}
