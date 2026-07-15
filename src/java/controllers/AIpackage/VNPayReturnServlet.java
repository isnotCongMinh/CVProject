package controllers.AIpackage;

import config.VNPaySecure;
import dal.PackageDAO;
import dal.PaymentDAO;
import dal.UserDAO;
import enums.NotificationType;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AiPackage;
import model.Payment;
import model.User;
import service.NotificationService;
import utils.NotificationRoutes;

@WebServlet(name = "VNPayReturnServlet", urlPatterns = {"/payment/vnpay/return"})
public class VNPayReturnServlet extends HttpServlet {
    private final NotificationService notificationService = new NotificationService();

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
            String role = dao.getUserRoleByPaymentId(txnRef);

            String packageActionUrl = NotificationRoutes.packagePage(role);
            String packagePage = request.getContextPath() + packageActionUrl;

            if ("SUCCESS".equalsIgnoreCase(payment.getStatus())) {
                response.sendRedirect(packagePage);
                return;
            }

            if ("00".equals(responseCode)) {

                dao.updatePaymentSuccess(txnRef, transactionNo);

                if ("CANDIDATE".equalsIgnoreCase(role)) {
                    dao.insertCandidatePackage(txnRef);
                } else if ("RECRUITER".equalsIgnoreCase(role)) {
                    dao.insertRecruiterPackage(txnRef);
                }

                dao.updateUserMembership(txnRef);
                AiPackage pack = new PackageDAO().getPackageById(payment.getPackageId());
                String packageName = pack == null ? "AI" : pack.getName();
                notificationService.send(
                        payment.getUserId(),
                        null,
                        NotificationType.PACKAGE_PURCHASED,
                        "Mua goi thanh cong",
                        "Ban da kich hoat goi " + packageName + ".",
                        packageActionUrl
                );
                HttpSession session = request.getSession(false);

                if (session != null && session.getAttribute("user") != null) {
                    User oldUser = (User) session.getAttribute("user");

                    UserDAO userDAO = new UserDAO();
                    User updatedUser = userDAO.getUserById(oldUser.getUserId());

                    session.setAttribute("user", updatedUser);
                }

                request.setAttribute("type", "success");
                request.setAttribute("mess", "Nâng cấp gói thành công!");
                request.setAttribute("href", packagePage);

            } else {

                dao.updatePaymentFailed(txnRef);
                AiPackage pack = new PackageDAO().getPackageById(payment.getPackageId());
                String packageName = pack == null ? "AI" : pack.getName();
                notificationService.send(
                        payment.getUserId(),
                        null,
                        NotificationType.PAYMENT_FAILED,
                        "Thanh toan that bai",
                        "Thanh toan cho goi " + packageName + " that bai.",
                        packageActionUrl
                );

                request.setAttribute("type", "error");
                request.setAttribute("mess", "Thanh toán thất bại!");
                request.setAttribute("href", packagePage);
            }

            if ("CANDIDATE".equalsIgnoreCase(role)
                    || "RECRUITER".equalsIgnoreCase(role)) {
                request.getRequestDispatcher(packageActionUrl)
                        .forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath());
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
