/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controllers.job;

import dal.JobSkillDAO;
import dal.NotificationDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import enums.CompanyStatus;
import enums.JobExperience;
import enums.JobLevel;
import enums.JobSalary;
import enums.JobStatus;
import enums.NotificationType;
import filters.AccessDeniedUtils;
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
import model.Skill;
import model.User;

import service.NotificationService;
import utils.NotificationRoutes;
import service.matching.JobMatchingCriteria;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "EditJobController", urlPatterns = {"/recruiter/edit-job"})
public class EditJobController extends HttpServlet {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationService notificationService = new NotificationService();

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

        String jobId = request.getParameter("id");

        JobDAO dao = new JobDAO();

        Job job = dao.getJobById(jobId);
        User recruiter
                = (User) request.getSession().getAttribute("user");

        if (job == null) {

            AccessDeniedUtils.accessDenied(
                    request,
                    response);

            return;
        }

        if (!job.getUserCreated()
                .equals(recruiter.getUserId())) {

            AccessDeniedUtils.accessDenied(
                    request,
                    response);

            return;
        }
        // Job đã được admin duyệt thì recruiter không được chỉnh sửa
        if (job.getStatus() == JobStatus.APPROVE) {

            request.setAttribute("type", "error");
            request.setAttribute(
                    "mess",
                    "Tin tuyển dụng đã được duyệt. Bạn không thể chỉnh sửa tin này."
            );
            request.setAttribute("backToPrevious", true);
            request.getRequestDispatcher("/view/public/notify.jsp")
                    .forward(request, response);

            return;
        }
        if (job != null) {
            JobMatchingCriteria.normalizeImportance(job,
                    new SkillDAO().getJobSkills(jobId));
        }

        Company company = (Company) request.getSession().getAttribute("company");

        if (company.getStatus() == CompanyStatus.LOCKED) {

            request.setAttribute("type", "error");

            request.setAttribute("mess", "Công ty của bạn đang bị khóa. Bạn không thể chỉnh sửa tuyển dụng.");

            request.getRequestDispatcher("/view/public/notify.jsp").forward(request, response);

            return;
        }

        request.setAttribute("job", job);
        loadFormData(request, jobId);
        request.getRequestDispatcher("/view/recruiter/edit-job.jsp").forward(request, response);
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
            JobDAO dao = new JobDAO();
            String jobId = request.getParameter("jobId");
            Job oldJob = dao.getJobById(jobId);
            User recruiter = (User) request.getSession().getAttribute("user");

            if (oldJob == null) {
                AccessDeniedUtils.accessDenied(request, response);
                return;
            }

            if (!oldJob.getUserCreated().equals(recruiter.getUserId())) {
                AccessDeniedUtils.accessDenied(request, response);
                return;
            }
            // Chặn gửi POST để sửa job đã được duyệt
            if (oldJob.getStatus() == JobStatus.APPROVE) {

                request.setAttribute("type", "error");
                request.setAttribute(
                        "mess",
                        "Tin tuyển dụng đã được duyệt. Bạn không thể chỉnh sửa tin này."
                ); 
                request.setAttribute("backToPrevious", true);
                request.getRequestDispatcher("/view/public/notify.jsp")
                        .forward(request, response);

                return;
            }
            Job job = new Job();

            job.setJobId(jobId);

            String title = request.getParameter("job_title")
                    .trim()
                    .replaceAll("\\s+", " ");

            job.setTitle(title);

            job.setSalary(JobSalary.valueOf(request.getParameter("salary")));

            job.setLocation(request.getParameter("location"));

            job.setExperience(JobExperience.valueOf(request.getParameter("experience")));

            job.setEducation(JobMatchingCriteria.parseEducationRequirement(
                    request.getParameter("education")));

            job.setLevel(JobLevel.valueOf(request.getParameter("level")));

            String quantityStr = request.getParameter("quantity");
            String[] skillIds = request.getParameterValues("skills");

            int quantity;
            try {
                quantity = Integer.parseInt(quantityStr);

                if (quantity <= 0) {
                    loadFormData(request, jobId);
                    request.setAttribute("error", "Số lượng tuyển phải lớn hơn 0");
                    request.setAttribute("job", oldJob);
                    request.getRequestDispatcher("/view/recruiter/edit-job.jsp").forward(request, response);
                    return;
                }
                job.setQuantity(quantity);
            } catch (NumberFormatException e) {
                loadFormData(request, jobId);
                request.setAttribute("error", "Số lượng tuyển không hợp lệ");

                request.setAttribute("job", oldJob);

                request.getRequestDispatcher("/view/recruiter/edit-job.jsp").forward(request, response);
                return;
            }
            job.setDescription(request.getParameter("description"));

            job.setRequirements(request.getParameter("requirements"));

            job.setBenefits(request.getParameter("benefits"));
            applyRequestedImportance(request, job);
            String expiredDateStr = request.getParameter("expired_at");
            LocalDate expiredDate;
            try {
                expiredDate = LocalDate.parse(expiredDateStr);
            } catch (Exception e) {

                loadFormData(request, jobId);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute("error", "Năm không hợp lệ");
                request.getRequestDispatcher("/view/recruiter/edit-job.jsp").forward(request, response);
                return;
            }

            job.setExpiredAt(expiredDate.atStartOfDay());

            if (expiredDate.getYear() > 2040) {
                loadFormData(request, jobId);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute("error", "Năm không được vượt quá 2040");
                request.getRequestDispatcher("/view/recruiter/edit-job.jsp").forward(request, response);
                return;
            }

            if (expiredDate.isBefore(LocalDate.now())) {
                loadFormData(request, jobId);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute("error", "Hạn nộp hồ sơ phải lớn hơn hoặc bằng ngày hiện tại");
                request.getRequestDispatcher("/view/recruiter/edit-job.jsp").forward(request, response);
                return;
            }
            Company company = (Company) request.getSession().getAttribute("company");

            if (dao.isDuplicateJobTitleExceptCurrent(
                    company.getCompanyId(),
                    job.getTitle(),
                    jobId)) {

                loadFormData(request, jobId);

                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute("error",
                        "Bạn đã có một tin tuyển dụng với tiêu đề này.");

                request.getRequestDispatcher("/view/recruiter/edit-job.jsp")
                        .forward(request, response);
                return;
            }
            // =========================
            // STATUS BUSINESS LOGIC
            // =========================
            switch (oldJob.getStatus()) {
                case PENDING:
                    job.setStatus(JobStatus.PENDING);
                    break;

                case REJECT:
                case EXPIRED:
                    job.setStatus(JobStatus.PENDING);
                    break;

                case DELETED:
                    job.setStatus(JobStatus.DELETED);
                    break;

                default:
                    job.setStatus(oldJob.getStatus());
            }
            JobSkillDAO jobSkillDAO = new JobSkillDAO();

            List<String> oldSkills
                    = jobSkillDAO.getSkillIdsByJobId(jobId);

            if (skillIds == null || skillIds.length == 0) {
                request.setAttribute(
                        "selectedSkills",
                        new String[0]
                );

                loadFormData(request, jobId);

                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute("error", "Bạn chưa chọn skill");

                request.getRequestDispatcher(
                        "/view/recruiter/edit-job.jsp"
                ).forward(request, response);

                return;
            }

            List<String> newSkills
                    = new ArrayList<>(Arrays.asList(skillIds));

            SkillDAO skillDAO = new SkillDAO();

            List<Skill> selectedSkillModels
                    = skillDAO.getSkillsByIds(skillIds);
            JobMatchingCriteria.normalizeImportance(job,
                    selectedSkillModels);
            try {
                JobMatchingCriteria.requireAnyActive(job,
                        selectedSkillModels);
            } catch (IllegalArgumentException e) {
                loadFormData(request, jobId);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("error", e.getMessage());
                request.getRequestDispatcher(
                        "/view/recruiter/edit-job.jsp")
                        .forward(request, response);
                return;
            }
            Collections.sort(oldSkills);
            Collections.sort(newSkills);
            boolean noChange = oldJob.getTitle().equals(job.getTitle())
                    && oldJob.getSalary() == job.getSalary()
                    && oldJob.getLocation().equals(job.getLocation())
                    && oldJob.getExperience() == job.getExperience()
                    && oldJob.getEducation() == job.getEducation()
                    && oldJob.getLevel() == job.getLevel()
                    && oldJob.getQuantity() == job.getQuantity()
                    && oldJob.getExpiredAt().equals(job.getExpiredAt())
                    && oldJob.getDescription().equals(job.getDescription())
                    && oldJob.getRequirements().equals(job.getRequirements())
                    && oldJob.getBenefits().equals(job.getBenefits())
                    && oldJob.isTechnicalImportant()
                    == job.isTechnicalImportant()
                    && oldJob.isExperienceImportant()
                    == job.isExperienceImportant()
                    && oldJob.isProjectImportant()
                    == job.isProjectImportant()
                    && oldJob.isEducationImportant()
                    == job.isEducationImportant()
                    && oldJob.isLanguageImportant()
                    == job.isLanguageImportant()
                    && oldSkills.equals(newSkills);
            if (noChange) {
                loadFormData(request, jobId);
                request.setAttribute("error", "Bạn chưa thay đổi thông tin nào");
                request.setAttribute("job", oldJob);
                request.getRequestDispatcher("/view/recruiter/edit-job.jsp").forward(request, response);
                return;
            }
            
            boolean success = dao.updateJob(job);
            if (success) {
                jobSkillDAO.deleteData(jobId);
                if (skillIds != null) {
                    for (String skillId : skillIds) {
                        jobSkillDAO.insertJobSkill(UUID.randomUUID().toString(), skillId, jobId);
                    }
                }
                if (job.getStatus() == JobStatus.PENDING
                        && oldJob.getStatus() != JobStatus.PENDING) {
                    User user = (User) request.getSession().getAttribute("user");
                    notifyAdminsNewJobPending(user, job);
                }
                response.sendRedirect(request.getContextPath() + "/recruiter/job-list");
            } else {
                request.setAttribute("error", "Update Job Failed");
                loadFormData(request, jobId);
                request.setAttribute("job", oldJob);
                request.getRequestDispatcher("/view/recruiter/edit-job.jsp"
                ).forward(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            String jobId = request.getParameter("jobId");
            loadFormData(request, jobId);
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/view/recruiter/edit-job.jsp"
            ).forward(request, response);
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

    private void loadFormData(
            HttpServletRequest request,
            String jobId) {

        SkillDAO skillDAO = new SkillDAO();
        JobSkillDAO jobSkillDAO = new JobSkillDAO();

        request.setAttribute(
                "skills",
                skillDAO.getSkillsForJobEdit(jobId)
        );

        if (request.getAttribute("selectedSkills") == null) {
            request.setAttribute(
                    "selectedSkills",
                    jobSkillDAO.getSkillIdsByJobId(jobId)
            );
        }
    }

    private void applyRequestedImportance(HttpServletRequest request,
            Job job) {
        job.setTechnicalImportant(
                request.getParameter("technical_important") != null);
        job.setExperienceImportant(
                request.getParameter("experience_important") != null);
        job.setProjectImportant(
                request.getParameter("project_important") != null);
        job.setEducationImportant(
                request.getParameter("education_important") != null);
        job.setLanguageImportant(
                request.getParameter("language_important") != null);
    }

    private void notifyAdminsNewJobPending(User user, Job job) {
        if (user == null) {
            return;
        }
        for (String adminId : notificationDAO.getSystemAdminUserIds()) {
            notificationService.send(
                    adminId,
                    user.getUserId(),
                    NotificationType.NEW_JOB_PENDING,
                    "Tin tuyển dụng chờ duyệt",
                    user.getFullName() + " đã cập nhật tin tuyển dụng chờ duyệt: " + job.getTitle(),
                    NotificationRoutes.adminPendingJobs()
            );
        }
    }
}
