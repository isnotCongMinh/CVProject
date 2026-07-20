package filters;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AccessDeniedUtils {

    private AccessDeniedUtils() {
    }

    public static void accessDenied(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

    HttpSession session = request.getSession(false);

    String backUrl = null;

    if (session != null) {
        backUrl = (String) session.getAttribute("lastValidPage");
    }

    if (backUrl == null || backUrl.isBlank()) {
        backUrl = request.getContextPath() + "/home";
    }

    request.setAttribute("backUrl", backUrl);

    request.getRequestDispatcher(
            "/view/public/access-denied.jsp")
            .forward(request, response);
}
}
