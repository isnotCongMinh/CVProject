package controllers.admin;

import dal.CompanyDAO;
import dal.UserDAO;
import enums.CompanyStatus;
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
import dal.TokenDAO;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@WebServlet(name = "CompanyManagementServlet", urlPatterns = {"/admin/company-management"})
public class CompanyManagementServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        CompanyDAO companyDAO = new CompanyDAO();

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

        if (statusParam != null
                && !statusParam.isBlank()) {

            status
                    = CompanyStatus.valueOf(statusParam);
        }

        if (keyword == null) {
            keyword = "";
        }

        request.setAttribute(
                "companies",
                companyDAO.searchCompanies(
                        keyword,
                        status,
                        sort
                )
        );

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
                        "Cannot create resubmit token"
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
