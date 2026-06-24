
package controllers.admin;

import dal.PackageDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.AiPackage;

@WebServlet(name="PackageLevelServlet", urlPatterns={"/admin/package-levels"})
public class PackageLevelServlet extends HttpServlet {

    private final PackageDAO packageDAO = new PackageDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        String feature = request.getParameter("feature");

        if (feature == null || feature.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/admin/packages");
            return;
        }

        List<AiPackage> packages = packageDAO.searchPackages(
                null,
                feature,
                null,
                "priceAsc"
        );

        request.setAttribute("packages", packages);
        request.setAttribute("feature", feature);

        request.getRequestDispatcher("/view/admin/package-levels.jsp")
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
