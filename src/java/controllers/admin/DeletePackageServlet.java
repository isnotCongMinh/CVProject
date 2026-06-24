package controllers.admin;

import dal.PackageDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(name = "DeletePackageServlet", urlPatterns = {"/admin/package/delete"})
public class DeletePackageServlet extends HttpServlet {

    private final PackageDAO packageDAO
            = new PackageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String packageId = request.getParameter("packageId");
        String feature = request.getParameter("feature");

        if (packageId != null && !packageId.trim().isEmpty()) {

            if (packageDAO.isPackageBeingUsed(packageId)) {

                request.setAttribute("type", "error");
                request.setAttribute("mess", "Không thể vô hiệu hóa gói này vì đang có người dùng sử dụng!");
                request.setAttribute("href",
                        request.getContextPath() + "/admin/package-levels?feature=" + feature);

                request.getRequestDispatcher("/view/admin/package-result.jsp")
                        .forward(request, response);
                return;
            }

            packageDAO.deletePackage(packageId);

            request.setAttribute("type", "success");
            request.setAttribute("mess", "Vô hiệu hóa gói thành công!");
            request.setAttribute("href",
                    request.getContextPath() + "/admin/package-levels?feature=" + feature);

            request.getRequestDispatcher("/view/admin/package-result.jsp")
                    .forward(request, response);
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
