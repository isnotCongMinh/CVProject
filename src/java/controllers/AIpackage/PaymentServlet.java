package controllers.AIpackage;

import config.VNPayConfig;
import dal.PackageDAO;
import dal.PaymentDAO;
import dal.company.CompanyDAO;
import enums.CompanyStatus;
import java.io.IOException;
import java.io.PrintWriter;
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

@WebServlet(name = "PaymentServlet", urlPatterns = {"/payment/vnpay/create"})
public class PaymentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {

            // =========================
            // 1. GET PARAM
            // =========================
            String packageId = request.getParameter("packageId");

            // =========================
            // 2. CHECK LOGIN
            // =========================
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("user") == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            User user = (User) session.getAttribute("user");
            if (user.getRole().name().equalsIgnoreCase("RECRUITER")) {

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
            // =========================
            // 3. GET PACKAGE
            // =========================
            PackageDAO packageDAO = new PackageDAO();
            AiPackage pack = packageDAO.getPackageById(packageId);

            if (pack == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String currentLevel = user.getMembershipLevel();

            if (currentLevel != null
                    && currentLevel.equalsIgnoreCase(pack.getName())) {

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

            PaymentDAO paymentDAO = new PaymentDAO();

            Payment payment = paymentDAO.getPendingPayment(user.getUserId(), pack.getPackageId());

            String paymentId;

            if (payment != null) {
                paymentId = payment.getPaymentId();
            } else {
                paymentId = "PAY" + System.currentTimeMillis();

                payment = new Payment();
                payment.setPaymentId(paymentId);
                payment.setUserId(user.getUserId());
                payment.setPackageId(pack.getPackageId());
                payment.setAmount(pack.getPrice());
                payment.setPaymentMethod("VNPAY");
                payment.setStatus("PENDING");

                paymentDAO.insertPayment(payment);
            }

            // =========================
            // 6. CREATE VNPay URL
            // =========================
            long amount = Math.round(pack.getPrice());

            String paymentUrl = VNPayConfig.buildPaymentUrl(
                    amount,
                    paymentId, // TxnRef = paymentId
                    "Pay_" + pack.getName(),
                    VNPayConfig.getIpAddress(request)
            );

            // =========================
            // 7. REDIRECT TO VNPay
            // =========================
            response.sendRedirect(paymentUrl);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "Payment error");
        }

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
