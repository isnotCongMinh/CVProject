package controllers.admin;

import dal.company.CompanyDAO;
import dal.UserDAO;
import enums.CompanyStatus;
import enums.NotificationType;
import enums.UserStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Company;
import model.User;
import utils.EmailTemplateUtil;
import utils.MailUtil;
import service.NotificationService;
import utils.NotificationRoutes;
import dal.token.TokenDAO;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@WebServlet(name = "CompanyManagementServlet", urlPatterns = {"/admin/company-management"})
public class CompanyManagementServlet extends HttpServlet {
    private final NotificationService notificationService = new NotificationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CompanyDAO companyDAO = new CompanyDAO();
        String statusFilter = request.getParameter("statusFilter");
        String action
                = request.getParameter("action");

        if ("detail".equals(action)) {

            String companyId
                    = request.getParameter("companyId");

            Company company
                    = companyDAO.getCompanyById(companyId);

            request.setAttribute(
                    "company",
                    company
            );

            request.getRequestDispatcher(
                    "/view/admin/company-detail.jsp"
            ).forward(request, response);

            return;
        }
        String keyword
                = request.getParameter("keyword");
        String sort
                = request.getParameter("sort");
        if (sort == null || sort.isBlank()) {
            sort = "newest";
        }
        String statusParam
                = request.getParameter("status");

        CompanyStatus status = null;
        try {
            if (statusFilter != null && !statusFilter.trim().isEmpty()) {
                status = CompanyStatus.valueOf(statusFilter.trim().toUpperCase());
            }
        } catch (IllegalArgumentException e) {
            status = null;
        }
        if ((statusFilter == null || statusFilter.isBlank())
                && statusParam != null
                && !statusParam.isBlank()) {

            try {
                status = CompanyStatus.valueOf(statusParam.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                status = null;
            }
        }

        if (keyword == null) {
            keyword = "";
        }

        int page = 1;
        int pageSize = 5;

        try {
            String pageParam = request.getParameter("page");
            if (pageParam != null && !pageParam.isBlank()) {
                page = Integer.parseInt(pageParam);
            }
        } catch (Exception e) {
            page = 1;
        }

        int totalItems = companyDAO.countCompanies(keyword, status);
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        if (page < 1) {
            page = 1;
        }

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        request.setAttribute(
                "companies",
                companyDAO.searchCompanies(
                        keyword,
                        status,
                        sort,
                        page,
                        pageSize
                )
        );

        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("statusFilter", status == null ? "" : status.name());
        request.getRequestDispatcher(
                "/view/admin/company-management.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action
                = request.getParameter("action");

        String companyId
                = request.getParameter("companyId");

        CompanyDAO companyDAO
                = new CompanyDAO();

        if ("approve".equals(action)) {

            companyDAO.updateCompanyStatus(
                    companyId,
                    CompanyStatus.APPROVED
            );

            Company company
                    = companyDAO.getCompanyById(companyId);

            UserDAO userDAO
                    = new UserDAO();

            userDAO.updateUserStatus(
                    company.getUserCreated(),
                    UserStatus.ACTIVE
            );

            User user = userDAO.getUserById(
                    company.getUserCreated()
            );
            MailUtil.sendEmail(
                    user.getEmail(),
                    "Đăng kí công ty thành công!",
                    EmailTemplateUtil.companyApproved()
            );
            User admin = (User) request.getSession().getAttribute("user");
            notificationService.send(
                    user.getUserId(),
                    admin == null ? null : admin.getUserId(),
                    NotificationType.COMPANY_APPROVED,
                    "Cong ty da duoc duyet",
                    "Cong ty \"" + company.getCompanyName() + "\" da duoc admin phe duyet.",
                    NotificationRoutes.recruiterCompanyDetail()
            );
        }
        if ("reject".equals(action)) {

            String reason = request.getParameter("reason");

            companyDAO.updateCompanyStatus(
                    companyId,
                    CompanyStatus.REJECTED
            );

            companyDAO.rejectCompany(
                    companyId,
                    reason
            );

            Company company
                    = companyDAO.getCompanyById(companyId);

            UserDAO userDAO
                    = new UserDAO();

            userDAO.updateUserStatus(
                    company.getUserCreated(),
                    UserStatus.INACTIVE
            );

            User user = userDAO.getUserById(
                    company.getUserCreated()
            );

            String token = UUID.randomUUID().toString();
            TokenDAO tokenDAO
                    = new TokenDAO();
            boolean success
                    = tokenDAO.insertToken(
                            token,
                            company.getCompanyId(),
                            company.getUserCreated(),
                            Timestamp.valueOf(
                                    LocalDateTime.now().plusDays(7)
                            )
                    );

            if (!success) {
                throw new RuntimeException(
                        "Không thể tạo token"
                );
            }
            String link
                    = request.getScheme()
                    + "://"
                    + request.getServerName()
                    + ":"
                    + request.getServerPort()
                    + request.getContextPath()
                    + "/company-resubmit-access?token="
                    + token;

            MailUtil.sendEmail(
                    user.getEmail(),
                    "Đăng kí công ty bị từ chối!",
                    EmailTemplateUtil.companyRejected(reason, link)
            );
            User admin = (User) request.getSession().getAttribute("user");
            notificationService.send(
                    user.getUserId(),
                    admin == null ? null : admin.getUserId(),
                    NotificationType.COMPANY_REJECTED,
                    "Cong ty bi tu choi",
                    "Cong ty \"" + company.getCompanyName() + "\" bi tu choi. Ly do: " + reason,
                    NotificationRoutes.resubmitCompany()
            );
        }

        response.sendRedirect(
                request.getContextPath()
                + "/admin/company-management"
        );
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }

}
