/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controllers.job;

import dal.job.JobDAO;
import enums.JobStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import model.Job;
import model.User;

/**
 *
 * @author THIS PC
 */
@WebServlet(name="CreateJobController", urlPatterns={"/createjob"})
public class CreateJobController extends HttpServlet {
   
    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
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
            out.println("<title>Servlet CreateJobController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet CreateJobController at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    } 

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** 
     * Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        //processRequest(request, response);
          request.getRequestDispatcher(
                "view/recruiter/createjob.jsp"
        ).forward(request, response);

    } 

    /** 
     * Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        //processRequest(request, response);
       
try {

    request.setCharacterEncoding("UTF-8");

    // check login
    User user = (User) request.getSession()
            .getAttribute("account");

    if (user == null) {

        response.sendRedirect(
                request.getContextPath() + "/login"
        );
        return;
    }

    String title = request.getParameter("job_title");
    String salary = request.getParameter("salary");

    // LOCATION FROM API SELECT
    String city = request.getParameter("city");
String district = request.getParameter("district");
String ward = request.getParameter("ward");

String addressDetail = request.getParameter("address_detail");

// validate

if(city == null || city.isBlank()
        || district == null || district.isBlank()
        || ward == null || ward.isBlank()
        || addressDetail == null || addressDetail.isBlank()) {

    request.setAttribute(
            "error",
            "Please select full address"
    );

    request.getRequestDispatcher(
            "view/recruiter/createjob.jsp"
    ).forward(request, response);

    return;
}

String location =
        addressDetail + ", "
        + ward + ", "
        + district + ", "
        + city;

    String experience =
            request.getParameter("experience");

    String level =
            request.getParameter("level");

    int quantity =
            Integer.parseInt(
                    request.getParameter("quantity")
            );

    LocalDateTime expiredAt =
            LocalDate
                    .parse(
                            request.getParameter(
                                    "expired_at"
                            )
                    )
                    .atStartOfDay();

    String description =
            request.getParameter("description");

    String requirements =
            request.getParameter("requirements");

    String benefits =
            request.getParameter("benefits");

    Job job = new Job();

    job.setJobId(
            "JOB-"
            + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
    );

    job.setCompanyId(
            user.getCompanyId()
    );

    job.setUserCreated(
            user.getUserId()
    );

    job.setTitle(title);
    job.setSalary(salary);

    // NEW LOCATION
    job.setLocation(location);

    job.setExperience(experience);
    job.setLevel(level);
    job.setQuantity(quantity);

    job.setExpiredAt(expiredAt);

    job.setDescription(description);
    job.setRequirements(requirements);
    job.setBenefits(benefits);

    // recruiter create => pending
    job.setStatus(JobStatus.PENDING);

    JobDAO dao = new JobDAO();

    dao.createJob(job);

    request.setAttribute(
            "message",
            "Create Job Successfully!"
    );

} catch (Exception e) {

    e.printStackTrace();

    request.setAttribute(
            "error",
            e.getMessage()
    );
}

request.getRequestDispatcher(
        "view/recruiter/createjob.jsp"
).forward(request, response);


}

    
    

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
