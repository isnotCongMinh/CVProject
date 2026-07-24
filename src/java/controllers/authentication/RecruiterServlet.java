///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
// */
//package controllers.authentication;
//
//import java.io.IOException;
//import java.io.PrintWriter;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import utils.ValidationUtils;
//import dal.UserDAO;
//import dal.company.CompanyDAO;
//import jakarta.servlet.annotation.MultipartConfig;
//import jakarta.servlet.http.Part;
//import java.io.File;
//import java.nio.file.Path;
//import java.util.UUID;
//
///**
// *
// * @author ADMIN
// */
//@MultipartConfig(
//        fileSizeThreshold = 1024 * 1024,
//        maxFileSize = 5 * 1024 * 1024,
//        maxRequestSize = 10 * 1024 * 1024
//)
//@WebServlet(name = "RecruiterServlet", urlPatterns = {"/recruiterRegister"})
//public class RecruiterServlet extends HttpServlet {
//
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        request.getRequestDispatcher(
//                "/view/authentication/recruiter-register.jsp"
//        ).forward(request, response);
//    }
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        String fullName = request.getParameter("fullName");
//        String username = request.getParameter("username");
//        String email = request.getParameter("email");
//        String password = request.getParameter("password");
//        String confirmPassword = request.getParameter("confirmPassword");
//
//        String companyName = request.getParameter("companyName");
//        String taxCode = request.getParameter("taxCode");
//        String companySize = request.getParameter("companySize");
//        String companyEmail = request.getParameter("companyEmail");
//        String phoneNumber = request.getParameter("phoneNumber");
//        String websiteUrl = request.getParameter("websiteUrl");
//        String address = request.getParameter("address");
//        String description = request.getParameter("description");
//        Part certificatePart = request.getPart("registrationCertificate");
//
//        String registrationCertificatePath = null;
//
//        if (certificatePart == null || certificatePart.getSize() == 0) {
//            keepFormData(request, fullName, username, email, password,
//                    companyName, taxCode, companySize, address,
//                    companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//
//            request.setAttribute("error", "Vui lòng upload giấy chứng nhận đăng ký doanh nghiệp.");
//
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        String originalFileName = Path.of(
//                certificatePart.getSubmittedFileName()
//        ).getFileName().toString();
//
//        String extension = "";
//
//        int dotIndex = originalFileName.lastIndexOf(".");
//        if (dotIndex > 0) {
//            extension = originalFileName.substring(dotIndex).toLowerCase();
//        }
//
//        if (!extension.equals(".jpg")
//                && !extension.equals(".jpeg")
//                && !extension.equals(".png")
//                && !extension.equals(".pdf")) {
//
//            keepFormData(request, fullName, username, email, password,
//                    companyName, taxCode, companySize, address,
//                    companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//
//            request.setAttribute("error", "Chỉ được upload file JPG, PNG hoặc PDF.");
//
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        UserDAO userDAO = new UserDAO();
//        CompanyDAO companyDAO = new CompanyDAO();
//
//        if (!password.equals(confirmPassword)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute("passwordError",
//                    "Mật khẩu xác nhận không khớp!");
//
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        if (userDAO.isEmailExist(email)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//
//            request.setAttribute("error", "Email đã tồn tại!Hãy đăng nhập");
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        if (companyDAO.checkExistNameCompany(companyName)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//
//            request.setAttribute(
//                    "error",
//                    "Tên công ty đã tồn tại");
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//
//            return;
//        }
//
//        if (companyDAO.checkExistEmailCompany(companyEmail)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//
//            request.setAttribute(
//                    "error",
//                    "Email công ty đã tồn tại");
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//
//            return;
//        }
//
//        if (companyDAO.checkExistTaxCodeCompany(taxCode)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//
//            request.setAttribute(
//                    "error",
//                    "Mã số thuế đã tồn tại");
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//
//            return;
//        }
//
//        if (companyDAO.checkExistPhoneNumberCompany(phoneNumber)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//
//            request.setAttribute(
//                    "error",
//                    "Số điện thoại công ty đã tồn tại");
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//
//            return;
//        }
//
//        if (!ValidationUtils.isValidFullName(fullName)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute(
//                    "error",
//                    "Tên người đại diện không được để trống, chứa số và kí tự đặc biệt"
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp"
//            ).forward(request, response);
//            return;
//        };
//
//        if (!ValidationUtils.isValidUsername(username)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute(
//                    "error",
//                    "Tên người dùng phải có chữ, có thể có số và _"
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp"
//            ).forward(request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidEmail(email)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute(
//                    "error",
//                    "Email để trống hoặc sai định dạng email!"
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp"
//            ).forward(request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidPassword(password)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute(
//                    "error",
//                    "Mật khẩu phải có ít nhất 1 chữ hoa, 1 chữ thường, 1 số và tối thiểu 8 kí tự!"
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp"
//            ).forward(request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidCompanyName(companyName)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute("error",
//                    "Tên công ty để trống hoặc không hợp lệ. Vui lòng chỉ sử dụng chữ cái, số và các ký tự . , & ( ) - _ /");
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidTaxCode(taxCode)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute("error",
//                    "Mã số thuế để trống hoặc không hợp lệ.\n" + "Ví dụ hợp lệ: 0102575014 hoặc 0102575014-001");
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidEmail(companyEmail)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute("error",
//                    "Email công ty để trống hoặc sai định dạng email!");
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidAddress(address)) {
//            keepFormData(request, fullName, username, email, password, companyName, taxCode, companySize, address, companyEmail, phoneNumber, websiteUrl, description, registrationCertificatePath);
//            request.setAttribute("error",
//                    "Địa chỉ phải từ 5-255 ký tự");
//            request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//            return;
//        }
//
//        String newFileName = UUID.randomUUID().toString() + extension;
//
//        String uploadFolder = getServletContext().getRealPath("/uploads/certificates");
//
//        File folder = new File(uploadFolder);
//        if (!folder.exists()) {
//            folder.mkdirs();
//        }
//
//        File savedFile = new File(folder, newFileName);
//
//        certificatePart.write(savedFile.getAbsolutePath());
//
//        registrationCertificatePath = "/uploads/certificates/" + newFileName;
//
//        String userId = userDAO.registerRecruiter(
//                username,
//                fullName,
//                email,
//                password
//        );
//
//        if (userId == null) {
//
//            if (savedFile.exists()) {
//                savedFile.delete();
//            }
//
//            request.setAttribute(
//                    "error",
//                    "Không thể tạo tài khoản!"
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//
//            return;
//        }
//
//        boolean success = companyDAO.registerCompany(
//                userId,
//                companyName,
//                taxCode,
//                companySize,
//                address,
//                companyEmail,
//                phoneNumber,
//                websiteUrl,
//                description,
//                registrationCertificatePath
//        );
//
//        if (!success) {
//
//            if (savedFile.exists()) {
//                savedFile.delete();
//            }
//
//            request.setAttribute(
//                    "error",
//                    "Không thể tạo công ty!"
//            );
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//
//            return;
//        }
//
//        request.getSession().setAttribute(
//                "success",
//                "Đăng ký tài khoản và công ty thành công! Vui lòng chờ quản trị viên phê duyệt."
//        );
//
//        response.sendRedirect(
//                request.getContextPath() + "/login"
//        );
//
//    }
//
//    private void keepFormData(HttpServletRequest request,
//            String fullName,
//            String username,
//            String email,
//            String password,
//            String companyName,
//            String taxCode,
//            String companySize,
//            String address,
//            String companyEmail,
//            String phoneNumber,
//            String websiteUrl,
//            String description,
//            String registrationCertificatePath) {
//
//        request.setAttribute("fullName", fullName);
//        request.setAttribute("username", username);
//        request.setAttribute("email", email);
//        request.setAttribute("companyName", companyName);
//        request.setAttribute("taxCode", taxCode);
//        request.setAttribute("companySize", companySize);
//        request.setAttribute("address", address);
//        request.setAttribute("companyEmail", companyEmail);
//        request.setAttribute("phoneNumber", phoneNumber);
//        request.setAttribute("websiteUrl", websiteUrl);
//        request.setAttribute("description", description);
//        request.setAttribute("savedCertificatePath", registrationCertificatePath);
//    }
//
//    @Override
//    public String getServletInfo() {
//        return "Short description";
//    }// </editor-fold>
//
//}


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

        /*
         * 3. Mật khẩu
         */
        validationError
                = ValidationUtils.getPasswordError(password);

        if (validationError != null) {
            request.setAttribute("passwordError", validationError);
            forwardToRegisterPage(request, response);
            return;
        }

        /*
         * 4. Xác nhận mật khẩu
         */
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

        /*
         * 5. Người đại diện
         */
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

        /*
         * 6. Tên công ty
         */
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

        /*
         * 9. Số điện thoại
         */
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
                password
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