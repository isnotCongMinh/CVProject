/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.user;

import dal.user.UserDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.User;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "AccountListController", urlPatterns = {"/admin/account"})
public class AccountListController extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet AccountListController</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet AccountListController at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showAccountList(request, response);

    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showAccountList(request, response);
    }

    private void showAccountList(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {
          UserDAO dao = new UserDAO();

        String search = request.getParameter("search");
        String role = request.getParameter("role");
        String sort = request.getParameter("sort");
        int page = 1;

        try {

            page = Integer.parseInt(
                    request.getParameter("page"));

        } catch (Exception e) {

        }
        if (page < 1) {
            page = 1;
        }
        System.out.println("Current page = " + page);
        int pageSize = 5;  
        List<User> list =
        dao.searchUsers(
                search,
                role,
                sort,
                page,
                pageSize);
 int totalUsers =
        dao.countUsers(
                search,
                role);
 int totalPages =
        (int) Math.ceil(
                (double) totalUsers
                / pageSize);
        request.setAttribute("listUser", list);
 request.setAttribute(
        "currentPage",
        page);

request.setAttribute(
        "totalPages",
        totalPages);

request.setAttribute(
        "totalUsers",
        totalUsers);
        request.getRequestDispatcher(
                "/view/admin/view-list-account.jsp")
                .forward(request, response);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
