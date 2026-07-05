package controllers.AIpackage;

import dal.PackageDAO;
import enums.Role;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import enums.AiPackageFeature;
import enums.AiPackageStatus;
import java.util.List;
import model.AiPackage;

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

        request.setAttribute(
                "aipackages",
                packages);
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
