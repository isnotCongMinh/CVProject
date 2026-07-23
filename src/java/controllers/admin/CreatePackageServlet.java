//package controllers.admin;
//
//import dal.PackageDAO;
//import enums.AiPackageFeature;
//import enums.AiPackageStatus;
//import java.io.IOException;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.util.UUID;
//import model.AiPackage;
//
//@WebServlet(name = "CreatePackageServlet", urlPatterns = {"/admin/package/create"})
//public class CreatePackageServlet extends HttpServlet {
//
//    private final PackageDAO packageDAO = new PackageDAO();
//
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        String feature = request.getParameter("feature");
//
//        if (feature == null || feature.isBlank()) {
//            response.sendRedirect(request.getContextPath() + "/admin/packages");
//            return;
//        }
//
//        request.setAttribute("feature", feature);
//
//        request.getRequestDispatcher("/view/admin/create-package.jsp")
//                .forward(request, response);
//    }
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//
//        String name = request.getParameter("name");
//        String priceStr = request.getParameter("price");
//        String durationStr = request.getParameter("durationMonths");
//        String feature = request.getParameter("feature");
//        String description = request.getParameter("description");
//        String status = request.getParameter("status");
//
//        request.setAttribute("nameValue", name);
//        request.setAttribute("priceValue", priceStr);
//        request.setAttribute("durationValue", durationStr);
//        request.setAttribute("descriptionValue", description);
//        request.setAttribute("statusValue", status);
//        request.setAttribute("feature", feature);
//
//        if (feature == null || feature.isBlank()) {
//            response.sendRedirect(request.getContextPath() + "/admin/packages");
//            return;
//        }
//
//        String trimmedName = name == null ? null : name.trim();
//
//        if (trimmedName == null || trimmedName.isEmpty()) {
//            request.setAttribute("nameError", "Tên mức gói không được để trống");
//            forwardToForm(request, response);
//            return;
//        }
//
//        String trimmedPrice = priceStr == null ? null : priceStr.trim();
//        float price;
//
//        if (trimmedPrice == null || trimmedPrice.isEmpty()) {
//            request.setAttribute("priceError", "Giá gói không được để trống");
//            forwardToForm(request, response);
//            return;
//        }
//
//        try {
//            price = Float.parseFloat(trimmedPrice);
//        } catch (NumberFormatException e) {
//            request.setAttribute("priceError", "Giá gói phải là một số hợp lệ");
//            forwardToForm(request, response);
//            return;
//        }
//
//        if (Float.isNaN(price) || Float.isInfinite(price)) {
//            request.setAttribute("priceError", "Giá gói phải là một số hợp lệ");
//            forwardToForm(request, response);
//            return;
//        }
//
//        if (price < 10000 || price > 10000000) {
//            request.setAttribute(
//                    "priceError",
//                    "Giá gói phải từ 10.000 VNĐ đến 10.000.000 VNĐ"
//            );
//            forwardToForm(request, response);
//            return;
//        }
//
//        String trimmedDuration = durationStr == null ? null : durationStr.trim();
//        int duration;
//
//        if (trimmedDuration == null || trimmedDuration.isEmpty()) {
//            request.setAttribute("durationError", "Thời hạn không được để trống");
//            forwardToForm(request, response);
//            return;
//        }
//
//        if (!trimmedDuration.matches("[1-9]\\d*")) {
//            request.setAttribute("durationError", "Thời hạn phải là số nguyên dương");
//            forwardToForm(request, response);
//            return;
//        }
//
//        try {
//            duration = Integer.parseInt(trimmedDuration);
//        } catch (NumberFormatException e) {
//            request.setAttribute("durationError", "Thời hạn phải là số nguyên dương");
//            forwardToForm(request, response);
//            return;
//        }
//
//        if (packageDAO.existsPackageNameByFeature(trimmedName, feature)) {
//            request.setAttribute("nameError", "Mức gói này đã tồn tại trong gói AI đã chọn!");
//            forwardToForm(request, response);
//            return;
//        }
//
//        try {
//
//            AiPackage p = new AiPackage();
//
//            p.setPackageId(UUID.randomUUID().toString());
//            p.setName(trimmedName);
//            p.setPrice(price);
//            p.setDurationMonths(duration);
//
//            p.setFeatures(
//                    AiPackageFeature.valueOf(feature.toUpperCase())
//            );
//
//            if ("candidate".equalsIgnoreCase(feature)) {
//                p.setPackageGroup("JD_MATCHING");
//            } else if ("recruiter".equalsIgnoreCase(feature)) {
//                p.setPackageGroup("CV_SCREENING");
//            }
//
//            p.setDescription(description);
//
//            p.setStatus(
//                    AiPackageStatus.valueOf(status.toUpperCase())
//            );
//
//            boolean success = packageDAO.insertPackage(p);
//
//            if (success) {
//                response.sendRedirect(
//                        request.getContextPath()
//                        + "/admin/package-levels?feature=" + feature
//                );
//                return;
//            }
//
//            request.setAttribute("error", "Không thể tạo mức gói");
//            forwardToForm(request, response);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            request.setAttribute("error", "Dữ liệu không hợp lệ");
//            forwardToForm(request, response);
//        }
//    }
//
//    private void forwardToForm(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        request.getRequestDispatcher("/view/admin/create-package.jsp")
//                .forward(request, response);
//    }
//
//    @Override
//    public String getServletInfo() {
//        return "Short description";
//    }// </editor-fold>
//
//}


package controllers.admin;

import dal.PackageDAO;
import enums.AiPackageFeature;
import enums.AiPackageStatus;
import java.io.IOException;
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

        request.setAttribute("nameValue", name);
        request.setAttribute("priceValue", priceStr);
        request.setAttribute("durationValue", durationStr);
        request.setAttribute("descriptionValue", description);
        request.setAttribute("statusValue", status);
        request.setAttribute("feature", feature);

        if (feature == null || feature.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/admin/packages");
            return;
        }

        String trimmedName = name == null ? null : name.trim();

        if (trimmedName == null || trimmedName.isEmpty()) {
            request.setAttribute("nameError", "Tên mức gói không được để trống");
            forwardToForm(request, response);
            return;
        }

        String trimmedPrice = priceStr == null ? null : priceStr.trim();
        float price;

        if (trimmedPrice == null || trimmedPrice.isEmpty()) {
            request.setAttribute("priceError", "Giá gói không được để trống");
            forwardToForm(request, response);
            return;
        }

        try {
            price = Float.parseFloat(trimmedPrice);
        } catch (NumberFormatException e) {
            request.setAttribute("priceError", "Giá gói phải là một số hợp lệ");
            forwardToForm(request, response);
            return;
        }

        if (Float.isNaN(price) || Float.isInfinite(price)) {
            request.setAttribute("priceError", "Giá gói phải là một số hợp lệ");
            forwardToForm(request, response);
            return;
        }

        if (price < 10000 || price > 10000000) {
            request.setAttribute(
                    "priceError",
                    "Giá gói phải từ 10.000 VNĐ đến 10.000.000 VNĐ"
            );
            forwardToForm(request, response);
            return;
        }

        String trimmedDuration = durationStr == null ? null : durationStr.trim();
        int duration;

        if (trimmedDuration == null || trimmedDuration.isEmpty()) {
            request.setAttribute("durationError", "Thời hạn không được để trống");
            forwardToForm(request, response);
            return;
        }

        if (!trimmedDuration.matches("[1-9]\\d*")) {
            request.setAttribute("durationError", "Thời hạn phải là số nguyên dương");
            forwardToForm(request, response);
            return;
        }

        try {
            duration = Integer.parseInt(trimmedDuration);
        } catch (NumberFormatException e) {
            request.setAttribute("durationError", "Thời hạn phải là số nguyên dương");
            forwardToForm(request, response);
            return;
        }

        if (packageDAO.existsPackageNameByFeature(trimmedName, feature)) {
            request.setAttribute("nameError", "Mức gói này đã tồn tại trong gói AI đã chọn!");
            forwardToForm(request, response);
            return;
        }

        try {

            AiPackage p = new AiPackage();

            p.setPackageId(UUID.randomUUID().toString());
            p.setName(trimmedName);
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
            forwardToForm(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Dữ liệu không hợp lệ");
            forwardToForm(request, response);
        }
    }

    private void forwardToForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/view/admin/create-package.jsp")
                .forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}