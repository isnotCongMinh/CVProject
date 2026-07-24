package controllers.AIpackage;

import dal.PackageDAO;
import dal.PaymentDAO;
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
import java.util.List;
import model.AiPackage;

@WebServlet(name = "AIPackageListServlet", urlPatterns = {"/packages"})
public class AIPackageListServlet extends HttpServlet {


    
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

        request.getRequestDispatcher(
                "/view/AIPackage/aipackage-list.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }

}
