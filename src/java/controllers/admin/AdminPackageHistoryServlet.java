/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.admin;

import dal.PaymentDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Payment;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "AdminPackageHistoryServlet", urlPatterns = {"/admin/package-history"})
public class AdminPackageHistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String role = request.getParameter("role");
        String status = request.getParameter("status");
        String sort = request.getParameter("sort");

        if (sort == null || sort.isBlank()) {
            sort = "newest";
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

        PaymentDAO dao = new PaymentDAO();

        int totalItems = dao.countPackageHistory(keyword, role, status);
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        if (page < 1) {
            page = 1;
        }
        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }

        List<Payment> histories = dao.searchPackageHistory(
                keyword,
                role,
                status,
                sort,
                page,
                pageSize
        );

        request.setAttribute("histories", histories);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);

        request.getRequestDispatcher("/view/admin/package-history.jsp")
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
