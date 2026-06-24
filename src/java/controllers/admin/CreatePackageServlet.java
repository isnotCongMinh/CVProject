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
        String feature = request.getParameter("feature");

        if (feature == null || feature.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/admin/packages");
            return;
        }

        request.setAttribute("feature", feature);

        request.getRequestDispatcher("/view/admin/create-package.jsp")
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

        request.setAttribute("feature", feature);

        if (feature == null || feature.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/admin/packages");
            return;
        }

        if (name == null || name.trim().isEmpty()) {
            request.setAttribute("error", "Tên mức gói không được để trống");
            doGet(request, response);
            return;
        }

        if (packageDAO.existsPackageNameByFeature(name.trim(), feature)) {
            request.setAttribute("error", "Mức gói này đã tồn tại trong gói AI đã chọn!");
            doGet(request, response);
            return;
        }

        try {
            float price = Float.parseFloat(priceStr);
            int duration = Integer.parseInt(durationStr);

            if (price < 0 || duration <= 0) {
                request.setAttribute("error", "Giá hoặc thời hạn không hợp lệ");
                doGet(request, response);
                return;
            }

            AiPackage p = new AiPackage();

            p.setPackageId(UUID.randomUUID().toString());
            p.setName(name.trim());
            p.setPrice(price);
            p.setDurationMonths(duration);

            p.setFeatures(
                    AiPackageFeature.valueOf(feature.toUpperCase())
            );

            if ("candidate".equalsIgnoreCase(feature)) {
                p.setPackageGroup("JD_MATCHING");
            } else if ("recruiter".equalsIgnoreCase(feature)) {
                p.setPackageGroup("CV_SCREENING");
            }

            p.setDescription(description);

            p.setStatus(
                    AiPackageStatus.valueOf(status.toUpperCase())
            );

            boolean success = packageDAO.insertPackage(p);

            if (success) {
                response.sendRedirect(
                        request.getContextPath()
                        + "/admin/package-levels?feature=" + feature
                );
                return;
            }

            request.setAttribute("error", "Không thể tạo mức gói");
            doGet(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Dữ liệu không hợp lệ");
            doGet(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
