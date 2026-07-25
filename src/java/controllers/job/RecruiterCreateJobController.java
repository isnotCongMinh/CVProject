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
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import model.Company;
import model.Job;
import model.Skill;
import model.User;
import service.NotificationService;
import utils.NotificationRoutes;
import service.matching.JobMatchingCriteria;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 *
 * @author THIS PC
 */
@WebServlet(name = "RecruiterCreateJobController", urlPatterns = {"/recruiter/createjob"})
public class RecruiterCreateJobController extends HttpServlet {

    private static final DateTimeFormatter STRICT_DATE_FORMATTER
            = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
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
            out.println("<title>Servlet RecruiterCreateJobController</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet RecruiterCreateJobController at " + request.getContextPath() + "</h1>");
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
        HttpSession session = request.getSession();

        Company company = (Company) session.getAttribute("company");
        if (company != null && company.getStatus() == CompanyStatus.LOCKED) {
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Công ty của bạn đang bị khóa. Bạn không thể đăng tuyển dụng.");
            request.getRequestDispatcher("/view/public/notify.jsp").forward(request, response);
            return;
        }
        request.setAttribute("company", company);
        SkillDAO skillDAO = new SkillDAO();

        request.setAttribute("skills", skillDAO.getAllSkills());
        request.getRequestDispatcher("/view/recruiter/createjob.jsp").forward(request, response);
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
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            HttpSession session = request.getSession();

            User user = (User) session.getAttribute("user");

            Company company = (Company) session.getAttribute("company");

            Job job = new Job();

            job.setJobId(UUID.randomUUID().toString());

            job.setCompanyId(company.getCompanyId());

            job.setUserCreated(user.getUserId());
            String[] skillIds = request.getParameterValues("skills");
            String titleParam = request.getParameter("job_title");

            String title = titleParam == null
                    ? ""
                    : titleParam.trim().replaceAll("\\s+", " ");

            if (title.isEmpty()) {
                loadFormData(request);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute(
                        "error",
                        "Vui lòng nhập tiêu đề công việc"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }
            if (title.length() > 255) {
                loadFormData(request);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute(
                        "error",
                        "Tiêu đề công việc không được vượt quá 255 ký tự"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }

            job.setTitle(title);

            String locationParam = request.getParameter("location");
            String location = locationParam == null
                    ? ""
                    : locationParam.trim();

            if (location.isEmpty()) {
                loadFormData(request);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute(
                        "error",
                        "Vui lòng chọn tỉnh/thành phố"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }

            job.setSalary(JobSalary.valueOf(
                    request.getParameter("salary")));

            job.setExperience(JobExperience.valueOf(
                    request.getParameter("experience")));

            job.setEducation(JobMatchingCriteria.parseEducationRequirement(
                    request.getParameter("education")));

            job.setLevel(JobLevel.valueOf(
                    request.getParameter("level")));

            job.setLocation(location);

            String quantityStr = request.getParameter("quantity");
            job.setDescription(request.getParameter("description"));

            job.setRequirements(request.getParameter("requirements"));

            job.setBenefits(request.getParameter("benefits"));

            applyRequestedImportance(request, job);
            String expiredDateStr = request.getParameter("expired_at");

            int quantity;
            try {
                quantity = Integer.parseInt(quantityStr);

                if (quantity <= 0) {
                    loadFormData(request);
                    request.setAttribute("job", job);

                    request.setAttribute("selectedSkills", skillIds);
                    request.setAttribute("error", "Số lượng tuyển phải lớn hơn 0");

                    request.getRequestDispatcher("/view/recruiter/createjob.jsp").forward(request, response);
                    return;
                }
                job.setQuantity(quantity);
            } catch (NumberFormatException e) {
                loadFormData(request);
                request.setAttribute("job", job);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("error", "Số lượng tuyển không hợp lệ");
                request.getRequestDispatcher("/view/recruiter/createjob.jsp").forward(request, response);
                return;
            }

            LocalDate expiredDate;

            if (expiredDateStr == null || expiredDateStr.isBlank()) {
                loadFormData(request);

                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute(
                        "error",
                        "Vui lòng chọn hạn nộp hồ sơ"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }

// Năm bắt buộc đúng 4 chữ số, định dạng yyyy-MM-dd
            if (!expiredDateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                loadFormData(request);

                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute(
                        "error",
                        "Ngày không hợp lệ hoặc năm phải có đúng 4 chữ số"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }

            try {
                expiredDate = LocalDate.parse(
                        expiredDateStr,
                        STRICT_DATE_FORMATTER
                );
            } catch (DateTimeParseException e) {
                loadFormData(request);

                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute(
                        "error",
                        "Hạn nộp hồ sơ không phải là ngày hợp lệ"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }

            if (expiredDate.isBefore(LocalDate.now())) {
                loadFormData(request);

                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("job", job);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute(
                        "error",
                        "Hạn nộp hồ sơ phải lớn hơn hoặc bằng ngày hiện tại"
                );

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }

            job.setExpiredAt(expiredDate.atStartOfDay());
            if (skillIds == null || skillIds.length == 0) {
                loadFormData(request);

                request.setAttribute("job", job);
                request.setAttribute("selectedSkills", new String[0]);
                request.setAttribute("invalidDate", expiredDateStr);
                request.setAttribute("error", "Bạn chưa chọn skill");

                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp"
                ).forward(request, response);

                return;
            }
            JobDAO dao = new JobDAO();

            job.setStatus(JobStatus.PENDING);

            SkillDAO skillDAO = new SkillDAO();
            List<Skill> selectedSkills = skillDAO.getSkillsByIds(skillIds);
            JobMatchingCriteria.normalizeImportance(job, selectedSkills);
            try {
                JobMatchingCriteria.requireAnyActive(job, selectedSkills);
            } catch (IllegalArgumentException e) {
                loadFormData(request);
                request.setAttribute("job", job);
                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("error", e.getMessage());
                request.getRequestDispatcher(
                        "/view/recruiter/createjob.jsp")
                        .forward(request, response);
                return;
            }

            boolean success = dao.insertJob(job);

            if (success) {
                JobSkillDAO jobSkillDAO = new JobSkillDAO();

                if (skillIds != null) {

                    for (String skillId : skillIds) {

                        jobSkillDAO.insertJobSkill(UUID.randomUUID().toString(), skillId, job.getJobId());
                    }
                }
                notifyAdminsNewJobPending(user, job);
                response.sendRedirect(request.getContextPath() + "/recruiter/job-list");
            } else {
                loadFormData(request);
                request.setAttribute("job", job);

                request.setAttribute("selectedSkills", skillIds);
                request.setAttribute("error", "Create Job Failed");

                request.getRequestDispatcher("/view/recruiter/createjob.jsp").forward(request, response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            loadFormData(request);
            request.setAttribute("error", e.getMessage());

            request.getRequestDispatcher("/view/recruiter/createjob.jsp").forward(request, response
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

    private void loadFormData(HttpServletRequest request) {
        SkillDAO skillDAO = new SkillDAO();
        request.setAttribute("skills", skillDAO.getAllSkills());
        if (request.getAttribute("selectedSkills") == null) {
            request.setAttribute("selectedSkills", new String[0]);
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
        for (String adminId : notificationDAO.getSystemAdminUserIds()) {
            notificationService.send(
                    adminId,
                    user.getUserId(),
                    NotificationType.NEW_JOB_PENDING,
                    "Tin tuyển dụng chờ duyệt",
                    user.getFullName() + " đã tạo tin tuyển dụng mới: " + job.getTitle(),
                    NotificationRoutes.adminPendingJobs()
            );
        }
    }
}
