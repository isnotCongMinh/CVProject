package controllers.AIpackage;

import config.VNPaySecure;
import dal.PackageDAO;
import dal.PaymentDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Payment;

@WebServlet(name = "VNPayReturnServlet", urlPatterns = {"/payment/vnpay/return"})
public class VNPayReturnServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {

            // =========================
            // 1. GET PARAMS
            // =========================
            String txnRef = request.getParameter("vnp_TxnRef");
            String responseCode = request.getParameter("vnp_ResponseCode");
            String transactionNo = request.getParameter("vnp_TransactionNo");
            String secureHash = request.getParameter("vnp_SecureHash");

            // =========================
            // 2. CHECK NULL
            // =========================
            if (txnRef == null || responseCode == null || secureHash == null) {
                response.sendError(400, "Invalid VNPay response");
                return;
            }

            // =========================
            // 3. VERIFY SIGNATURE
            // =========================
            boolean valid = VNPaySecure.verifyReturnUrl(request, secureHash);

            if (!valid) {
                response.sendError(403, "Invalid signature");
                return;
            }

            PaymentDAO dao = new PaymentDAO();

            // =========================
            // 4. GET PAYMENT
            // =========================
            Payment payment = dao.getPaymentById(txnRef);

            if (payment == null) {
                response.sendError(404, "Payment not found");
                return;
            }

            // =========================
            // 5. CHECK IDEMPOTENT
            // =========================
            if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/payment/success");
                return;
            }

            // =========================
            // 6. PROCESS RESULT
            // =========================
            if ("00".equals(responseCode)) {

                // SUCCESS
                dao.updatePaymentSuccess(txnRef, transactionNo);
                String role = dao.getUserRoleByPaymentId(txnRef);
                if ("CANDIDATE".equalsIgnoreCase(role)) {
                    dao.insertCandidatePackage(txnRef);
                } else if ("RECRUITER".equalsIgnoreCase(role)) {
                    dao.insertRecruiterPackage(txnRef);
                }

                dao.updateUserMembership(txnRef);

                request.setAttribute("type", "success");
                request.setAttribute("mess", "Nâng cấp gói thành công!");
                request.setAttribute("href", request.getContextPath() + "/packages");

                request.getRequestDispatcher("/packages")
                        .forward(request, response);
            } else {

                // FAILED
                dao.updatePaymentFailed(txnRef);

                request.setAttribute("type", "error");
                request.setAttribute("mess", "Thanh toán thất bại!");
                request.setAttribute("href", request.getContextPath() + "/packages");

                request.getRequestDispatcher("/packages")
                        .forward(request, response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500, "VNPay return error");
        }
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
