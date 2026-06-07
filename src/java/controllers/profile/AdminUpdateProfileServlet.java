package controllers.profile;

import dal.UserDAO;
import enums.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.User;
import utils.ValidationUtils;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 12 * 1024 * 1024
)
@WebServlet(name = "AdminUpdateProfileServlet", urlPatterns = {"/admin/update-profile"})
public class AdminUpdateProfileServlet extends HttpServlet {

    private static final String LOGIN_URL = "/login";
    private static final String HOME_URL = "/home";
    private static final String PROFILE_URL = "/admin/profile";
    private static final String UPDATE_PROFILE_URL = "/view/admin/updateAdminProfile.jsp";
    private static final String AVATAR_UPLOAD_PATH = "/uploads/avatars";
    private static final long MAX_IMAGE_SIZE = 10L * 1024L * 1024L;
    private static final DateTimeFormatter DATE_TIME_FORMATTER
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(
            Set.of("jpg", "jpeg", "png", "webp")
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User sessionUser = getAdminFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        User adminUser = userDAO.getUserById(sessionUser.getUserId());

        if (adminUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        forwardToForm(request, response, adminUser, buildFormValues(adminUser),
                new LinkedHashMap<>(), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User sessionUser = getAdminFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        User adminUser = userDAO.getUserById(sessionUser.getUserId());

        if (adminUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        Map<String, String> formValues;
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        Part avatarPart = null;

        try {
            formValues = readFormValues(request);
            avatarPart = request.getPart("avatarFile");
        } catch (IllegalStateException e) {
            formValues = buildFormValues(adminUser);
            fieldErrors.put("avatarFile", "Ảnh đại diện tối đa 10MB.");
            forwardToForm(request, response, adminUser, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        validateFormValues(formValues, avatarPart, adminUser, userDAO, fieldErrors);

        if (!fieldErrors.isEmpty()) {
            forwardToForm(request, response, adminUser, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        String avatarUrl = adminUser.getAvatarUrl();
        if (avatarPart != null && avatarPart.getSize() > 0) {
            avatarUrl = saveAvatar(request, sessionUser.getUserId(), avatarPart, fieldErrors);

            if (!fieldErrors.isEmpty()) {
                forwardToForm(request, response, adminUser, formValues, fieldErrors,
                        "Không thể tải ảnh đại diện.");
                return;
            }
        }

        boolean changed = isProfileChanged(adminUser, avatarUrl, formValues);

        if (!changed) {
            response.sendRedirect(request.getContextPath() + PROFILE_URL);
            return;
        }

        boolean updated = userDAO.updateAdminProfile(
                sessionUser.getUserId(),
                avatarUrl,
                normalize(formValues.get("fullName")),
                normalize(formValues.get("username")),
                normalize(formValues.get("email")),
                normalize(formValues.get("phoneNumber"))
        );

        if (!updated) {
            forwardToForm(request, response, adminUser, formValues, fieldErrors,
                    "Không thể cập nhật hồ sơ. Vui lòng thử lại.");
            return;
        }

        User refreshedUser = userDAO.getUserById(sessionUser.getUserId());
        if (refreshedUser != null) {
            request.getSession().setAttribute("user", refreshedUser);
        }

        response.sendRedirect(request.getContextPath() + PROFILE_URL);
    }

    private User getAdminFromSession(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return null;
        }

        Object sessionUserObject = session.getAttribute("user");

        if (!(sessionUserObject instanceof User)) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return null;
        }

        User sessionUser = (User) sessionUserObject;

        if (sessionUser.getRole() != Role.SYSTEM_ADMIN) {
            response.sendRedirect(request.getContextPath() + HOME_URL);
            return null;
        }

        if (sessionUser.getUserId() == null || sessionUser.getUserId().trim().isEmpty()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return null;
        }

        return sessionUser;
    }

    private Map<String, String> buildFormValues(User adminUser) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(adminUser.getFullName()));
        formValues.put("username", valueOrEmpty(adminUser.getUsername()));
        formValues.put("email", valueOrEmpty(adminUser.getEmail()));
        formValues.put("phoneNumber", valueOrEmpty(adminUser.getPhoneNumber()));

        return formValues;
    }

    private Map<String, String> readFormValues(HttpServletRequest request) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(request.getParameter("fullName")).trim());
        formValues.put("username", valueOrEmpty(request.getParameter("username")).trim());
        formValues.put("email", valueOrEmpty(request.getParameter("email")).trim());
        formValues.put("phoneNumber", valueOrEmpty(request.getParameter("phoneNumber")).trim());

        return formValues;
    }

    private void validateFormValues(Map<String, String> formValues, Part avatarPart,
            User adminUser, UserDAO userDAO, Map<String, String> fieldErrors) {

        String fullName = normalize(formValues.get("fullName"));
        if (fullName != null && fullName.length() > 100) {
            fieldErrors.put("fullName", "Họ và tên tối đa 100 ký tự.");
        }

        String username = normalize(formValues.get("username"));
        if (username == null) {
            fieldErrors.put("username", "Tên đăng nhập không được để trống.");
        } else if (!ValidationUtils.isValidUsername(username)) {
            fieldErrors.put("username", "Tên đăng nhập phải gồm 4-20 ký tự chữ, số hoặc dấu gạch dưới.");
        } else if (userDAO.isUsernameUsedByOtherUser(username, adminUser.getUserId())) {
            fieldErrors.put("username", "Tên đăng nhập đã được sử dụng.");
        }

        String email = normalize(formValues.get("email"));
        if (email == null) {
            fieldErrors.put("email", "Email không được để trống.");
        } else if (!ValidationUtils.isValidEmail(email)) {
            fieldErrors.put("email", "Email không hợp lệ.");
        } else if (userDAO.isEmailUsedByOtherUser(email, adminUser.getUserId())) {
            fieldErrors.put("email", "Email đã được sử dụng.");
        }

        String phoneNumber = normalize(formValues.get("phoneNumber"));
        if (phoneNumber != null && !phoneNumber.matches("^0\\d{9}$")) {
            fieldErrors.put("phoneNumber", "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.");
        }

        validateAvatar(avatarPart, fieldErrors);
    }

    private void validateAvatar(Part avatarPart, Map<String, String> fieldErrors) {

        if (avatarPart == null || avatarPart.getSize() == 0) {
            return;
        }

        if (avatarPart.getSize() > MAX_IMAGE_SIZE) {
            fieldErrors.put("avatarFile", "Ảnh đại diện tối đa 10MB.");
            return;
        }

        String extension = getFileExtension(avatarPart.getSubmittedFileName());

        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            fieldErrors.put("avatarFile", "Ảnh đại diện chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.");
        }
    }

    private String saveAvatar(HttpServletRequest request, String userId, Part avatarPart,
            Map<String, String> fieldErrors) {

        String extension = getFileExtension(avatarPart.getSubmittedFileName());
        String fileName = userId + "_admin_avatar_" + System.currentTimeMillis() + "." + extension;
        String uploadRealPath = request.getServletContext().getRealPath(AVATAR_UPLOAD_PATH);

        if (uploadRealPath == null) {
            fieldErrors.put("avatarFile", "Không thể xác định thư mục lưu ảnh.");
            return null;
        }

        try {
            Path targetDirectory = Paths.get(uploadRealPath);
            Files.createDirectories(targetDirectory);
            Files.copy(avatarPart.getInputStream(), targetDirectory.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);

            return AVATAR_UPLOAD_PATH.substring(1) + "/" + fileName;
        } catch (IOException e) {
            fieldErrors.put("avatarFile", "Không thể lưu ảnh đại diện.");
            return null;
        }
    }

    private String getFileExtension(String submittedFileName) {

        if (submittedFileName == null || submittedFileName.trim().isEmpty()) {
            return "";
        }

        String fileName = Paths.get(submittedFileName).getFileName().toString();
        int lastDotIndex = fileName.lastIndexOf('.');

        if (lastDotIndex < 0 || lastDotIndex == fileName.length() - 1) {
            return "";
        }

        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    private boolean isProfileChanged(User adminUser, String avatarUrl, Map<String, String> formValues) {

        return !isSameText(adminUser.getAvatarUrl(), avatarUrl)
                || !isSameText(adminUser.getFullName(), normalize(formValues.get("fullName")))
                || !isSameText(adminUser.getUsername(), normalize(formValues.get("username")))
                || !isSameText(adminUser.getEmail(), normalize(formValues.get("email")))
                || !isSameText(adminUser.getPhoneNumber(), normalize(formValues.get("phoneNumber")));
    }

    private boolean isSameText(String currentValue, String submittedValue) {
        return Objects.equals(normalize(currentValue), normalize(submittedValue));
    }

    private String normalize(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    private String valueOrEmpty(String value) {

        if (value == null) {
            return "";
        }

        return value;
    }

    private String formatDateTime(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "Chưa cập nhật";
        }

        return dateTime.format(DATE_TIME_FORMATTER);
    }

    private String formatRole(Role role) {

        if (role == Role.SYSTEM_ADMIN) {
            return "Quản trị viên hệ thống";
        }

        if (role == null) {
            return "Chưa cập nhật";
        }

        return role.name();
    }

    private void forwardToForm(HttpServletRequest request, HttpServletResponse response,
            User adminUser, Map<String, String> formValues, Map<String, String> fieldErrors,
            String errorMessage)
            throws ServletException, IOException {

        request.setAttribute("adminUser", adminUser);
        request.setAttribute("profileUser", adminUser);
        request.setAttribute("formValues", formValues);
        request.setAttribute("fieldErrors", fieldErrors);
        request.setAttribute("roleText", formatRole(adminUser.getRole()));
        request.setAttribute("createdAtText", formatDateTime(adminUser.getCreatedAt()));
        request.setAttribute("updatedAtText", formatDateTime(adminUser.getUpdatedAt()));

        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
        }

        request.getRequestDispatcher(UPDATE_PROFILE_URL).forward(request, response);
    }
}
