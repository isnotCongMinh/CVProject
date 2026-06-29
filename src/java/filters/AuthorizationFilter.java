package filters;

import dal.NotificationDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import model.User;

@WebFilter("/*")
public class AuthorizationFilter implements Filter {

    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    public void doFilter(ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
                (HttpServletRequest) request;

        HttpServletResponse resp =
                (HttpServletResponse) response;

        HttpSession session =
                req.getSession();

        User user =
                (User) session.getAttribute("user");

        String uri = req.getRequestURI();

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
            request.setAttribute("headerNotifications",
                    notificationDAO.getLatestByUserIdExcludingTypePrefix(user.getUserId(), "BLOG_", 5));
            request.setAttribute("headerUnreadNotifications",
                    notificationDAO.countUnreadByUserIdExcludingTypePrefix(user.getUserId(), "BLOG_"));
        }

        boolean authorized = true;

        // ADMIN
        if (uri.contains("/admin/")) {

            authorized = user != null
                    && user.getRole().getValue()
                            .equalsIgnoreCase("system_admin");
        }

        // RECRUITER
        else if (uri.contains("/recruiter/")) {

            authorized = user != null
                    && user.getRole().getValue()
                            .equalsIgnoreCase("recruiter");
        }

        // CANDIDATE
        else if (uri.contains("/candidate/")) {

            authorized = user != null
                    && user.getRole().getValue()
                            .equalsIgnoreCase("candidate");
        }

        // Nếu không có quyền
        if (!authorized) {
             request.setAttribute(
            "backUrl",
            session.getAttribute("lastValidPage")
    );

            request.getRequestDispatcher(
                    "/view/public/access-denied.jsp")
                    .forward(request, response);

            return;
        }
        session.setAttribute(
        "lastValidPage",
        req.getRequestURI()
);
        chain.doFilter(request, response);
    }
}
