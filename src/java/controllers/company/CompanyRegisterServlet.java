
package controllers.company;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import dal.NotificationDAO;
import dal.company.CompanyDAO;
import enums.CompanyStatus;
import model.Company;
import utils.ValidationUtils;
import jakarta.servlet.annotation.MultipartConfig;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
@WebServlet(name = "CompanyRegisterServlet", urlPatterns = {"/company-register"})
public class CompanyRegisterServlet extends HttpServlet {
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(
                "/view/info/company-info.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/login"
            );
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(
                    request.getContextPath()
                    + "/login"
            );
            return;
        }

        String companyName = request.getParameter("companyName");
        String taxCode = request.getParameter("taxCode");
        String companySize = request.getParameter("companySize");
        String address = request.getParameter("address");
        String email = request.getParameter("email");
        String phoneNumber = request.getParameter("phoneNumber");
        String websiteUrl = request.getParameter("websiteUrl");
        String description = request.getParameter("description");

        if (!ValidationUtils.isValidCompanyName(companyName)) {
            keepFormData(
                    request,
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );
            request.setAttribute("error",
                    "Tên công ty không hợp lệ. Vui lòng chỉ sử dụng chữ cái, số và các ký tự . , & ( ) - _ /");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        if (!ValidationUtils.isValidTaxCode(taxCode)) {
            keepFormData(
                    request,
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );
            request.setAttribute("error",
                    "Mã số thuế không hợp lệ.\n" + "Ví dụ hợp lệ: 0102575014 hoặc 0102575014-001");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            keepFormData(
                    request,
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );
            request.setAttribute("error",
                    "Sai định dạng email!");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        if (!ValidationUtils.isValidAddress(address)) {
            keepFormData(
                    request,
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );
            request.setAttribute("error",
                    "Địa chỉ phải từ 5-255 ký tự");
            request.getRequestDispatcher("/view/info/company-info.jsp")
                    .forward(request, response);
            return;
        }

        CompanyDAO companyDAO = new CompanyDAO();

        Company company = companyDAO.getCompanyByUserID(user.getUserId());

        boolean success = false;

        if (company == null) {

            // lần đầu tạo company
            success = companyDAO.insertCompany(
                    user.getUserId(),
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );

        } else if (company.getStatus() == CompanyStatus.REJECTED) {

            // bị reject -> sửa rồi gửi lại
            success = companyDAO.updateCompany(
                    company.getCompanyId(),
                    companyName,
                    taxCode,
                    companySize,
                    address,
                    email,
                    phoneNumber,
                    websiteUrl,
                    description
            );

        } else {

            response.sendRedirect(
                    request.getContextPath()
                    + "/view/info/waiting-approval.jsp"
            );

            return;
        }
        if (success) {
            notifyAdminsCompanySubmitted(user, companyName);
            session.invalidate();
            response.sendRedirect(
                    request.getContextPath()
                    + "/view/info/waiting-approval.jsp"
            );

            return;
        }

        request.setAttribute(
                "error",
                "Không thể lưu công ty! Hãy thử lại."
        );

        request.getRequestDispatcher(
                "/view/info/company-info.jsp"
        ).forward(request, response);
    }

    private void notifyAdminsCompanySubmitted(User user, String companyName) {
        for (String adminId : notificationDAO.getSystemAdminUserIds()) {
            notificationDAO.createNotification(
                    adminId,
                    user.getUserId(),
                    "COMPANY_SUBMITTED",
                    "Cong ty cho duyet",
                    user.getFullName() + " da gui thong tin cong ty: " + companyName,
                    "/admin/company-management?status=PENDING"
            );
            notificationDAO.createNotification(
                    adminId,
                    user.getUserId(),
                    "NEW_COMPANY_PENDING",
                    "Cong ty moi cho duyet",
                    user.getFullName() + " da gui thong tin cong ty moi: " + companyName,
                    "/admin/company-management?status=PENDING"
            );
        }
    }

    private void keepFormData(HttpServletRequest request,
            String companyName,
            String taxCode,
            String companySize,
            String address,
            String email,
            String phoneNumber,
            String websiteUrl,
            String description) {

        request.setAttribute("companyName", companyName);
        request.setAttribute("taxCode", taxCode);
        request.setAttribute("companySize", companySize);
        request.setAttribute("address", address);
        request.setAttribute("email", email);
        request.setAttribute("phoneNumber", phoneNumber);
        request.setAttribute("websiteUrl", websiteUrl);
        request.setAttribute("description", description);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
