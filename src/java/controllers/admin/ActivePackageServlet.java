/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.admin;

import dal.PackageDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 *
 * @author ADMIN
 */
@WebServlet(name = "ActivePackageServlet", urlPatterns = {"/admin/package/activate"})
public class ActivePackageServlet extends HttpServlet {
    private final PackageDAO dao = new PackageDAO();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String packageId
                = request.getParameter("packageId");
        String feature = request.getParameter("feature");

        dao.activatePackage(packageId);
        

        response.sendRedirect(
        request.getContextPath() + "/admin/package-levels?feature=" + feature
);
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
