package controllers.profile;

import dal.CandidateDAO;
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
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import model.Candidate;
import model.User;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 12 * 1024 * 1024
)
@WebServlet(name = "CandidateUpdateProfileServlet", urlPatterns = {"/candidate/update-profile"})
public class CandidateUpdateProfileServlet extends HttpServlet {

    private static final String LOGIN_URL = "/view/authentication/login.jsp";
    private static final String HOME_URL = "/view/homepage/home-page.jsp";
    private static final String PROFILE_URL = "/candidate/profile";
    private static final String UPDATE_PROFILE_URL = "/view/candidate/updateCandidateProfile.jsp";
    private static final String AVATAR_UPLOAD_PATH = "/uploads/avatars";
    private static final long MAX_AVATAR_SIZE = 10L * 1024L * 1024L;
    private static final int MAX_JOB_TITLE_LENGTH = 255;
    private static final String JOB_TITLE_OTHER = "Other";
    private static final DateTimeFormatter DATE_OF_BIRTH_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Set<String> ALLOWED_AVATAR_EXTENSIONS = new HashSet<>(
            Set.of("jpg", "jpeg", "png", "webp")
    );
    private static final Set<String> ALLOWED_GENDERS = new HashSet<>(
            Set.of("Male", "Female", "Other", "PreferNotToSay")
    );
    private static final Set<String> ALLOWED_EXPERIENCE_VALUES = new HashSet<>(
            Set.of("", "0", "0.5", "1", "2", "3", "4", "5", "6")
    );
    private static final Set<String> PRESET_JOB_TITLES = new HashSet<>(
            Set.of(
                    "Backend Developer",
                    "Frontend Developer",
                    "Fullstack Developer",
                    "Mobile Developer",
                    "Java Developer",
                    "Tester / QA",
                    "Business Analyst",
                    "UI/UX Designer",
                    "Data Analyst",
                    "DevOps Engineer",
                    "Project Manager"
            )
    );
    private static final Set<String> ALLOWED_JOB_TITLE_VALUES = new HashSet<>(
            Set.of(
                    "",
                    "Backend Developer",
                    "Frontend Developer",
                    "Fullstack Developer",
                    "Mobile Developer",
                    "Java Developer",
                    "Tester / QA",
                    "Business Analyst",
                    "UI/UX Designer",
                    "Data Analyst",
                    "DevOps Engineer",
                    "Project Manager",
                    JOB_TITLE_OTHER
            )
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User sessionUser = getCandidateFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        CandidateDAO candidateDAO = new CandidateDAO();

        User profileUser = userDAO.getUserById(sessionUser.getUserId());
        Candidate candidate = getCandidateOrEmpty(candidateDAO, sessionUser.getUserId());

        if (profileUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        forwardToForm(request, response, profileUser, candidate,
                buildFormValues(profileUser, candidate), new LinkedHashMap<>(), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User sessionUser = getCandidateFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        UserDAO userDAO = new UserDAO();
        CandidateDAO candidateDAO = new CandidateDAO();

        User profileUser = userDAO.getUserById(sessionUser.getUserId());
        Candidate candidate = getCandidateOrEmpty(candidateDAO, sessionUser.getUserId());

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
            formValues = buildFormValues(profileUser, candidate);
            fieldErrors.put("avatarFile", "Ảnh đại diện tối đa 10MB.");
            forwardToForm(request, response, profileUser, candidate, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        validateFormValues(formValues, avatarPart, fieldErrors);

        if (!fieldErrors.isEmpty()) {
            forwardToForm(request, response, profileUser, candidate, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        String avatarUrl = profileUser.getAvatarUrl();
        if (avatarPart != null && avatarPart.getSize() > 0) {
            avatarUrl = saveAvatar(request, sessionUser.getUserId(), avatarPart, fieldErrors);

            if (!fieldErrors.isEmpty()) {
                forwardToForm(request, response, profileUser, candidate, formValues, fieldErrors,
                        "Không thể tải ảnh đại diện.");
                return;
            }
        }

        LocalDate dateOfBirth = parseDateOrNull(formValues.get("dateOfBirth"));
        Float yearsOfExperience = parseFloatOrNull(formValues.get("yearsOfExperience"));
        String gender = normalize(formValues.get("gender"));

        boolean userUpdated = userDAO.updateCandidateUserProfile(
                sessionUser.getUserId(),
                avatarUrl,
                normalize(formValues.get("fullName")),
                normalize(formValues.get("phoneNumber")),
                dateOfBirth,
                gender
        );

        boolean candidateUpdated = candidateDAO.saveCandidateProfile(
                sessionUser.getUserId(),
                resolveJobTitleForSave(formValues),
                yearsOfExperience,
                normalize(formValues.get("aboutMe")),
                normalize(formValues.get("linkedinUrl")),
                normalize(formValues.get("githubUrl")),
                normalize(formValues.get("portfolioUrl"))
        );

        if (!userUpdated || !candidateUpdated) {
            forwardToForm(request, response, profileUser, candidate, formValues, fieldErrors,
                    "Không thể cập nhật hồ sơ. Vui lòng thử lại.");
            return;
        }

        response.sendRedirect(request.getContextPath() + PROFILE_URL);
    }

    private User getCandidateFromSession(HttpServletRequest request, HttpServletResponse response)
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

        if (sessionUser.getRole() != Role.CANDIDATE) {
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

    private Candidate getCandidateOrEmpty(CandidateDAO candidateDAO, String userId) {

        Candidate candidate = candidateDAO.getCandidateByUserId(userId);

        if (candidate == null) {
            candidate = new Candidate();
            candidate.setUserId(userId);
        }

        return candidate;
    }

    private Map<String, String> buildFormValues(User profileUser, Candidate candidate) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(profileUser.getFullName()));
        formValues.put("phoneNumber", valueOrEmpty(profileUser.getPhoneNumber()));
        formValues.put("dateOfBirth", profileUser.getDateOfBirth() == null
                ? "" : profileUser.getDateOfBirth().format(DATE_OF_BIRTH_FORMATTER));
        formValues.put("gender", valueOrEmpty(profileUser.getGender()));
        addJobTitleFormValues(formValues, candidate.getJobTitle());
        formValues.put("yearsOfExperience", formatYearsOfExperience(candidate.getYearsOfExperience()));
        formValues.put("aboutMe", valueOrEmpty(candidate.getAboutMe()));
        formValues.put("linkedinUrl", valueOrEmpty(candidate.getLinkedinUrl()));
        formValues.put("githubUrl", valueOrEmpty(candidate.getGithubUrl()));
        formValues.put("portfolioUrl", valueOrEmpty(candidate.getPortfolioUrl()));

        return formValues;
    }

    private Map<String, String> readFormValues(HttpServletRequest request) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(request.getParameter("fullName")).trim());
        formValues.put("phoneNumber", valueOrEmpty(request.getParameter("phoneNumber")).trim());
        formValues.put("dateOfBirth", valueOrEmpty(request.getParameter("dateOfBirth")).trim());
        formValues.put("gender", valueOrEmpty(request.getParameter("gender")).trim());
        formValues.put("jobTitle", valueOrEmpty(request.getParameter("jobTitle")).trim());
        formValues.put("customJobTitle", valueOrEmpty(request.getParameter("customJobTitle")).trim());
        formValues.put("yearsOfExperience", valueOrEmpty(request.getParameter("yearsOfExperience")).trim());
        formValues.put("aboutMe", valueOrEmpty(request.getParameter("aboutMe")).trim());
        formValues.put("linkedinUrl", valueOrEmpty(request.getParameter("linkedinUrl")).trim());
        formValues.put("githubUrl", valueOrEmpty(request.getParameter("githubUrl")).trim());
        formValues.put("portfolioUrl", valueOrEmpty(request.getParameter("portfolioUrl")).trim());

        return formValues;
    }

    private void validateFormValues(Map<String, String> formValues, Part avatarPart,
            Map<String, String> fieldErrors) {

        validatePhone(formValues.get("phoneNumber"), fieldErrors);
        validateDateOfBirth(formValues.get("dateOfBirth"), fieldErrors);
        validateGender(formValues.get("gender"), fieldErrors);
        validateJobTitle(formValues, fieldErrors);
        validateYearsOfExperience(formValues.get("yearsOfExperience"), fieldErrors);
        validateUrl("linkedinUrl", formValues.get("linkedinUrl"), "LinkedIn URL không hợp lệ.", fieldErrors);
        validateUrl("githubUrl", formValues.get("githubUrl"), "GitHub URL không hợp lệ.", fieldErrors);
        validateUrl("portfolioUrl", formValues.get("portfolioUrl"), "Portfolio URL không hợp lệ.", fieldErrors);
        validateAvatar(avatarPart, fieldErrors);
    }

    private void validatePhone(String phoneNumber, Map<String, String> fieldErrors) {

        if (normalize(phoneNumber) == null) {
            return;
        }

        if (!phoneNumber.matches("^0\\d{9}$")) {
            fieldErrors.put("phoneNumber", "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.");
        }
    }

    private void validateDateOfBirth(String dateOfBirth, Map<String, String> fieldErrors) {

        if (normalize(dateOfBirth) == null) {
            return;
        }

        try {
            LocalDate parsedDate = parseDateOfBirth(dateOfBirth);

            if (parsedDate.isAfter(LocalDate.now())) {
                fieldErrors.put("dateOfBirth", "Ngày sinh không được lớn hơn ngày hiện tại.");
            }
        } catch (DateTimeParseException e) {
            fieldErrors.put("dateOfBirth", "Ngày sinh phải có định dạng dd/mm/yyyy.");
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

    private void validateJobTitle(Map<String, String> formValues, Map<String, String> fieldErrors) {

        String jobTitle = valueOrEmpty(formValues.get("jobTitle")).trim();

        if (!ALLOWED_JOB_TITLE_VALUES.contains(jobTitle)) {
            fieldErrors.put("jobTitle", "Chức danh nghề nghiệp không hợp lệ.");
            return;
        }

        if (!JOB_TITLE_OTHER.equals(jobTitle)) {
            return;
        }

        String customJobTitle = valueOrEmpty(formValues.get("customJobTitle")).trim();

        if (customJobTitle.isEmpty()) {
            fieldErrors.put("customJobTitle", "Vui lòng nhập chức danh khác.");
            return;
        }

        if (customJobTitle.length() > MAX_JOB_TITLE_LENGTH) {
            fieldErrors.put("customJobTitle", "Chức danh khác tối đa 255 ký tự.");
            return;
        }

        if (customJobTitle.codePointCount(0, customJobTitle.length()) < 2) {
            fieldErrors.put("customJobTitle", "Chức danh khác phải có ít nhất 2 ký tự.");
        }
    }

    private void validateYearsOfExperience(String yearsOfExperience, Map<String, String> fieldErrors) {

        if (!ALLOWED_EXPERIENCE_VALUES.contains(valueOrEmpty(yearsOfExperience).trim())) {
            fieldErrors.put("yearsOfExperience", "Kinh nghiệm làm việc không hợp lệ.");
        }
    }

    private void validateUrl(String fieldName, String value, String message,
            Map<String, String> fieldErrors) {

        if (normalize(value) == null) {
            return;
        }

        try {
            URI uri = new URI(value);
            String scheme = uri.getScheme();

            if (scheme == null || uri.getHost() == null
                    || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                fieldErrors.put(fieldName, message);
            }
        } catch (URISyntaxException e) {
            fieldErrors.put(fieldName, message);
        }
    }

    private void validateAvatar(Part avatarPart, Map<String, String> fieldErrors) {

        if (avatarPart == null || avatarPart.getSize() == 0) {
            return;
        }

        if (avatarPart.getSize() > MAX_AVATAR_SIZE) {
            fieldErrors.put("avatarFile", "Ảnh đại diện tối đa 10MB.");
            return;
        }

        String extension = getFileExtension(avatarPart.getSubmittedFileName());

        if (!ALLOWED_AVATAR_EXTENSIONS.contains(extension)) {
            fieldErrors.put("avatarFile", "Ảnh đại diện chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.");
        }
    }

    private String saveAvatar(HttpServletRequest request, String userId, Part avatarPart,
            Map<String, String> fieldErrors) {

        String extension = getFileExtension(avatarPart.getSubmittedFileName());
        String fileName = userId + "_" + System.currentTimeMillis() + "." + extension;
        String uploadRealPath = request.getServletContext().getRealPath(AVATAR_UPLOAD_PATH);

        if (uploadRealPath == null) {
            fieldErrors.put("avatarFile", "Không thể xác định thư mục lưu ảnh.");
            return null;
        }

        try {
            Path uploadPath = Paths.get(uploadRealPath);
            Files.createDirectories(uploadPath);
            Files.copy(avatarPart.getInputStream(), uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING);

            return "uploads/avatars/" + fileName;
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

    private LocalDate parseDateOrNull(String value) {

        if (normalize(value) == null) {
            return null;
        }

        return parseDateOfBirth(value);
    }

    private LocalDate parseDateOfBirth(String value) {

        return LocalDate.parse(value, DATE_OF_BIRTH_FORMATTER);
    }

    private Float parseFloatOrNull(String value) {

        if (normalize(value) == null) {
            return null;
        }

        return Float.valueOf(value);
    }

    private String formatYearsOfExperience(Float yearsOfExperience) {

        if (yearsOfExperience == null) {
            return "";
        }

        if (yearsOfExperience <= 0f) {
            return "0";
        }

        if (yearsOfExperience < 1f) {
            return "0.5";
        }

        if (yearsOfExperience >= 6f) {
            return "6";
        }

        if (yearsOfExperience >= 5f) {
            return "5";
        }

        if (yearsOfExperience >= 4f) {
            return "4";
        }

        if (yearsOfExperience >= 3f) {
            return "3";
        }

        if (yearsOfExperience >= 2f) {
            return "2";
        }

        return "1";
    }

    private void addJobTitleFormValues(Map<String, String> formValues, String storedJobTitle) {

        String normalizedJobTitle = normalize(storedJobTitle);

        if (normalizedJobTitle == null) {
            formValues.put("jobTitle", "");
            formValues.put("customJobTitle", "");
            return;
        }

        if (PRESET_JOB_TITLES.contains(normalizedJobTitle)) {
            formValues.put("jobTitle", normalizedJobTitle);
            formValues.put("customJobTitle", "");
            return;
        }

        formValues.put("jobTitle", JOB_TITLE_OTHER);
        formValues.put("customJobTitle", normalizedJobTitle);
    }

    private String resolveJobTitleForSave(Map<String, String> formValues) {

        String selectedJobTitle = normalize(formValues.get("jobTitle"));

        if (selectedJobTitle == null) {
            return null;
        }

        if (JOB_TITLE_OTHER.equals(selectedJobTitle)) {
            return normalize(formValues.get("customJobTitle"));
        }

        return selectedJobTitle;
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
            User profileUser, Candidate candidate, Map<String, String> formValues,
            Map<String, String> fieldErrors, String errorMessage)
            throws ServletException, IOException {

        request.setAttribute("profileUser", profileUser);
        request.setAttribute("candidate", candidate);
        request.setAttribute("formValues", formValues);
        request.setAttribute("fieldErrors", fieldErrors);

        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
        }

        request.getRequestDispatcher(UPDATE_PROFILE_URL).forward(request, response);
    }
}
