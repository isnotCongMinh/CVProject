package filters;

import dal.company.CompanyDAO;
import enums.CompanyStatus;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import model.Company;
import model.User;

@WebFilter("/*")
public class AuthorizationFilter implements Filter {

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
                    = uri.contains("/resubmit-company");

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

    private boolean isCandidateGuestPage(String path) {

        return path.equals("/home")
                || path.equals("/jobs")
                || path.equals("/companies")
                || path.equals("/blog")
                || path.equals("/packages")
                || path.equals("/cv");
    }
}
