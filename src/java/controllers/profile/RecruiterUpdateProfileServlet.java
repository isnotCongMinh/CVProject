package controllers.profile;

import dal.CompanyDAO;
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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Company;
import model.User;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 24 * 1024 * 1024
)
@WebServlet(name = "RecruiterUpdateProfileServlet", urlPatterns = {"/recruiter/update-profile"})
public class RecruiterUpdateProfileServlet extends HttpServlet {

    private static final String LOGIN_URL = "/view/authentication/login.jsp";
    private static final String HOME_URL = "/view/homepage/home-page.jsp";
    private static final String PROFILE_URL = "/recruiter/profile";
    private static final String UPDATE_PROFILE_URL = "/view/recruiter/updateRecruiterProfile.jsp";
    private static final String AVATAR_UPLOAD_PATH = "/uploads/avatars";
    private static final String LOGO_UPLOAD_PATH = "/uploads/company-logos";
    private static final long MAX_IMAGE_SIZE = 10L * 1024L * 1024L;
    private static final String TAX_CODE_DIGITS_REGEX = "^\\d{13}$";
    private static final String TAX_CODE_FORMAT_MESSAGE =
            "Mã số thuế phải gồm 13 chữ số. Ví dụ: 0100111111230.";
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
        CompanyDAO companyDAO = new CompanyDAO();

        User profileUser = userDAO.getUserById(sessionUser.getUserId());
        Company company = getCompanyOrEmpty(companyDAO, sessionUser.getUserId());

        if (profileUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        forwardToForm(request, response, profileUser, company,
                buildFormValues(profileUser, company), new LinkedHashMap<>(), null);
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
        CompanyDAO companyDAO = new CompanyDAO();

        User profileUser = userDAO.getUserById(sessionUser.getUserId());
        Company persistedCompany = companyDAO.getCompanyByUserCreated(sessionUser.getUserId());
        Company companyForForm = persistedCompany == null ? new Company() : persistedCompany;

        if (profileUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        Map<String, String> formValues;
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        Part avatarPart = null;
        Part logoPart = null;

        try {
            formValues = readFormValues(request);
            avatarPart = request.getPart("avatarFile");
            logoPart = request.getPart("logoFile");
        } catch (IllegalStateException e) {
            formValues = buildFormValues(profileUser, companyForForm);
            fieldErrors.put("avatarFile", "Ảnh tải lên tối đa 10MB mỗi file.");
            forwardToForm(request, response, profileUser, companyForForm, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        validateFormValues(formValues, avatarPart, logoPart, persistedCompany, fieldErrors);

        if (!fieldErrors.isEmpty()) {
            forwardToForm(request, response, profileUser, companyForForm, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        String avatarUrl = profileUser.getAvatarUrl();
        if (avatarPart != null && avatarPart.getSize() > 0) {
            avatarUrl = saveImage(request, sessionUser.getUserId(), avatarPart, AVATAR_UPLOAD_PATH,
                    "avatar", "avatarFile", "Không thể lưu ảnh đại diện.", fieldErrors);

            if (!fieldErrors.isEmpty()) {
                forwardToForm(request, response, profileUser, companyForForm, formValues, fieldErrors,
                        "Không thể tải ảnh đại diện.");
                return;
            }
        }

        String logoUrl = persistedCompany == null ? null : persistedCompany.getLogoUrl();
        if (logoPart != null && logoPart.getSize() > 0) {
            logoUrl = saveImage(request, sessionUser.getUserId(), logoPart, LOGO_UPLOAD_PATH,
                    "company_logo", "logoFile", "Không thể lưu logo công ty.", fieldErrors);

            if (!fieldErrors.isEmpty()) {
                forwardToForm(request, response, profileUser, companyForForm, formValues, fieldErrors,
                        "Không thể tải logo công ty.");
                return;
            }
        }

        LocalDate dateOfBirth = parseDateOrNull(formValues.get("dateOfBirth"));
        boolean userChanged = isUserProfileChanged(profileUser, avatarUrl, formValues, dateOfBirth);
        boolean companyChanged = persistedCompany != null
                && isCompanyProfileChanged(persistedCompany, logoUrl, formValues);

        boolean userUpdated = true;
        if (userChanged) {
            userUpdated = userDAO.updateRecruiterUserProfile(
                    sessionUser.getUserId(),
                    avatarUrl,
                    normalize(formValues.get("fullName")),
                    normalize(formValues.get("phoneNumber")),
                    dateOfBirth,
                    normalize(formValues.get("gender"))
            );
        }

        boolean companyUpdated = true;
        if (companyChanged) {
            companyUpdated = companyDAO.updateRecruiterCompanyProfile(
                    persistedCompany.getCompanyId(),
                    normalize(formValues.get("companyName")),
                    formatTaxCodeForStorage(formValues.get("taxCode")),
                    normalize(formValues.get("companySize")),
                    normalize(formValues.get("address")),
                    normalize(formValues.get("companyPhoneNumber")),
                    normalize(formValues.get("description")),
                    logoUrl,
                    normalize(formValues.get("websiteUrl")),
                    normalize(formValues.get("registrationCertificateUrl"))
            );
        }

        if (!userUpdated || !companyUpdated) {
            forwardToForm(request, response, profileUser, companyForForm, formValues, fieldErrors,
                    "Không thể cập nhật hồ sơ. Vui lòng thử lại.");
            return;
        }

        if (userChanged) {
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

    private Company getCompanyOrEmpty(CompanyDAO companyDAO, String userId) {

        Company company = companyDAO.getCompanyByUserCreated(userId);

        if (company == null) {
            company = new Company();
            company.setUserCreated(userId);
        }

        return company;
    }

    private boolean isUserProfileChanged(User profileUser, String avatarUrl,
            Map<String, String> formValues, LocalDate dateOfBirth) {

        return !isSameText(profileUser.getAvatarUrl(), avatarUrl)
                || !isSameText(profileUser.getFullName(), normalize(formValues.get("fullName")))
                || !isSameText(profileUser.getPhoneNumber(), normalize(formValues.get("phoneNumber")))
                || !Objects.equals(profileUser.getDateOfBirth(), dateOfBirth)
                || !isSameText(profileUser.getGender(), normalize(formValues.get("gender")));
    }

    private boolean isCompanyProfileChanged(Company company, String logoUrl,
            Map<String, String> formValues) {

        return !isSameText(company.getCompanyName(), normalize(formValues.get("companyName")))
                || !isSameText(formatTaxCodeForStorage(company.getTaxCode()),
                        formatTaxCodeForStorage(formValues.get("taxCode")))
                || !isSameText(normalizeCompanySizeForForm(company.getCompanySize()),
                        normalizeCompanySizeForForm(formValues.get("companySize")))
                || !isSameText(company.getAddress(), normalize(formValues.get("address")))
                || !isSameText(company.getPhoneNumber(), normalize(formValues.get("companyPhoneNumber")))
                || !isSameText(company.getDescription(), normalize(formValues.get("description")))
                || !isSameText(company.getLogoUrl(), logoUrl)
                || !isSameText(company.getWebsiteUrl(), normalize(formValues.get("websiteUrl")))
                || !isSameText(company.getRegistrationCertificateUrl(),
                        normalize(formValues.get("registrationCertificateUrl")));
    }

    private boolean isSameText(String currentValue, String submittedValue) {

        return Objects.equals(normalize(currentValue), normalize(submittedValue));
    }

    private Map<String, String> buildFormValues(User profileUser, Company company) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(profileUser.getFullName()));
        formValues.put("phoneNumber", valueOrEmpty(profileUser.getPhoneNumber()));
        formValues.put("dateOfBirth", profileUser.getDateOfBirth() == null
                ? "" : profileUser.getDateOfBirth().format(DATE_OF_BIRTH_FORMATTER));
        formValues.put("gender", valueOrEmpty(profileUser.getGender()));
        formValues.put("companyName", valueOrEmpty(company.getCompanyName()));
        formValues.put("taxCode", formatTaxCodeForForm(company.getTaxCode()));
        formValues.put("companySize", normalizeCompanySizeForForm(company.getCompanySize()));
        formValues.put("address", valueOrEmpty(company.getAddress()));
        formValues.put("companyPhoneNumber", valueOrEmpty(company.getPhoneNumber()));
        formValues.put("description", valueOrEmpty(company.getDescription()));
        formValues.put("websiteUrl", valueOrEmpty(company.getWebsiteUrl()));
        formValues.put("registrationCertificateUrl", valueOrEmpty(company.getRegistrationCertificateUrl()));

        return formValues;
    }

    private Map<String, String> readFormValues(HttpServletRequest request) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("fullName", valueOrEmpty(request.getParameter("fullName")).trim());
        formValues.put("phoneNumber", valueOrEmpty(request.getParameter("phoneNumber")).trim());
        formValues.put("dateOfBirth", valueOrEmpty(request.getParameter("dateOfBirth")).trim());
        formValues.put("gender", valueOrEmpty(request.getParameter("gender")).trim());
        formValues.put("companyName", valueOrEmpty(request.getParameter("companyName")).trim());
        formValues.put("taxCode", valueOrEmpty(request.getParameter("taxCode")).trim());
        formValues.put("companySize", valueOrEmpty(request.getParameter("companySize")).trim());
        formValues.put("address", valueOrEmpty(request.getParameter("address")).trim());
        formValues.put("companyPhoneNumber", valueOrEmpty(request.getParameter("companyPhoneNumber")).trim());
        formValues.put("description", valueOrEmpty(request.getParameter("description")).trim());
        formValues.put("websiteUrl", valueOrEmpty(request.getParameter("websiteUrl")).trim());
        formValues.put("registrationCertificateUrl",
                valueOrEmpty(request.getParameter("registrationCertificateUrl")).trim());

        return formValues;
    }

    private void validateFormValues(Map<String, String> formValues, Part avatarPart, Part logoPart,
            Company persistedCompany, Map<String, String> fieldErrors) {

        validatePhone("phoneNumber", formValues.get("phoneNumber"),
                "^0\\d{9}$", "Số điện thoại cá nhân phải gồm 10 chữ số và bắt đầu bằng 0.", fieldErrors);
        validatePhone("companyPhoneNumber", formValues.get("companyPhoneNumber"),
                "^\\+84\\d{9}$", "Số điện thoại công ty phải có định dạng +84xxxxxxxxx.", fieldErrors);
        validateDateOfBirth(formValues.get("dateOfBirth"), fieldErrors);
        validateGender(formValues.get("gender"), fieldErrors);
        validateTaxCode(formValues.get("taxCode"), persistedCompany, fieldErrors);
        validateCompanySize(formValues.get("companySize"), fieldErrors);
        validateUrl("websiteUrl", formValues.get("websiteUrl"), "Website công ty không hợp lệ.", fieldErrors);
        validateUrl("registrationCertificateUrl", formValues.get("registrationCertificateUrl"),
                "URL giấy phép đăng ký không hợp lệ.", fieldErrors);
        validateImage("avatarFile", avatarPart, "Ảnh đại diện chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.",
                "Ảnh đại diện tối đa 10MB.", fieldErrors);
        validateImage("logoFile", logoPart, "Logo công ty chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.",
                "Logo công ty tối đa 10MB.", fieldErrors);

        if (persistedCompany == null && hasCompanyInput(formValues, logoPart)) {
            fieldErrors.put("companyName", "Chưa có hồ sơ công ty để cập nhật.");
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

    private void validateCompanySize(String companySize, Map<String, String> fieldErrors) {

        String normalizedCompanySize = normalize(companySize);

        if (normalizedCompanySize == null) {
            return;
        }

        if (normalizedCompanySize.length() > 100) {
            fieldErrors.put("companySize", "Quy mô công ty tối đa 100 ký tự.");
            return;
        }

        if (!normalizedCompanySize.matches("^[1-9]\\d*$")) {
            fieldErrors.put("companySize", "Quy mô công ty phải là số nguyên dương.");
        }
    }

    private void validateTaxCode(String taxCode, Company persistedCompany, Map<String, String> fieldErrors) {

        String normalizedTaxCode = normalize(taxCode);
        boolean required = persistedCompany != null && normalize(persistedCompany.getTaxCode()) != null;

        if (normalizedTaxCode == null) {
            if (required) {
                fieldErrors.put("taxCode", "Mã số thuế không được để trống.");
            }
            return;
        }

        String digitsOnly = normalizedTaxCode.replace("-", "");

        if (!digitsOnly.matches(TAX_CODE_DIGITS_REGEX)) {
            fieldErrors.put("taxCode", TAX_CODE_FORMAT_MESSAGE);
        }
    }

    private String formatTaxCodeForStorage(String taxCode) {

        String normalizedTaxCode = normalize(taxCode);

        if (normalizedTaxCode == null) {
            return null;
        }

        String digitsOnly = normalizedTaxCode.replace("-", "");

        if (!digitsOnly.matches(TAX_CODE_DIGITS_REGEX)) {
            return normalizedTaxCode;
        }

        return digitsOnly.substring(0, 10) + "-" + digitsOnly.substring(10);
    }

    private String formatTaxCodeForForm(String taxCode) {

        String normalizedTaxCode = normalize(taxCode);

        if (normalizedTaxCode == null) {
            return "";
        }

        String digitsOnly = normalizedTaxCode.replace("-", "");

        if (digitsOnly.matches(TAX_CODE_DIGITS_REGEX)) {
            return digitsOnly;
        }

        return normalizedTaxCode;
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

    private boolean hasCompanyInput(Map<String, String> formValues, Part logoPart) {

        return normalize(formValues.get("companyName")) != null
                || normalize(formValues.get("taxCode")) != null
                || normalize(formValues.get("companySize")) != null
                || normalize(formValues.get("address")) != null
                || normalize(formValues.get("companyPhoneNumber")) != null
                || normalize(formValues.get("description")) != null
                || normalize(formValues.get("websiteUrl")) != null
                || normalize(formValues.get("registrationCertificateUrl")) != null
                || (logoPart != null && logoPart.getSize() > 0);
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

    private String normalizeCompanySizeForForm(String companySize) {

        String normalizedCompanySize = valueOrEmpty(companySize).trim();

        if (normalizedCompanySize.isEmpty()) {
            return "";
        }

        String lowerCompanySize = normalizedCompanySize.toLowerCase(Locale.ROOT);

        if (lowerCompanySize.endsWith("người")) {
            String numericPart = normalizedCompanySize.substring(0, lowerCompanySize.lastIndexOf("người")).trim();

            if (numericPart.matches("\\d+")) {
                return numericPart;
            }
        }

        return normalizedCompanySize;
    }

    private void forwardToForm(HttpServletRequest request, HttpServletResponse response,
            User profileUser, Company company, Map<String, String> formValues,
            Map<String, String> fieldErrors, String errorMessage)
            throws ServletException, IOException {

        request.setAttribute("profileUser", profileUser);
        request.setAttribute("company", company);
        request.setAttribute("formValues", formValues);
        request.setAttribute("fieldErrors", fieldErrors);

        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
        }

        request.getRequestDispatcher(UPDATE_PROFILE_URL).forward(request, response);
    }
}
