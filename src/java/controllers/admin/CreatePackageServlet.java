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
import java.util.UUID;
import model.AiPackage;

@WebServlet(name = "CreatePackageServlet", urlPatterns = {"/admin/package/create"})
public class CreatePackageServlet extends HttpServlet {

    private final PackageDAO packageDAO = new PackageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(
                "/view/admin/create-package.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("name");
        String priceStr = request.getParameter("price");
        String durationStr = request.getParameter("durationMonths");
        String feature = request.getParameter("feature");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        if (name == null || name.trim().isEmpty()) {

            request.setAttribute(
                    "error",
                    "Tên gói không được để trống");

            doGet(request, response);
            return;
        }

        if (packageDAO.existsPackageName(name.trim())) {

            request.setAttribute(
                    "error",
                    "Tên gói đã tồn tại");

            doGet(request, response);
            return;
        }

        try {

            float price = Float.parseFloat(priceStr);
            int duration = Integer.parseInt(durationStr);

            AiPackage p = new AiPackage();

            p.setPackageId(
                    UUID.randomUUID().toString());

            p.setName(name.trim());

            p.setPrice(price);

            p.setDurationMonths(duration);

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

            boolean success
                    = packageDAO.insertPackage(p);

            if (success) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/packages");

                return;
            }

            request.setAttribute(
                    "error",
                    "Không thể tạo gói");

            doGet(request, response);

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
