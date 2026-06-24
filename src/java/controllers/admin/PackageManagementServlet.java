package controllers.admin;

import dal.PackageDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.AiPackage;

@WebServlet(name = "PackageManagementServlet", urlPatterns = {"/admin/packages"})
public class PackageManagementServlet extends HttpServlet {

    private static final String ACTIVE_MENU = "packages";
    private final PackageDAO packageDAO = new PackageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeMenu", ACTIVE_MENU);
        String keyword = request.getParameter("keyword");
        String feature = request.getParameter("feature");
        String status = request.getParameter("status");
        String sort = request.getParameter("sort");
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

        int totalItems = packageDAO.countPackages(keyword, feature, status);
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        if (page < 1) {
            page = 1;
        }

        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        List<AiPackage> packages = packageDAO.searchPackages(
                keyword,
                feature,
                status,
                sort,
                page,
                pageSize
        );

        request.setAttribute("packages", packages);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);

        request.getRequestDispatcher(
                "/view/admin/package-management.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
