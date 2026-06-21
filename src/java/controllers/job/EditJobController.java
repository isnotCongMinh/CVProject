/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.job;

import dal.JobSkillDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import enums.CompanyStatus;
import enums.JobExperience;
import enums.JobLevel;
import enums.JobSalary;
import enums.JobStatus;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import model.Company;
import model.Job;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "EditJobController", urlPatterns = {"/edit-job"})
public class EditJobController extends HttpServlet {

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
            out.println("<title>Servlet EditJobController</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet EditJobController at " + request.getContextPath() + "</h1>");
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
        //processRequest(request, response);
        String jobId
                = request.getParameter("id");

        JobDAO dao
                = new JobDAO();

        Job job
                = dao.getJobById(jobId);

Company company =
        (Company) request.getSession()
                .getAttribute("company");

if(company.getStatus() == CompanyStatus.LOCKED){

    request.setAttribute(
            "type",
            "error");

    request.setAttribute(
            "mess",
            "Công ty của bạn đang bị khóa. Bạn không thể chỉnh sửa tuyển dụng.");

    request.getRequestDispatcher(
            "/view/public/notify.jsp")
            .forward(request,response);

    return;
}





        request.setAttribute(
                "job",
                job
        );
loadFormData(request, jobId);
        request.getRequestDispatcher(
                "/view/recruiter/edit-job.jsp"
        ).forward(
                request,
                response
        );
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
        //processRequest(request, response);
        try {

            JobDAO dao
                    = new JobDAO();

            String jobId
                    = request.getParameter("jobId");

            Job oldJob
                    = dao.getJobById(jobId);

            if (oldJob == null) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/recruiter/job-list"
                );

                return;
            }

            Job job = new Job();

            job.setJobId(jobId);

            job.setTitle(
                    request.getParameter("job_title")
            );

            job.setSalary(
                    JobSalary.valueOf(
                            request.getParameter("salary")
                    )
            );

            job.setLocation(
                    request.getParameter("location")
            );

            job.setExperience(
                    JobExperience.valueOf(
                            request.getParameter("experience")
                    )
            );

            job.setLevel(
                    JobLevel.valueOf(
                            request.getParameter("level")
                    )
            );

            String quantityStr
                    = request.getParameter("quantity");
String[] skillIds =
        request.getParameterValues("skills");
            int quantity;

            try {

                quantity
                        = Integer.parseInt(quantityStr);

                if (quantity <= 0) {
loadFormData(request, jobId);
                    request.setAttribute(
                            "error",
                            "Số lượng tuyển phải lớn hơn 0"
                    );

                    request.setAttribute(
                            "job",
                            oldJob
                    );

                    request.getRequestDispatcher(
                            "/view/recruiter/edit-job.jsp"
                    ).forward(
                            request,
                            response
                    );

                    return;
                }

                job.setQuantity(quantity);

            } catch (NumberFormatException e) {
loadFormData(request, jobId);
                request.setAttribute(
                        "error",
                        "Số lượng tuyển không hợp lệ"
                );

                request.setAttribute(
                        "job",
                        oldJob
                );

                request.getRequestDispatcher(
                        "/view/recruiter/edit-job.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }
job.setDescription(
                    request.getParameter("description")
            );

            job.setRequirements(
                    request.getParameter("requirements")
            );

            job.setBenefits(
                    request.getParameter("benefits")
            );

            String expiredDateStr
                    = request.getParameter("expired_at");

            LocalDate expiredDate
                    = LocalDate.parse(expiredDateStr);

            job.setExpiredAt(
                    expiredDate.atStartOfDay()
            );
            if (expiredDate.getYear() > 2030) {
loadFormData(request, jobId);
    request.setAttribute(
            "error",
            "Hạn nộp hồ sơ không hợp lệ"
    );

    request.setAttribute(
            "job",
            job
    );

    request.getRequestDispatcher(
            "/view/recruiter/edit-job.jsp"
    ).forward(request, response);

    return;
}
            if (expiredDate.isBefore(LocalDate.now())) {
                loadFormData(request, jobId);
                request.setAttribute(
                        "job",
                        job
                );

                request.setAttribute(
                        "error",
                        "Hạn nộp hồ sơ phải lớn hơn hoặc bằng ngày hiện tại"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/edit-job.jsp"
                ).forward(request, response);

                return;
            }

            
            // =========================
            // STATUS BUSINESS LOGIC
            // =========================
            switch (oldJob.getStatus()) {

                case PENDING:

                    job.setStatus(
                            JobStatus.PENDING
                    );

                    break;

                case APPROVE:
                case REJECT:

                    job.setStatus(
                            JobStatus.PENDING
                    );

                    break;

                case EXPIRED:

                    job.setStatus(
                            JobStatus.EXPIRED
                    );

                    break;

                case DELETED:

                    job.setStatus(
                            JobStatus.DELETED
                    );

                    break;

                default:

                    job.setStatus(
                            oldJob.getStatus()
                    );
            }
            JobSkillDAO jobSkillDAO = new JobSkillDAO();

List<String> oldSkills =
        jobSkillDAO.getSkillIdsByJobId(jobId);

List<String> newSkills =
        skillIds == null
        ? new ArrayList<>()
        : new ArrayList<>(Arrays.asList(skillIds));

Collections.sort(oldSkills);
Collections.sort(newSkills);
            boolean noChange
                    = oldJob.getTitle().equals(job.getTitle())
                    && oldJob.getSalary() == job.getSalary()
                    && oldJob.getLocation().equals(job.getLocation())
                    && oldJob.getExperience() == job.getExperience()
                    && oldJob.getLevel() == job.getLevel()
                    && oldJob.getQuantity() == job.getQuantity()
                    && oldJob.getExpiredAt().equals(job.getExpiredAt())
                    && oldJob.getDescription().equals(job.getDescription())
                    && oldJob.getRequirements().equals(job.getRequirements())
                    && oldJob.getBenefits().equals(job.getBenefits())
                    && oldSkills.equals(newSkills);
            if (noChange) {
loadFormData(request, jobId);
                request.setAttribute(
                        "error",
                        "Bạn chưa thay đổi thông tin nào"
                );

                request.setAttribute(
                        "job",
                        oldJob
                );

                request.getRequestDispatcher(
                        "/view/recruiter/edit-job.jsp"
                ).forward(
                        request,
                        response
                );

                return;
            }
            boolean success
                    = dao.updateJob(job);

            if (success) {
                

    jobSkillDAO.deleteData(jobId);

    if (skillIds != null) {

        for (String skillId : skillIds) {

            jobSkillDAO.insertJobSkill(
                    UUID.randomUUID().toString(),
                    skillId,
                    jobId
            );
        }
    }
                response.sendRedirect(
                        request.getContextPath()
                        + "/recruiter/job-list"
                );

            } else {

                request.setAttribute(
                        "error",
                        "Update Job Failed"
                );
loadFormData(request, jobId);
                request.setAttribute(
                        "job",
                        oldJob
                );

                request.getRequestDispatcher(
                        "/view/recruiter/edit-job.jsp"
                ).forward(
                        request,
                        response
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute(
                    "error",
                    e.getMessage()
            );

            request.getRequestDispatcher(
                    "/view/recruiter/edit-job.jsp"
            ).forward(
                    request,
                    response
            );
        }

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
    private void loadFormData(HttpServletRequest request, String jobId) {

    SkillDAO skillDAO = new SkillDAO();
    JobSkillDAO jobSkillDAO = new JobSkillDAO();

    request.setAttribute(
            "skills",
            skillDAO.getSkillsForJobEdit(jobId)
    );

    request.setAttribute(
            "selectedSkills",
            jobSkillDAO.getSkillIdsByJobId(jobId)
    );
}
}
