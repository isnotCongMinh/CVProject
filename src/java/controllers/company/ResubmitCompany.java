package controllers.company;

import dal.NotificationDAO;
import dal.company.CompanyDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.nio.file.Path;
import java.util.UUID;
import enums.NotificationType;
import model.Company;
import model.User;
import service.NotificationService;
import utils.NotificationRoutes;
import utils.ValidationUtils;

@WebServlet(name = "ResubmitCompany", urlPatterns = {"/resubmit-company"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
public class ResubmitCompany extends HttpServlet {
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("user") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

            return;
        }

        User user = (User) session.getAttribute("user");

        CompanyDAO companyDAO = new CompanyDAO();

        Company company
                = companyDAO.getCompanyByUserID(user.getUserId());

        request.setAttribute(
                "company",
                company
        );

        request.getRequestDispatcher(
                "/view/info/resubmit-company-info.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String companyId
                = request.getParameter("companyId");

        String companyName
                = request.getParameter("companyName");

        String taxCode
                = request.getParameter("taxCode");

        String companyEmail
                = request.getParameter("companyEmail");

        String phoneNumber
                = request.getParameter("phoneNumber");

        String companySize
                = request.getParameter("companySize");

        String websiteUrl
                = request.getParameter("websiteUrl");

        String address
                = request.getParameter("address");

        String description
                = request.getParameter("description");

        CompanyDAO companyDAO = new CompanyDAO();

        Company oldCompany = companyDAO.getCompanyById(companyId);

        if (oldCompany == null) {
            request.setAttribute(
                    "error",
                    "Không tìm thấy thông tin công ty!"
            );

            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);

            return;
        }

        Company submittedCompany = new Company();

        submittedCompany.setCompanyId(companyId);
        submittedCompany.setCompanyName(companyName);
        submittedCompany.setTaxCode(taxCode);
        submittedCompany.setEmail(companyEmail);
        submittedCompany.setPhoneNumber(phoneNumber);
        submittedCompany.setCompanySize(companySize);
        submittedCompany.setWebsiteUrl(websiteUrl);
        submittedCompany.setAddress(address);
        submittedCompany.setDescription(description);
        submittedCompany.setRegistrationCertificate(
                oldCompany.getRegistrationCertificate()
        );
        submittedCompany.setRejectReason(oldCompany.getRejectReason());

        String validationError
                = ValidationUtils.getCompanyNameError(companyName);

        if (validationError != null) {
            request.setAttribute("companyNameError", validationError);
            request.setAttribute("company", submittedCompany);
            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);
            return;
        }

        validationError = ValidationUtils.getTaxCodeError(taxCode);

        if (validationError != null) {
            request.setAttribute("taxCodeError", validationError);
            request.setAttribute("company", submittedCompany);
            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);
            return;
        }

        validationError = ValidationUtils.getEmailError(
                companyEmail,
                "Email công ty"
        );

        if (validationError != null) {
            request.setAttribute("companyEmailError", validationError);
            request.setAttribute("company", submittedCompany);
            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);
            return;
        }

        validationError = ValidationUtils.getPhoneNumberError(
                phoneNumber,
                "Số điện thoại công ty"
        );

        if (validationError != null) {
            request.setAttribute("phoneNumberError", validationError);
            request.setAttribute("company", submittedCompany);
            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);
            return;
        }

        validationError = ValidationUtils.getAddressError(
                address,
                "Địa chỉ công ty"
        );

        if (validationError != null) {
            request.setAttribute("addressError", validationError);
            request.setAttribute("company", submittedCompany);
            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);
            return;
        }

        String registrationCertificatePath
                = oldCompany.getRegistrationCertificate();

        Part certificatePart
                = request.getPart("registrationCertificate");

        if (certificatePart != null
                && certificatePart.getSize() > 0) {

            String originalFileName = Path.of(
                    certificatePart.getSubmittedFileName()
            ).getFileName().toString();

            String extension = "";

            int dotIndex = originalFileName.lastIndexOf(".");

            if (dotIndex > 0) {
                extension = originalFileName.substring(dotIndex).toLowerCase();
            }

            if (!extension.equals(".jpg")
                    && !extension.equals(".jpeg")
                    && !extension.equals(".png")
                    && !extension.equals(".pdf")) {

                Company company = new Company();

                company.setCompanyId(companyId);
                company.setCompanyName(companyName);
                company.setTaxCode(taxCode);
                company.setEmail(companyEmail);
                company.setPhoneNumber(phoneNumber);
                company.setCompanySize(companySize);
                company.setWebsiteUrl(websiteUrl);
                company.setAddress(address);
                company.setDescription(description);
                company.setRegistrationCertificate(registrationCertificatePath);

                request.setAttribute(
                        "error",
                        "Chỉ được upload file JPG, PNG hoặc PDF."
                );

                request.setAttribute(
                        "company",
                        company
                );

                request.getRequestDispatcher(
                        "/view/info/resubmit-company-info.jsp"
                ).forward(request, response);

                return;
            }

            String newFileName
                    = UUID.randomUUID().toString() + extension;

            String uploadFolder
                    = getServletContext().getRealPath("/uploads/certificates");

            File folder = new File(uploadFolder);

            if (!folder.exists()) {
                folder.mkdirs();
            }

            File savedFile = new File(folder, newFileName);

            certificatePart.write(savedFile.getAbsolutePath());

            registrationCertificatePath
                    = "/uploads/certificates/" + newFileName;
        }

        Company company = new Company();

        company.setCompanyId(companyId);
        company.setCompanyName(companyName);
        company.setTaxCode(taxCode);
        company.setEmail(companyEmail);
        company.setPhoneNumber(phoneNumber);
        company.setCompanySize(companySize);
        company.setWebsiteUrl(websiteUrl);
        company.setAddress(address);
        company.setDescription(description);

        company.setRegistrationCertificate(registrationCertificatePath);

        boolean success
                = companyDAO.resubmitCompany(company);

        if (success) {

            HttpSession session = request.getSession(false);
            User user = session == null ? null : (User) session.getAttribute("user");
            notifyAdminsCompanySubmitted(user, company.getCompanyName());

            if (session != null) {
                session.invalidate();
            }

            request.setAttribute("type", "success");

            request.setAttribute(
                    "mess",
                    "Thông tin công ty đã được gửi lại thành công và đang chờ xét duyệt."
            );

            request.setAttribute(
                    "href",
                    request.getContextPath() + "/login"
            );

            request.getRequestDispatcher(
                    "/view/public/notify.jsp"
            ).forward(request, response);

            return;

        } else {

            request.setAttribute(
                    "error",
                    "Gửi lại thông tin thất bại!"
            );

            request.setAttribute(
                    "company",
                    company
            );

            request.getRequestDispatcher(
                    "/view/info/resubmit-company-info.jsp"
            ).forward(request, response);

        }
    }

    private void notifyAdminsCompanySubmitted(User user, String companyName) {
        if (user == null) {
            return;
        }
        for (String adminId : notificationDAO.getSystemAdminUserIds()) {
            notificationService.send(
                    adminId,
                    user.getUserId(),
                    NotificationType.COMPANY_SUBMITTED,
                    "Công ty chờ duyệt",
                    user.getFullName() + " đã gửi lại thông tin công ty: " + companyName,
                    NotificationRoutes.adminPendingCompanies()
            );
        }
    }
}
