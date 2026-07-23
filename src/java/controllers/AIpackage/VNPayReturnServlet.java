package controllers.AIpackage;

import config.VNPaySecure;
import dal.PackageDAO;
import dal.PaymentDAO;
import dal.UserDAO;
import enums.NotificationType;
import java.io.IOException;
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

@WebServlet(
        name = "VNPayReturnServlet",
        urlPatterns = {"/payment/vnpay/return"}
)
public class VNPayReturnServlet extends HttpServlet {

    private final NotificationService notificationService
            = new NotificationService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String txnRef
                    = request.getParameter("vnp_TxnRef");

            String responseCode
                    = request.getParameter("vnp_ResponseCode");

            String transactionNo
                    = request.getParameter("vnp_TransactionNo");

            String secureHash
                    = request.getParameter("vnp_SecureHash");

            if (txnRef == null
                    || responseCode == null
                    || secureHash == null) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid VNPay response"
                );
                return;
            }

            boolean valid
                    = VNPaySecure.verifyReturnUrl(
                            request,
                            secureHash
                    );

            if (!valid) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Invalid signature"
                );
                return;
            }

            PaymentDAO paymentDAO = new PaymentDAO();

            Payment payment
                    = paymentDAO.getPaymentById(txnRef);

            if (payment == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Payment not found"
                );
                return;
            }

            String role
                    = paymentDAO.getUserRoleByPaymentId(txnRef);

            String packageActionUrl
                    = NotificationRoutes.packagePage(role);

            String packagePage
                    = request.getContextPath()
                    + packageActionUrl;

            if ("SUCCESS".equalsIgnoreCase(
                    payment.getStatus())) {

                response.sendRedirect(packagePage);
                return;
            }

            AiPackage aiPackage
                    = new PackageDAO().getPackageById(
                            payment.getPackageId()
                    );

            String packageName
                    = aiPackage == null
                    ? "AI"
                    : aiPackage.getName();

            if ("00".equals(responseCode)) {

                paymentDAO.updatePaymentSuccess(
                        txnRef,
                        transactionNo
                );

                if ("CANDIDATE".equalsIgnoreCase(role)) {

                    paymentDAO.insertCandidatePackage(
                            txnRef
                    );

                } else if ("RECRUITER".equalsIgnoreCase(role)) {

                    paymentDAO.insertRecruiterPackage(
                            txnRef
                    );
                }

                paymentDAO.updateUserMembership(txnRef);

                notificationService.send(
                        payment.getUserId(),
                        null,
                        NotificationType.PACKAGE_PURCHASED,
                        "Mua gói thành công",
                        "Bạn đã kích hoạt gói "
                        + packageName
                        + ".",
                        packageActionUrl
                );

                HttpSession session
                        = request.getSession(false);

                if (session != null
                        && session.getAttribute("user") != null) {

                    User oldUser
                            = (User) session.getAttribute("user");

                    UserDAO userDAO = new UserDAO();

                    User updatedUser
                            = userDAO.getUserById(
                                    oldUser.getUserId()
                            );

                    session.setAttribute(
                            "user",
                            updatedUser
                    );
                }

                request.setAttribute(
                        "type",
                        "success"
                );

                request.setAttribute(
                        "mess",
                        "Nâng cấp gói thành công!"
                );

                request.setAttribute(
                        "href",
                        packagePage
                );

            } else {

                paymentDAO.updatePaymentFailed(txnRef);

                notificationService.send(
                        payment.getUserId(),
                        null,
                        NotificationType.PAYMENT_FAILED,
                        "Thanh toán thất bại",
                        "Thanh toán cho gói "
                        + packageName
                        + " thất bại.",
                        packageActionUrl
                );

                request.setAttribute(
                        "type",
                        "error"
                );

                request.setAttribute(
                        "mess",
                        "Thanh toán thất bại!"
                );

                request.setAttribute(
                        "href",
                        packagePage
                );
            }

            if ("CANDIDATE".equalsIgnoreCase(role)
                    || "RECRUITER".equalsIgnoreCase(role)) {

                request.getRequestDispatcher(
                        packageActionUrl
                ).forward(request, response);

            } else {

                response.sendRedirect(
                        request.getContextPath()
                );
            }

        } catch (Exception e) {
            e.printStackTrace();

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "VNPay return error"
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
    }

    @Override
    public String getServletInfo() {
        return "VNPay return handler";
    }
}
