package controllers.admin;

import dal.PackageDAO;
import enums.AiPackageFeature;
import enums.AiPackageStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.AiPackage;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "EditPackageServlet", urlPatterns = {"/admin/package/edit"})
public class EditPackageServlet extends HttpServlet {

    private final PackageDAO packageDAO
            = new PackageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String packageId
                = request.getParameter("id");

        AiPackage p
                = packageDAO.getPackageById(packageId);

        if (p == null) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/packages");

            return;
        }

        request.setAttribute("AIPackage", p);

        request.getRequestDispatcher(
                "/view/admin/edit-package.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String packageId
                = request.getParameter("packageId");

        String name
                = request.getParameter("name");

        String priceStr
                = request.getParameter("price");

        String durationStr
                = request.getParameter("durationMonths");

        String feature
                = request.getParameter("feature");

        String description
                = request.getParameter("description");

        String status
                = request.getParameter("status");

        try {

            if (packageDAO.existsPackageNameExceptId(
                    name,
                    packageId)) {

                request.setAttribute(
                        "error",
                        "Tên gói đã tồn tại");

                doGet(request, response);

                return;
            }

            AiPackage p
                    = packageDAO.getPackageById(
                            packageId);

            p.setName(name.trim());

            p.setPrice(
                    Float.parseFloat(priceStr));

            p.setDurationMonths(
                    Integer.parseInt(durationStr));

            p.setFeatures(
                    AiPackageFeature.valueOf(
                            feature.toUpperCase()
                    )
            );

            p.setDescription(description);

            p.setStatus(
                    AiPackageStatus.valueOf(
                            status.toUpperCase()
                    )
            );

            packageDAO.updatePackage(p);

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/packages");

        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute(
                    "error",
                    "Dữ liệu không hợp lệ");

            doGet(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
