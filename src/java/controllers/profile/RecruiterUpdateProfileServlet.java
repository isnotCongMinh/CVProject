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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.User;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 12 * 1024 * 1024
)
@WebServlet(name = "RecruiterUpdateProfileServlet", urlPatterns = {"/recruiter/update-profile"})
public class RecruiterUpdateProfileServlet extends HttpServlet {

    private static final String LOGIN_URL = "/view/authentication/login.jsp";
    private static final String HOME_URL = "/view/homepage/home-page.jsp";
    private static final String PROFILE_URL = "/recruiter/profile";
    private static final String UPDATE_PROFILE_URL = "/view/recruiter/updateRecruiterProfile.jsp";
    private static final String AVATAR_UPLOAD_PATH = "/uploads/avatars";
    private static final long MAX_IMAGE_SIZE = 10L * 1024L * 1024L;
    private static final int MAX_AGE = 140;
    private static final DateTimeFormatter DATE_OF_BIRTH_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(
            Set.of("jpg", "jpeg", "png", "webp")
    );
    private static final Set<String> ALLOWED_GENDERS = new HashSet<>(
            Set.of("Male", "Female", "Other", "PreferNotToSay")
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User sessionUser = getRecruiterFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        User profileUser = userDAO.getUserById(sessionUser.getUserId());

        if (profileUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        forwardToForm(request, response, profileUser,
                buildFormValues(profileUser), new LinkedHashMap<>(), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User sessionUser = getRecruiterFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        User profileUser = userDAO.getUserById(sessionUser.getUserId());

        if (profileUser == null) {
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
            formValues = buildFormValues(profileUser);
            fieldErrors.put("avatarFile", "Ảnh tải lên tối đa 10MB.");
            forwardToForm(request, response, profileUser, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        validateFormValues(formValues, avatarPart, fieldErrors);

        if (!fieldErrors.isEmpty()) {
            forwardToForm(request, response, profileUser, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        String avatarUrl = profileUser.getAvatarUrl();
        if (avatarPart != null && avatarPart.getSize() > 0) {
            avatarUrl = saveImage(request, sessionUser.getUserId(), avatarPart, AVATAR_UPLOAD_PATH,
                    "avatar", "avatarFile", "Không thể lưu ảnh đại diện.", fieldErrors);

            if (!fieldErrors.isEmpty()) {
                forwardToForm(request, response, profileUser, formValues, fieldErrors,
                        "Không thể tải ảnh đại diện.");
                return;
            }
        }

        LocalDate dateOfBirth = parseDateOrNull(formValues.get("dateOfBirth"));
        boolean userChanged = isUserProfileChanged(profileUser, avatarUrl, formValues, dateOfBirth);

        if (userChanged) {
            boolean userUpdated = userDAO.updateRecruiterUserProfile(
                    sessionUser.getUserId(),
                    avatarUrl,
                    normalize(formValues.get("fullName")),
                    normalize(formValues.get("phoneNumber")),
                    dateOfBirth,
                    normalize(formValues.get("gender"))
            );

            if (!userUpdated) {
                forwardToForm(request, response, profileUser, formValues, fieldErrors,
                        "Không thể cập nhật hồ sơ. Vui lòng thử lại.");
                return;
            }

            User refreshedUser = userDAO.getUserById(sessionUser.getUserId());
            if (refreshedUser != null) {
                request.getSession().setAttribute("user", refreshedUser);
            }
        }

        response.sendRedirect(request.getContextPath() + PROFILE_URL);
    }

    private User getRecruiterFromSession(HttpServletRequest request, HttpServletResponse response)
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

        if (sessionUser.getRole() != Role.RECRUITER) {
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

    private boolean isUserProfileChanged(User profileUser, String avatarUrl,
            Map<String, String> formValues, LocalDate dateOfBirth) {

        return !isSameText(profileUser.getAvatarUrl(), avatarUrl)
                || !isSameText(profileUser.getFullName(), normalize(formValues.get("fullName")))
                || !isSameText(profileUser.getPhoneNumber(), normalize(formValues.get("phoneNumber")))
                || !Objects.equals(profileUser.getDateOfBirth(), dateOfBirth)
                || !isSameText(profileUser.getGender(), normalize(formValues.get("gender")));
    }

    private boolean isSameText(String currentValue, String submittedValue) {

        return Objects.equals(normalize(currentValue), normalize(submittedValue));
    }

    private Map<String, String> buildFormValues(User profileUser) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(profileUser.getFullName()));
        formValues.put("phoneNumber", valueOrEmpty(profileUser.getPhoneNumber()));
        formValues.put("dateOfBirth", profileUser.getDateOfBirth() == null
                ? "" : profileUser.getDateOfBirth().format(DATE_OF_BIRTH_FORMATTER));
        formValues.put("gender", valueOrEmpty(profileUser.getGender()));

        return formValues;
    }

    private Map<String, String> readFormValues(HttpServletRequest request) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(request.getParameter("fullName")).trim());
        formValues.put("phoneNumber", valueOrEmpty(request.getParameter("phoneNumber")).trim());
        formValues.put("dateOfBirth", valueOrEmpty(request.getParameter("dateOfBirth")).trim());
        formValues.put("gender", valueOrEmpty(request.getParameter("gender")).trim());

        return formValues;
    }

    private void validateFormValues(Map<String, String> formValues, Part avatarPart,
            Map<String, String> fieldErrors) {

        validateFullName(formValues.get("fullName"), fieldErrors);
        validatePhone("phoneNumber", formValues.get("phoneNumber"),
                "^0\\d{9}$", "Số điện thoại cá nhân phải gồm 10 chữ số và bắt đầu bằng 0.", fieldErrors);
        validateDateOfBirth(formValues.get("dateOfBirth"), fieldErrors);
        validateGender(formValues.get("gender"), fieldErrors);
        validateImage("avatarFile", avatarPart, "Ảnh đại diện chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.",
                "Ảnh đại diện tối đa 10MB.", fieldErrors);
    }

    private void validateFullName(String fullName, Map<String, String> fieldErrors) {

        String normalizedFullName = valueOrEmpty(fullName).trim();

        if (normalizedFullName.isEmpty()) {
            fieldErrors.put("fullName", "Họ và tên không được để trống.");
            return;
        }

        if (normalizedFullName.length() < 3 || normalizedFullName.length() > 100) {
            fieldErrors.put("fullName", "Họ và tên phải có từ 3 đến 100 ký tự.");
            return;
        }

        if (!normalizedFullName.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            fieldErrors.put("fullName", "Họ và tên không được chứa số và kí tự đặc biệt.");
        }
    }

    private void validatePhone(String fieldName, String phoneNumber, String regex, String message,
            Map<String, String> fieldErrors) {

        if (normalize(phoneNumber) == null) {
            return;
        }

        if (!phoneNumber.matches(regex)) {
            fieldErrors.put(fieldName, message);
        }
    }

    private void validateDateOfBirth(String dateOfBirth, Map<String, String> fieldErrors) {

        if (normalize(dateOfBirth) == null) {
            return;
        }

        if (!dateOfBirth.matches("\\d{2}/\\d{2}/\\d{4}")) {
            fieldErrors.put("dateOfBirth", "Ngày sinh phải có định dạng dd/mm/yyyy.");
            return;
        }

        try {
            LocalDate parsedDate = parseDateOfBirth(dateOfBirth);
            LocalDate currentDate = LocalDate.now();

            if (parsedDate.isAfter(currentDate)) {
                fieldErrors.put("dateOfBirth", "Ngày sinh không được lớn hơn ngày hiện tại.");
                return;
            }

            if (parsedDate.isBefore(currentDate.minusYears(MAX_AGE))) {
                fieldErrors.put("dateOfBirth", "Tuổi không được lớn hơn 140 tuổi");
            }
        } catch (DateTimeParseException e) {
            fieldErrors.put("dateOfBirth", "Ngày sinh không hợp lệ.");
        }
    }

    private void validateGender(String gender, Map<String, String> fieldErrors) {

        if (normalize(gender) == null) {
            return;
        }

        if (!ALLOWED_GENDERS.contains(gender)) {
            fieldErrors.put("gender", "Giới tính không hợp lệ.");
        }
    }

    private void validateImage(String fieldName, Part imagePart, String extensionMessage,
            String sizeMessage, Map<String, String> fieldErrors) {

        if (imagePart == null || imagePart.getSize() == 0) {
            return;
        }

        if (imagePart.getSize() > MAX_IMAGE_SIZE) {
            fieldErrors.put(fieldName, sizeMessage);
            return;
        }

        String extension = getFileExtension(imagePart.getSubmittedFileName());

        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            fieldErrors.put(fieldName, extensionMessage);
        }
    }

    private String saveImage(HttpServletRequest request, String userId, Part imagePart, String uploadPath,
            String filePrefix, String fieldName, String errorMessage, Map<String, String> fieldErrors) {

        String extension = getFileExtension(imagePart.getSubmittedFileName());
        String fileName = userId + "_" + filePrefix + "_" + System.currentTimeMillis() + "." + extension;
        String uploadRealPath = request.getServletContext().getRealPath(uploadPath);

        if (uploadRealPath == null) {
            fieldErrors.put(fieldName, "Không thể xác định thư mục lưu ảnh.");
            return null;
        }

        try {
            Path targetDirectory = Paths.get(uploadRealPath);
            Files.createDirectories(targetDirectory);
            Files.copy(imagePart.getInputStream(), targetDirectory.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);

            return uploadPath.substring(1) + "/" + fileName;
        } catch (IOException e) {
            fieldErrors.put(fieldName, errorMessage);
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

    private LocalDate parseDateOrNull(String value) {

        if (normalize(value) == null) {
            return null;
        }

        return parseDateOfBirth(value);
    }

    private LocalDate parseDateOfBirth(String value) {

        return LocalDate.parse(value, DATE_OF_BIRTH_FORMATTER);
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

    private void forwardToForm(HttpServletRequest request, HttpServletResponse response,
            User profileUser, Map<String, String> formValues,
            Map<String, String> fieldErrors, String errorMessage)
            throws ServletException, IOException {

        request.setAttribute("profileUser", profileUser);
        request.setAttribute("formValues", formValues);
        request.setAttribute("fieldErrors", fieldErrors);

        LocalDate currentDate = LocalDate.now();
        request.setAttribute("dateOfBirthMin", currentDate.minusYears(MAX_AGE).toString());
        request.setAttribute("dateOfBirthMax", currentDate.toString());

        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
        }

        request.getRequestDispatcher(UPDATE_PROFILE_URL).forward(request, response);
    }
}
