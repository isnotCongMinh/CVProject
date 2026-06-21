package controllers.admin;

import dal.PackageDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "DeletePackageServlet", urlPatterns = {"/admin/package/delete"})
public class DeletePackageServlet extends HttpServlet {

    private final PackageDAO packageDAO
            = new PackageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String packageId
                = request.getParameter("packageId");

        if (packageId != null
                && !packageId.trim().isEmpty()) {

            packageDAO.deletePackage(packageId);
        }

        response.sendRedirect(
                request.getContextPath()
                + "/admin/packages");

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
