package controllers.AIpackage;

import dal.PackageDAO;
import dal.PaymentDAO;
import dal.company.CompanyDAO;
import enums.Role;
import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import enums.AiPackageFeature;
import enums.CompanyStatus;
import java.util.List;
import model.AiPackage;
import model.Company;

@WebServlet(name = "packagesRecruiter", urlPatterns = {"/recruiter/packagesRecruiter"})
public class packagesRecruiter extends HttpServlet {

    private static final String ACTIVE_MENU = "recruiter-packages";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login");

            return;
        }

        User user = (User) session.getAttribute("user");

        AiPackageFeature feature;

        if (user.getRole() == Role.CANDIDATE) {

            feature = AiPackageFeature.CANDIDATE;

        } else if (user.getRole() == Role.RECRUITER) {

            feature = AiPackageFeature.RECRUITER;

        } else {

            response.sendRedirect(
                    request.getContextPath());

            return;
        }

        PackageDAO dao = new PackageDAO();

        List<AiPackage> packages
                = dao.getActivePackagesByFeature(feature);
        CompanyDAO companyDAO = new CompanyDAO();

        Company company = companyDAO.getCompanyByUserID(user.getUserId());

        boolean companyLocked = company != null
                && company.getStatus() == CompanyStatus.LOCKED;
        request.setAttribute(
                "aipackages",
                packages);
        try {
            request.setAttribute(
                    "activePackage",
                    new PaymentDAO().getActivePackageForUser(
                            user.getUserId(), user.getRole()));
        } catch (SQLException e) {
            throw new ServletException(
                    "Could not load the active package", e);
        }
        request.setAttribute("company", company);
        request.setAttribute("companyLocked", companyLocked);
        request.setAttribute("activeMenu", ACTIVE_MENU);

        request.getRequestDispatcher(
                "/view/recruiter/view-package.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
