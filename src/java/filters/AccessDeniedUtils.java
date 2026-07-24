package filters;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import model.User;

public class AccessDeniedUtils {

    private AccessDeniedUtils() {
    }

    public static void accessDenied(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        accessDenied(request, response,
                "Bạn không có quyền truy cập vào trang này");
    }

    public static void accessDenied(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {
        accessDenied(request, response, message, null);
    }

    public static void accessDenied(
            HttpServletRequest request,
            HttpServletResponse response,
            String message,
            String preferredBackUrl)
            throws ServletException, IOException {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("accessDenied", Boolean.TRUE);
        HttpSession session = request.getSession(false);

        String currentUrl = request.getRequestURI();
        if (request.getQueryString() != null) {
            currentUrl += "?" + request.getQueryString();
        }

        String lastValidPage = session == null
                ? null : (String) session.getAttribute("lastValidPage");
        String backUrl = AccessDeniedNavigationPolicy.resolveBackUrl(
                currentUrl,
                preferredBackUrl,
                lastValidPage,
                getSafePage(request, session));
        if (session != null) {
            session.setAttribute("lastValidPage", backUrl);
        }

        request.setAttribute("backUrl", backUrl);
        request.setAttribute("accessDeniedMessage", message);

        request.getRequestDispatcher(
                "/view/public/access-denied.jsp")
                .forward(request, response);
    }

    private static String getSafePage(
            HttpServletRequest request,
            HttpSession session) {
        User user = session == null
                ? null : (User) session.getAttribute("user");
        String role = user == null || user.getRole() == null
                ? null : user.getRole().getValue();

        if ("system_admin".equalsIgnoreCase(role)) {
            return request.getContextPath() + "/admin/dashboard";
        }
        if ("recruiter".equalsIgnoreCase(role)) {
            return request.getContextPath() + "/recruiter/dashboard";
        }
        return request.getContextPath() + "/home";
    }
}
