//package controllers.authentication;
//
//import dal.UserDAO;
//import java.io.IOException;
//import java.io.PrintWriter;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.time.LocalDate;
//import utils.ValidationUtils;
//
//@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
//public class RegisterServlet extends HttpServlet {
//
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        request.getRequestDispatcher(
//                "/view/authentication/candidate-register.jsp"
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
//        String role = request.getParameter("role");
//        String confirmPassword = request.getParameter("confirmPassword");
//        String phoneNumber = request.getParameter("phoneNumber");
//        String dateOfBirth = request.getParameter("dateOfBirth");
//        String gender = request.getParameter("gender");
//        String address = request.getParameter("address");
//        String description = request.getParameter("description");
//
//        if (!password.equals(confirmPassword)) {
//            request.setAttribute("passwordError",
//                    "Mật khẩu xác nhận không khớp!");
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidFullName(fullName)) {
//            request.setAttribute(
//                    "error",
//                    "Họ và tên không được chứa số và kí tự đặc biệt"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        };
//
//        if (!ValidationUtils.isValidUsername(username)) {
//
//            request.setAttribute(
//                    "error",
//                    "Tên người dùng phải không dấu, có thể có số và _"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidEmail(email)) {
//
//            request.setAttribute(
//                    "error",
//                    "Lỗi định dạng email!"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidPassword(password)) {
//
//            request.setAttribute(
//                    "error",
//                    "Mật khẩu phải có ít nhất 1 chữ hoa, 1 chữ thường, 1 số và tối thiểu 8 kí tự!"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidPhoneNumber(phoneNumber)) {
//            request.setAttribute(
//                    "error",
//                    "Số điện thoại phải bắt đầu bằng số 0 và tồn tại 10 số!"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        if (ValidationUtils.isNullOrEmpty(gender)) {
//
//            request.setAttribute(
//                    "error",
//                    "Vui lòng chọn giới tính!"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        if (ValidationUtils.isNullOrEmpty(dateOfBirth)) {
//
//            request.setAttribute(
//                    "error",
//                    "Ngày sinh không được để trống!"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        if (!ValidationUtils.isValidDateOfBirth(dateOfBirth)) {
//
//            request.setAttribute(
//                    "error",
//                    "Người dùng phải từ 15 tuổi trở lên!"
//            );
//
//            forwardToRegisterPage(role, request, response);
//            return;
//        }
//
//        LocalDate dob = LocalDate.parse(dateOfBirth);
//
//        UserDAO userDAO = new UserDAO();
//        if (userDAO.isEmailExist(email)) {
//            request.setAttribute("error", "Đã tồn tại email! Hãy đăng nhập");
//
//            if (role.equals("CANDIDATE")) {
//                request.getRequestDispatcher("/view/authentication/candidate-register.jsp")
//                        .forward(request, response);
//            } else if (role.equals("RECRUITER")) {
//                request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                        .forward(request, response);
//            }
//
//            return;
//        }
//        boolean success = userDAO.register(
//                username,
//                fullName,
//                email,
//                password,
//                role,
//                dob,
//                gender,
//                phoneNumber,
//                address,
//                description
//        );
//
//        if (success) {
//
//            request.getSession().setAttribute(
//                    "success",
//                    "Tạo tài khoản thành công! Hãy đăng nhập"
//            );
//
//            //response.sendRedirect(request.getContextPath() + "/view/authentication/login.jsp");
//            response.sendRedirect(
//                    request.getContextPath() + "/login"
//            );
//        } else {
//
//            request.setAttribute("error", "Register failed!");
//
//            if (role.equals("CANDIDATE")) {
//                request.getRequestDispatcher("/view/authentication/candidate-register.jsp")
//                        .forward(request, response);
//            } else if (role.equals("RECRUITER")) {
//                request.getRequestDispatcher("/view/authentication/recruiter-register.jsp")
//                        .forward(request, response);
//            }
//        }
//    }
//
//    private void forwardToRegisterPage(
//            String role,
//            HttpServletRequest request,
//            HttpServletResponse response)
//            throws ServletException, IOException {
//
//        if (role.equals("CANDIDATE")) {
//
//            request.getRequestDispatcher(
//                    "/view/authentication/candidate-register.jsp")
//                    .forward(request, response);
//
//        } else {
//
//            request.getRequestDispatcher(
//                    "/view/authentication/recruiter-register.jsp")
//                    .forward(request, response);
//        }
//    }
//
//    @Override
//    public String getServletInfo() {
//        return "Short description";
//    }// </editor-fold>
//
//}

package controllers.authentication;

import dal.UserDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import utils.ValidationUtils;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher(
                "/view/authentication/candidate-register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = request.getParameter("fullName");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // GIỮ NGUYÊN ROLE TỪ FORM, KHÔNG HARD-CODE CANDIDATE
        String role = request.getParameter("role");

        String confirmPassword = request.getParameter("confirmPassword");
        String phoneNumber = request.getParameter("phoneNumber");
        String dateOfBirth = request.getParameter("dateOfBirth");
        String gender = request.getParameter("gender");
        String address = request.getParameter("address");
        String description = request.getParameter("description");

        /*
         * Kiểm tra theo thứ tự field trên form.
         */

        String validationError
                = ValidationUtils.getUsernameError(username);

        if (validationError != null) {
            request.setAttribute("usernameError", validationError);
            forwardToRegisterPage(role, request, response);
            return;
        }

        validationError
                = ValidationUtils.getEmailError(email, "Email");

        if (validationError != null) {
            request.setAttribute("emailError", validationError);
            forwardToRegisterPage(role, request, response);
            return;
        }

        validationError
                = ValidationUtils.getPasswordError(password);

        if (validationError != null) {
            request.setAttribute("passwordError", validationError);
            forwardToRegisterPage(role, request, response);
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
            forwardToRegisterPage(role, request, response);
            return;
        }

        validationError
                = ValidationUtils.getFullNameError(
                        fullName,
                        "Họ và tên",
                        3,
                        100
                );

        if (validationError != null) {
            request.setAttribute("fullNameError", validationError);
            forwardToRegisterPage(role, request, response);
            return;
        }

        validationError
                = ValidationUtils.getPhoneNumberError(
                        phoneNumber,
                        "Số điện thoại"
                );

        if (validationError != null) {
            request.setAttribute(
                    "phoneNumberError",
                    validationError
            );
            forwardToRegisterPage(role, request, response);
            return;
        }

        validationError
                = ValidationUtils.getDateOfBirthError(dateOfBirth);

        if (validationError != null) {
            request.setAttribute(
                    "dateOfBirthError",
                    validationError
            );
            forwardToRegisterPage(role, request, response);
            return;
        }

        if (ValidationUtils.isNullOrEmpty(gender)) {
            request.setAttribute(
                    "genderError",
                    "Vui lòng chọn giới tính!"
            );
            forwardToRegisterPage(role, request, response);
            return;
        }

//        
//        if (!ValidationUtils.isNullOrEmpty(address)) {
//            validationError
//                    = ValidationUtils.getAddressError(
//                            address,
//                            "Địa chỉ"
//                    );
//
//            if (validationError != null) {
//                request.setAttribute(
//                        "addressError",
//                        validationError
//                );
//                forwardToRegisterPage(role, request, response);
//                return;
//            }
//        }

        LocalDate dob = LocalDate.parse(dateOfBirth);

        UserDAO userDAO = new UserDAO();

        if (userDAO.isEmailExist(email)) {
            request.setAttribute(
                    "emailError",
                    "Đã tồn tại email! Hãy đăng nhập."
            );

            forwardToRegisterPage(role, request, response);
            return;
        }

        /*
         * GIỮ NGUYÊN role được gửi từ form.
         */
        boolean success = userDAO.register(
                username,
                fullName,
                email,
                password,
                role,
                dob,
                gender,
                phoneNumber,
                address,
                description
        );

        if (success) {
            request.getSession().setAttribute(
                    "success",
                    "Tạo tài khoản thành công! Hãy đăng nhập"
            );

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

        } else {
            request.setAttribute(
                    "registerError",
                    "Register failed!"
            );

            forwardToRegisterPage(role, request, response);
        }
    }

    private void forwardToRegisterPage(
            String role,
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        /*
         * Dùng "CONSTANT".equals(variable) để tránh NullPointerException,
         * nhưng vẫn giữ nguyên logic điều hướng theo role.
         */
        if ("RECRUITER".equals(role)) {
            request.getRequestDispatcher(
                    "/view/authentication/recruiter-register.jsp"
            ).forward(request, response);

        } else {
            request.getRequestDispatcher(
                    "/view/authentication/candidate-register.jsp"
            ).forward(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }
}
