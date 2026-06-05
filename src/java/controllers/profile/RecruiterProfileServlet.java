package controllers.profile;

import dal.CompanyDAO;
import dal.UserDAO;
import enums.CompanyStatus;
import enums.Role;
import enums.UserStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import model.Company;
import model.User;
import utils.TimeAgoUtil;

@WebServlet(name = "RecruiterProfileServlet", urlPatterns = {"/recruiter/profile"})
public class RecruiterProfileServlet extends HttpServlet {

    private static final String LOGIN_URL = "/view/authentication/login.jsp";
    private static final String HOME_URL = "/view/homepage/home-page.jsp";
    private static final String PROFILE_URL = "/view/recruiter/recruiterProfile.jsp";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        Object sessionUserObject = session.getAttribute("user");

        if (!(sessionUserObject instanceof User)) {
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        User sessionUser = (User) sessionUserObject;

        if (sessionUser.getRole() != Role.RECRUITER) {
            response.sendRedirect(request.getContextPath() + HOME_URL);
            return;
        }

        String userId = sessionUser.getUserId();

        if (userId == null || userId.trim().isEmpty()) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        UserDAO userDAO = new UserDAO();
        CompanyDAO companyDAO = new CompanyDAO();

        User profileUser = userDAO.getUserById(userId);

        if (profileUser == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + LOGIN_URL);
            return;
        }

        Company company = companyDAO.getCompanyByUserCreated(userId);

        request.setAttribute("profileUser", profileUser);
        request.setAttribute("currentUser", profileUser);
        request.setAttribute("company", company);
        request.setAttribute("isOwnProfile", true);
        request.setAttribute("lastActiveText", TimeAgoUtil.formatLastActive(profileUser.getLastLoginAt(), true));
        request.setAttribute("accountStatusText", formatUserStatus(profileUser.getStatus()));
        request.setAttribute("accountCreatedText", formatDate(profileUser.getCreatedAt()));
        request.setAttribute("accountUpdatedText", formatDate(profileUser.getUpdatedAt()));
        request.setAttribute("companyStatusText", company == null ? "--" : formatCompanyStatus(company.getStatus()));
        String formattedCompanySize = company == null ? "Chưa cập nhật" : formatCompanySize(company.getCompanySize());
        request.setAttribute("formattedCompanySize", formattedCompanySize);
        request.setAttribute("companySizeText", formattedCompanySize);
        request.setAttribute("companyTaxCodeText", company == null ? "--" : formatTaxCodeForDisplay(company.getTaxCode()));
        request.setAttribute("companyApproveText", company == null ? "--" : formatDate(company.getApproveAt()));
        request.setAttribute("companyCreatedText", company == null ? "--" : formatDate(company.getCreatedAt()));
        request.setAttribute("companyUpdatedText", company == null ? "--" : formatDate(company.getUpdatedAt()));

        request.getRequestDispatcher(PROFILE_URL).forward(request, response);
    }

    private String formatDate(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "--";
        }

        return dateTime.format(DATE_FORMATTER);
    }

    private String formatUserStatus(UserStatus status) {

        if (status == null) {
            return "--";
        }

        switch (status) {
            case ACTIVE:
                return "Hoạt động";
            case INACTIVE:
                return "Không hoạt động";
            case PENDING:
                return "Chờ kích hoạt";
            default:
                return status.name();
        }
    }

    private String formatCompanyStatus(CompanyStatus status) {

        if (status == null) {
            return "--";
        }

        switch (status) {
            case APPROVED:
                return "Đã duyệt";
            case PENDING:
                return "Chờ duyệt";
            case REJECTED:
                return "Từ chối";
            case LOCKED:
                return "Bị khóa";
            default:
                return status.name();
        }
    }

    private String formatCompanySize(String companySize) {

        if (companySize == null || companySize.trim().isEmpty()) {
            return "Chưa cập nhật";
        }

        String normalizedCompanySize = companySize.trim();

        if (!normalizedCompanySize.matches("\\d+")) {
            return "Chưa cập nhật";
        }

        try {
            long parsedCompanySize = Long.parseLong(normalizedCompanySize);

            if (parsedCompanySize <= 0) {
                return "Chưa cập nhật";
            }

            DecimalFormat formatter = new DecimalFormat("#,###");
            return formatter.format(parsedCompanySize).replace(",", ".");
        } catch (NumberFormatException e) {
            return "Chưa cập nhật";
        }
    }

    private String formatTaxCodeForDisplay(String taxCode) {

        if (taxCode == null || taxCode.trim().isEmpty()) {
            return "--";
        }

        String normalizedTaxCode = taxCode.trim();

        if (normalizedTaxCode.matches("\\d{10}-\\d{3}")) {
            return normalizedTaxCode;
        }

        String digitsOnly = normalizedTaxCode.replace("-", "");

        if (digitsOnly.matches("\\d{13}")) {
            return digitsOnly.substring(0, 10) + "-" + digitsOnly.substring(10);
        }

        return "--";
    }
}
