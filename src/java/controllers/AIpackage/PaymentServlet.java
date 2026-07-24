package controllers.AIpackage;

import config.VNPayConfig;
import dal.PackageDAO;
import dal.PaymentDAO;
import dal.company.CompanyDAO;
import enums.AiPackageFeature;
import enums.AiPackageStatus;
import enums.CompanyStatus;
import enums.Role;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AiPackage;
import model.Company;
import model.Payment;
import model.User;
import java.util.UUID;

@WebServlet(name = "PaymentServlet", urlPatterns = {"/payment/vnpay/create"})
public class PaymentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processPaymentRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processPaymentRequest(request, response);
    }

    private void processPaymentRequest(
            HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String packageId = request.getParameter("packageId");
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("user") == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            User user = (User) session.getAttribute("user");

            if (user.getRole() != Role.CANDIDATE
                    && user.getRole() != Role.RECRUITER) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            if (packageId == null || packageId.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Package is required");
                return;
            }

            if (user.getRole() == Role.RECRUITER) {

                CompanyDAO companyDAO = new CompanyDAO();
                Company company = companyDAO.getCompanyByUserID(user.getUserId());

                if (company == null
                        || company.getStatus() == CompanyStatus.LOCKED) {

                    request.setAttribute("type", "error");
                    request.setAttribute(
                            "mess",
                            "Công ty của bạn đang bị khóa nên không thể thanh toán gói dịch vụ."
                    );

                    request.setAttribute(
                            "href",
                            request.getContextPath() + "/recruiter/packagesRecruiter"
                    );

                    request.getRequestDispatcher(
                            "/recruiter/packagesRecruiter"
                    ).forward(request, response);

                    return;
                }
            }

            PackageDAO packageDAO = new PackageDAO();
            AiPackage pack = packageDAO.getPackageById(packageId);

            if (pack == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            AiPackageFeature expectedFeature
                    = user.getRole() == Role.CANDIDATE
                    ? AiPackageFeature.CANDIDATE
                    : AiPackageFeature.RECRUITER;

            if (pack.getStatus() != AiPackageStatus.ACTIVE
                    || pack.getFeatures() != expectedFeature) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Package is not available for this user");
                return;
            }

            PaymentDAO paymentDAO = new PaymentDAO();
            AiPackage activePackage = paymentDAO.getActivePackageForUser(
                    user.getUserId(), user.getRole());

            if (activePackage != null
                    && activePackage.getPackageId().equals(pack.getPackageId())) {

                request.setAttribute("type", "warning");
                request.setAttribute("mess", "Bạn đang sử dụng gói này rồi, không thể đăng ký lại.");

                if (user.getRole().name().equalsIgnoreCase("RECRUITER")) {
                    request.setAttribute("href", request.getContextPath() + "/recruiter/packagesRecruiter");
                    request.getRequestDispatcher("/recruiter/packagesRecruiter")
                            .forward(request, response);
                } else {
                    request.setAttribute("href", request.getContextPath() + "/packages");
                    request.getRequestDispatcher("/packages")
                            .forward(request, response);
                }

                return;
            }

            boolean switchConfirmed = "true".equalsIgnoreCase(
                    request.getParameter("confirmSwitch"));

            if (activePackage != null && !switchConfirmed) {
                request.setAttribute("type", "warning");
                request.setAttribute(
                        "mess",
                        "Bạn cần xác nhận chuyển từ gói "
                        + activePackage.getName()
                        + " sang gói "
                        + pack.getName()
                        + " trước khi thanh toán.");

                if (user.getRole() == Role.RECRUITER) {
                    request.getRequestDispatcher("/recruiter/packagesRecruiter")
                            .forward(request, response);
                } else {
                    request.getRequestDispatcher("/packages")
                            .forward(request, response);
                }
                return;
            }

            Payment requestedPayment = new Payment();
            requestedPayment.setPaymentId(
                    "PAY" + UUID.randomUUID().toString().replace("-", ""));
            requestedPayment.setUserId(user.getUserId());
            requestedPayment.setPackageId(pack.getPackageId());
            requestedPayment.setAmount(pack.getPrice());
            requestedPayment.setPaymentMethod("VNPAY");
            requestedPayment.setStatus("PENDING");

            Payment payment = paymentDAO.getOrCreatePendingPayment(
                    requestedPayment);
            long amount = Math.round(payment.getAmount());

            String paymentUrl = VNPayConfig.buildPaymentUrl(
                    amount,
                    payment.getPaymentId(),
                    "Pay_" + pack.getName(),
                    VNPayConfig.getIpAddress(request)
            );

            response.sendRedirect(paymentUrl);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Payment error");
        }

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
