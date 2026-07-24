package controllers.company;

import dal.company.CompanyDAO;
import enums.CompanyStatus;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import model.Company;
import model.User;
import utils.ValidationUtils;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 20 * 1024 * 1024,
        maxRequestSize = 42 * 1024 * 1024
)
@WebServlet(name = "RecruiterUpdateCompanyServlet", urlPatterns = {"/recruiter/update-company"})
public class RecruiterUpdateCompanyServlet extends HttpServlet {

    private static final String LOGIN_URL = "/view/authentication/login.jsp";
    private static final String HOME_URL = "/view/homepage/home-page.jsp";
    private static final String DETAIL_COMPANY_URL = "/recruiter/detail-companies";
    private static final String UPDATE_COMPANY_URL = "/view/company/updateRecruiterCompany.jsp";
    private static final String LOGO_UPLOAD_PATH = "/uploads/company-logos";
    private static final String CERTIFICATE_UPLOAD_PATH = "/uploads/certificates";
    private static final long MAX_IMAGE_SIZE = 10L * 1024L * 1024L;
    private static final long MAX_CERTIFICATE_SIZE = 10L * 1024L * 1024L;
    private static final String COMPANY_NAME_REGEX = "^[\\p{L}\\p{N} ]+$";
    private static final String POSITIVE_INTEGER_REGEX = "^[1-9]\\d*$";
    private static final String TAX_CODE_MESSAGE
            = "Mã số thuế phải gồm 10 chữ số hoặc 10 chữ số - 3 chữ số.";
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = new HashSet<>(
            Set.of("jpg", "jpeg", "png", "webp")
    );
    private static final Set<String> ALLOWED_CERTIFICATE_EXTENSIONS = new HashSet<>(
            Set.of("jpg", "jpeg", "png", "webp", "pdf")
    );
    private static final Set<String> ALLOWED_CERTIFICATE_CONTENT_TYPES = new HashSet<>(
            Set.of("image/jpeg", "image/png", "image/webp", "application/pdf")
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User sessionUser = getRecruiterFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        CompanyDAO companyDAO = new CompanyDAO();
        Company company = companyDAO.getCompanyByUserCreated(sessionUser.getUserId());
        if (company != null
                && company.getStatus() == CompanyStatus.LOCKED) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/recruiter/detail-companies");

            return;
        }
        if (company == null) {
            company = new Company();
            company.setUserCreated(sessionUser.getUserId());
        }

        forwardToForm(request, response, company, buildFormValues(company), new LinkedHashMap<>(), null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        User sessionUser = getRecruiterFromSession(request, response);
        if (sessionUser == null) {
            return;
        }

        CompanyDAO companyDAO = new CompanyDAO();
        Company persistedCompany = companyDAO.getCompanyByUserCreated(sessionUser.getUserId());

        if (persistedCompany == null) {
            Company emptyCompany = new Company();
            emptyCompany.setUserCreated(sessionUser.getUserId());
            forwardToForm(request, response, emptyCompany, buildFormValues(emptyCompany),
                    new LinkedHashMap<>(), "Chưa có hồ sơ công ty để cập nhật.");
            return;
        }

        Map<String, String> formValues;
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        Part logoPart = null;
        Part registrationCertificatePart = null;

        try {
            formValues = readFormValues(request);
            logoPart = request.getPart("logoFile");
            registrationCertificatePart = request.getPart("registrationCertificate");
        } catch (IllegalStateException e) {
            formValues = buildFormValues(persistedCompany);
            fieldErrors.put("logoFile", "Logo công ty tối đa 10MB.");
            fieldErrors.put("registrationCertificate", "Mỗi file upload tối đa 10MB.");
            forwardToForm(request, response, persistedCompany, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        validateFormValues(formValues, logoPart, registrationCertificatePart, fieldErrors);

        if (!fieldErrors.isEmpty()) {
            forwardToForm(request, response, persistedCompany, formValues, fieldErrors,
                    "Vui lòng kiểm tra lại thông tin.");
            return;
        }

        String logoUrl = persistedCompany.getLogoUrl();
        if (logoPart != null && logoPart.getSize() > 0) {
            logoUrl = saveImage(request, sessionUser.getUserId(), logoPart, LOGO_UPLOAD_PATH,
                    "company_logo", "logoFile", "Không thể lưu logo công ty.", fieldErrors);

            if (!fieldErrors.isEmpty()) {
                forwardToForm(request, response, persistedCompany, formValues, fieldErrors,
                        "Không thể tải logo công ty.");
                return;
            }
        }

        String registrationCertificateUrl = persistedCompany.getRegistrationCertificate();
        if (registrationCertificatePart != null && registrationCertificatePart.getSize() > 0) {
            registrationCertificateUrl = saveUploadedFile(request, sessionUser.getUserId(),
                    registrationCertificatePart, CERTIFICATE_UPLOAD_PATH, "company_certificate",
                    "registrationCertificate", "Không thể lưu giấy chứng nhận công ty.", fieldErrors);

            if (!fieldErrors.isEmpty()) {
                forwardToForm(request, response, persistedCompany, formValues, fieldErrors,
                        "Không thể tải giấy chứng nhận công ty.");
                return;
            }
        }

        boolean companyChanged = isCompanyProfileChanged(persistedCompany, logoUrl,
                registrationCertificateUrl, formValues);

        if (companyChanged) {
            boolean companyUpdated = companyDAO.updateRecruiterCompanyProfile(
                    persistedCompany.getCompanyId(),
                    normalize(formValues.get("companyName")),
                    formatTaxCodeForStorage(formValues.get("taxCode")),
                    normalize(formValues.get("companySize")),
                    normalize(formValues.get("address")),
                    normalize(formValues.get("companyEmail")),
                    normalize(formValues.get("companyPhoneNumber")),
                    normalize(formValues.get("description")),
                    logoUrl,
                    normalize(formValues.get("websiteUrl")),
                    registrationCertificateUrl
            );

            if (!companyUpdated) {
                forwardToForm(request, response, persistedCompany, formValues, fieldErrors,
                        "Không thể cập nhật thông tin công ty. Vui lòng thử lại.");
                return;
            }
        }

        response.sendRedirect(request.getContextPath() + DETAIL_COMPANY_URL);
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

    private Map<String, String> buildFormValues(Company company) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("companyName", valueOrEmpty(company.getCompanyName()));
        formValues.put("taxCode", formatTaxCodeForForm(company.getTaxCode()));
        formValues.put("companySize", valueOrEmpty(company.getCompanySize()));
        formValues.put("companyEmail", valueOrEmpty(company.getEmail()));
        formValues.put("companyPhoneNumber", valueOrEmpty(company.getPhoneNumber()));
        formValues.put("websiteUrl", valueOrEmpty(company.getWebsiteUrl()));
        formValues.put("address", valueOrEmpty(company.getAddress()));
        formValues.put("description", valueOrEmpty(company.getDescription()));

        return formValues;
    }

    private Map<String, String> readFormValues(HttpServletRequest request) {

        Map<String, String> formValues = new HashMap<>();

        formValues.put("companyName", valueOrEmpty(request.getParameter("companyName")).trim());
        formValues.put("taxCode", valueOrEmpty(request.getParameter("taxCode")).trim());
        formValues.put("companySize", valueOrEmpty(request.getParameter("companySize")).trim());
        formValues.put("companyEmail", valueOrEmpty(request.getParameter("companyEmail")).trim());
        formValues.put("companyPhoneNumber", valueOrEmpty(request.getParameter("companyPhoneNumber")).trim());
        formValues.put("websiteUrl", valueOrEmpty(request.getParameter("websiteUrl")).trim());
        formValues.put("address", valueOrEmpty(request.getParameter("address")).trim());
        formValues.put("description", valueOrEmpty(request.getParameter("description")).trim());

        return formValues;
    }

    private void validateFormValues(Map<String, String> formValues, Part logoPart,
            Part registrationCertificatePart,
            Map<String, String> fieldErrors) {

        validateCompanyName(formValues.get("companyName"), fieldErrors);
        validateTaxCode(formValues.get("taxCode"), fieldErrors);
        validateCompanyEmail(formValues.get("companyEmail"), fieldErrors);
        validateCompanySize(formValues.get("companySize"), fieldErrors);
        validatePhone("companyPhoneNumber", formValues.get("companyPhoneNumber"),
                "^(?:0\\d{9}|\\+84\\d{9})$",
                "Số điện thoại công ty phải có định dạng 0xxxxxxxxx hoặc +84xxxxxxxxx.", fieldErrors);
        validateUrl("websiteUrl", formValues.get("websiteUrl"), "Website công ty không hợp lệ.", fieldErrors);
        validateImage("logoFile", logoPart, "Logo công ty chỉ hỗ trợ JPG, JPEG, PNG hoặc WEBP.",
                "Logo công ty tối đa 10MB.", fieldErrors);
        validateCertificate(registrationCertificatePart, fieldErrors);
    }

    private void validateCompanyEmail(String companyEmail, Map<String, String> fieldErrors) {

        String normalizedEmail = normalize(companyEmail);

        if (normalizedEmail == null) {
            fieldErrors.put("companyEmail", "Email công ty không được để trống.");
            return;
        }

        if (!ValidationUtils.isValidEmail(normalizedEmail)) {
            fieldErrors.put("companyEmail", "Email công ty không hợp lệ.");
        }
    }

    private void validatePhone(String fieldName, String phoneNumber, String regex, String message,
            Map<String, String> fieldErrors) {

        String normalizedPhoneNumber = normalize(phoneNumber);

        if (normalizedPhoneNumber == null) {
            fieldErrors.put(fieldName, "Số điện thoại công ty không được để trống.");
            return;
        }

        if (!normalizedPhoneNumber.matches(regex)) {
            fieldErrors.put(fieldName, message);
        }
    }

    private void validateCompanyName(String companyName, Map<String, String> fieldErrors) {

        if (ValidationUtils.isNullOrEmpty(companyName)) {
            fieldErrors.put("companyName", "Tên công ty không được để trống.");
            return;
        }

        if (!companyName.trim().matches(COMPANY_NAME_REGEX)) {
            fieldErrors.put("companyName", "Tên công ty không được chứa ký tự đặc biệt.");
        }
    }

    private void validateCompanySize(String companySize, Map<String, String> fieldErrors) {

        String normalizedCompanySize = normalize(companySize);

        if (normalizedCompanySize == null) {
            return;
        }

        if (!normalizedCompanySize.matches(POSITIVE_INTEGER_REGEX)) {
            fieldErrors.put("companySize", "Quy mô công ty phải là số nguyên dương lớn hơn 0.");
            return;
        }

        try {
            Integer.parseInt(normalizedCompanySize);
        } catch (NumberFormatException e) {
            fieldErrors.put("companySize", "Quy mô công ty phải là số nguyên dương lớn hơn 0.");
        }
    }

    private void validateTaxCode(String taxCode, Map<String, String> fieldErrors) {

        String normalizedTaxCode = normalize(taxCode);

        if (normalizedTaxCode == null) {
            fieldErrors.put("taxCode", "Mã số thuế không được để trống.");
            return;
        }

        String digitsOnly = normalizedTaxCode.replace("-", "");
        boolean validDigits = digitsOnly.matches("\\d{10}") || digitsOnly.matches("\\d{13}");
        boolean validHyphen = !normalizedTaxCode.contains("-") || normalizedTaxCode.matches("\\d{10}-\\d{3}");

        if (!validDigits || !validHyphen) {
            fieldErrors.put("taxCode", TAX_CODE_MESSAGE);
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

    private void validateCertificate(Part certificatePart, Map<String, String> fieldErrors) {

        if (certificatePart == null || certificatePart.getSize() == 0) {
            return;
        }

        if (certificatePart.getSize() > MAX_CERTIFICATE_SIZE) {
            fieldErrors.put("registrationCertificate", "Giấy chứng nhận công ty tối đa 10MB.");
            return;
        }

        String extension = getFileExtension(certificatePart.getSubmittedFileName());
        String contentType = valueOrEmpty(certificatePart.getContentType()).toLowerCase();

        if (!ALLOWED_CERTIFICATE_EXTENSIONS.contains(extension)
                || !ALLOWED_CERTIFICATE_CONTENT_TYPES.contains(contentType)) {
            fieldErrors.put("registrationCertificate",
                    "Giấy chứng nhận công ty chỉ hỗ trợ JPG, JPEG, PNG, WEBP hoặc PDF.");
        }
    }

    private boolean isCompanyProfileChanged(Company company, String logoUrl,
            String registrationCertificateUrl,
            Map<String, String> formValues) {

        return !isSameText(company.getCompanyName(), normalize(formValues.get("companyName")))
                || !isSameText(formatTaxCodeForStorage(company.getTaxCode()),
                        formatTaxCodeForStorage(formValues.get("taxCode")))
                || !isSameText(company.getCompanySize(), normalize(formValues.get("companySize")))
                || !isSameText(company.getEmail(), normalize(formValues.get("companyEmail")))
                || !isSameText(company.getPhoneNumber(), normalize(formValues.get("companyPhoneNumber")))
                || !isSameText(company.getWebsiteUrl(), normalize(formValues.get("websiteUrl")))
                || !isSameText(company.getAddress(), normalize(formValues.get("address")))
                || !isSameText(company.getDescription(), normalize(formValues.get("description")))
                || !isSameText(company.getLogoUrl(), logoUrl)
                || !isSameText(company.getRegistrationCertificate(), registrationCertificateUrl);
    }

    private boolean isSameText(String currentValue, String submittedValue) {

        return Objects.equals(normalize(currentValue), normalize(submittedValue));
    }

    private String formatTaxCodeForStorage(String taxCode) {

        String normalizedTaxCode = normalize(taxCode);

        if (normalizedTaxCode == null) {
            return null;
        }

        String digitsOnly = normalizedTaxCode.replace("-", "");

        if (digitsOnly.matches("\\d{13}")) {
            return digitsOnly.substring(0, 10) + "-" + digitsOnly.substring(10);
        }

        return normalizedTaxCode;
    }

    private String formatTaxCodeForForm(String taxCode) {

        String normalizedTaxCode = normalize(taxCode);

        if (normalizedTaxCode == null) {
            return "";
        }

        String digitsOnly = normalizedTaxCode.replace("-", "");

        if (digitsOnly.matches("\\d{13}")) {
            return digitsOnly.substring(0, 10) + "-" + digitsOnly.substring(10);
        }

        return normalizedTaxCode;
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

    private String saveUploadedFile(HttpServletRequest request, String userId, Part filePart, String uploadPath,
            String filePrefix, String fieldName, String errorMessage, Map<String, String> fieldErrors) {

        String extension = getFileExtension(filePart.getSubmittedFileName());
        String fileName = userId + "_" + filePrefix + "_" + System.currentTimeMillis() + "." + extension;
        String uploadRealPath = request.getServletContext().getRealPath(uploadPath);

        if (uploadRealPath == null) {
            fieldErrors.put(fieldName, "Không thể xác định thư mục lưu giấy chứng nhận.");
            return null;
        }

        try {
            Path targetDirectory = Paths.get(uploadRealPath);
            Files.createDirectories(targetDirectory);
            Files.copy(filePart.getInputStream(), targetDirectory.resolve(fileName),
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
            Company company, Map<String, String> formValues,
            Map<String, String> fieldErrors, String errorMessage)
            throws ServletException, IOException {

        request.setAttribute("company", company);
        request.setAttribute("formValues", formValues);
        request.setAttribute("fieldErrors", fieldErrors);
        request.setAttribute("registrationCertificateName",
                getDisplayFileName(company == null ? null : company.getRegistrationCertificate()));
        request.setAttribute("registrationCertificateIsImage",
                isRegistrationCertificateImage(company == null ? null : company.getRegistrationCertificate()));
        request.setAttribute("registrationCertificateIsPdf",
                isRegistrationCertificatePdf(company == null ? null : company.getRegistrationCertificate()));

        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
        }

        request.getRequestDispatcher(UPDATE_COMPANY_URL).forward(request, response);
    }

    private String getDisplayFileName(String fileUrl) {

        String normalizedUrl = normalize(fileUrl);

        if (normalizedUrl == null) {
            return "";
        }

        int queryIndex = normalizedUrl.indexOf('?');
        if (queryIndex >= 0) {
            normalizedUrl = normalizedUrl.substring(0, queryIndex);
        }

        int hashIndex = normalizedUrl.indexOf('#');
        if (hashIndex >= 0) {
            normalizedUrl = normalizedUrl.substring(0, hashIndex);
        }

        normalizedUrl = normalizedUrl.replace("\\", "/");
        int slashIndex = normalizedUrl.lastIndexOf('/');

        if (slashIndex >= 0 && slashIndex < normalizedUrl.length() - 1) {
            return normalizedUrl.substring(slashIndex + 1);
        }

        return normalizedUrl;
    }

    private boolean isRegistrationCertificateImage(String fileUrl) {

        String extension = getFileExtension(getDisplayFileName(fileUrl));
        return Set.of("jpg", "jpeg", "png", "webp").contains(extension);
    }

    private boolean isRegistrationCertificatePdf(String fileUrl) {

        return "pdf".equals(getFileExtension(getDisplayFileName(fileUrl)));
    }
}
