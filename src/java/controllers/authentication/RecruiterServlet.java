package controllers.authentication;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.ValidationUtils;
import dal.UserDAO;
import dal.company.CompanyDAO;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.Part;
import java.io.File;
import java.nio.file.Path;
import java.util.UUID;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
@WebServlet(name = "RecruiterServlet", urlPatterns = {"/recruiterRegister"})
public class RecruiterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/view/authentication/recruiter-register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String phoneNumberRe = request.getParameter("phoneNumberRe");
        String dateOfBirth = request.getParameter("dateOfBirth");

        String companyName = request.getParameter("companyName");
        String taxCode = request.getParameter("taxCode");
        String companySize = request.getParameter("companySize");
        String companyEmail = request.getParameter("companyEmail");
        String phoneNumber = request.getParameter("phoneNumber");
        String websiteUrl = request.getParameter("websiteUrl");
        String address = request.getParameter("address");
        String description = request.getParameter("description");

        UserDAO userDAO = new UserDAO();
        CompanyDAO companyDAO = new CompanyDAO();

        String validationError;

        /*
         * 1. Tên tài khoản
         */
        validationError
                = ValidationUtils.getUsernameError(username);

        if (validationError != null) {
            request.setAttribute("usernameError", validationError);
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * 2. Email đăng nhập
         */
        validationError
                = ValidationUtils.getEmailError(
                        email,
                        "Email đăng nhập"
                );

        if (validationError != null) {
            request.setAttribute("emailError", validationError);
            forwardToRegisterPage(request, response);
            return;
        }

        validationError
                = ValidationUtils.getPhoneNumberError(
                        phoneNumberRe,
                        "Số điện thoại nhà tuyển dụng"
                );

        if (validationError != null) {
            request.setAttribute(
                    "phoneNumberReError",
                    validationError
            );
            forwardToRegisterPage(request, response);
            return;
        }

        validationError
                = ValidationUtils.getDateOfBirthError(dateOfBirth);

        if (validationError != null) {
            request.setAttribute(
                    "dateOfBirthError",
                    validationError
            );
            forwardToRegisterPage(request, response);
            return;
        }

        validationError
                = ValidationUtils.getPasswordError(password);

        if (validationError != null) {
            request.setAttribute("passwordError", validationError);
            forwardToRegisterPage(request, response);
            return;
        }

        validationError
                = ValidationUtils.getConfirmPasswordError(
                        password,
                        confirmPassword
                );

        if (validationError != null) {
            request.setAttribute(
                    "confirmPasswordError",
                    validationError
            );
            forwardToRegisterPage(request, response);
            return;
        }

        validationError
                = ValidationUtils.getFullNameError(
                        fullName,
                        "Người đại diện",
                        3,
                        20
                );

        if (validationError != null) {
            request.setAttribute("fullNameError", validationError);
            forwardToRegisterPage(request, response);
            return;
        }

        validationError
                = ValidationUtils.getCompanyNameError(companyName);

        if (validationError != null) {
            request.setAttribute(
                    "companyNameError",
                    validationError
            );
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * 7. Mã số thuế
         */
        validationError
                = ValidationUtils.getTaxCodeError(taxCode);

        if (validationError != null) {
            request.setAttribute("taxCodeError", validationError);
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * 8. Email công ty
         */
        validationError
                = ValidationUtils.getEmailError(
                        companyEmail,
                        "Email công ty"
                );

        if (validationError != null) {
            request.setAttribute(
                    "companyEmailError",
                    validationError
            );
            forwardToRegisterPage(request, response);
            return;
        }

        validationError
                = ValidationUtils.getPhoneNumberError(
                        phoneNumber,
                        "Số điện thoại công ty"
                );

        if (validationError != null) {
            request.setAttribute(
                    "phoneNumberError",
                    validationError
            );
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * 10. Địa chỉ
         */
        validationError
                = ValidationUtils.getAddressError(
                        address,
                        "Địa chỉ công ty"
                );

        if (validationError != null) {
            request.setAttribute("addressError", validationError);
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * 11. Kiểm tra trùng dữ liệu.
         * Vẫn gọi đúng các DAO cũ của bạn.
         */
        if (userDAO.isEmailExist(email)) {
            request.setAttribute(
                    "emailError",
                    "Email đăng nhập đã tồn tại! Hãy đăng nhập."
            );
            forwardToRegisterPage(request, response);
            return;
        }

        if (companyDAO.checkExistNameCompany(companyName)) {
            request.setAttribute(
                    "companyNameError",
                    "Tên công ty đã tồn tại!"
            );
            forwardToRegisterPage(request, response);
            return;
        }

        if (companyDAO.checkExistEmailCompany(companyEmail)) {
            request.setAttribute(
                    "companyEmailError",
                    "Email công ty đã tồn tại!"
            );
            forwardToRegisterPage(request, response);
            return;
        }

        if (companyDAO.checkExistTaxCodeCompany(taxCode)) {
            request.setAttribute(
                    "taxCodeError",
                    "Mã số thuế đã tồn tại!"
            );
            forwardToRegisterPage(request, response);
            return;
        }

        if (companyDAO.checkExistPhoneNumberCompany(phoneNumber)) {
            request.setAttribute(
                    "phoneNumberError",
                    "Số điện thoại công ty đã tồn tại!"
            );
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * 12. Upload giấy chứng nhận được kiểm tra cuối cùng.
         */
        Part certificatePart
                = request.getPart("registrationCertificate");

        if (certificatePart == null || certificatePart.getSize() == 0) {
            request.setAttribute(
                    "certificateError",
                    "Vui lòng upload giấy chứng nhận đăng ký doanh nghiệp."
            );
            forwardToRegisterPage(request, response);
            return;
        }

        String originalFileName = Path.of(
                certificatePart.getSubmittedFileName()
        ).getFileName().toString();

        String extension = "";

        int dotIndex = originalFileName.lastIndexOf(".");

        if (dotIndex > 0) {
            extension = originalFileName
                    .substring(dotIndex)
                    .toLowerCase();
        }

        if (!extension.equals(".jpg")
                && !extension.equals(".jpeg")
                && !extension.equals(".png")
                && !extension.equals(".pdf")) {

            request.setAttribute(
                    "certificateError",
                    "Chỉ được upload file JPG, PNG hoặc PDF."
            );
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * GIỮ NGUYÊN LOGIC LƯU FILE.
         */
        String newFileName
                = UUID.randomUUID().toString() + extension;

        String uploadFolder
                = getServletContext()
                        .getRealPath("/uploads/certificates");

        File folder = new File(uploadFolder);

        if (!folder.exists()) {
            folder.mkdirs();
        }

        File savedFile = new File(folder, newFileName);

        certificatePart.write(savedFile.getAbsolutePath());

        String registrationCertificatePath
                = "/uploads/certificates/" + newFileName;

        /*
         * GIỮ NGUYÊN LOGIC TẠO RECRUITER.
         */
        String userId = userDAO.registerRecruiter(
                username,
                fullName,
                email,
                password,
                phoneNumberRe,
                dateOfBirth
        );

        if (userId == null) {
            if (savedFile.exists()) {
                savedFile.delete();
            }

            request.setAttribute(
                    "registerError",
                    "Không thể tạo tài khoản!"
            );

            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * GIỮ NGUYÊN LOGIC TẠO COMPANY.
         */
        boolean success = companyDAO.registerCompany(
                userId,
                companyName,
                taxCode,
                companySize,
                address,
                companyEmail,
                phoneNumber,
                websiteUrl,
                description,
                registrationCertificatePath
        );

        if (!success) {
            if (savedFile.exists()) {
                savedFile.delete();
            }

            request.setAttribute(
                    "registerError",
                    "Không thể tạo công ty!"
            );

            forwardToRegisterPage(request, response);
            return;
        }

        request.getSession().setAttribute(
                "success",
                "Đăng ký tài khoản và công ty thành công! "
                + "Vui lòng chờ quản trị viên phê duyệt."
        );

        response.sendRedirect(
                request.getContextPath() + "/login"
        );
    }

    private void forwardToRegisterPage(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/view/authentication/recruiter-register.jsp"
        ).forward(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
