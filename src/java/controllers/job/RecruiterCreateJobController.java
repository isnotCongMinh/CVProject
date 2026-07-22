package controllers.job;

import dal.JobSkillDAO;
import dal.NotificationDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import enums.CompanyStatus;
import enums.JobEducation;
import enums.JobExperience;
import enums.JobLevel;
import enums.JobSalary;
import enums.JobStatus;
import enums.NotificationType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import model.Company;
import model.Job;
import model.Skill;
import model.User;
import service.NotificationService;
import service.matching.JobMatchingCriteria;
import utils.NotificationRoutes;

@WebServlet(
        name = "RecruiterCreateJobController",
        urlPatterns = {"/recruiter/createjob"}
)
public class RecruiterCreateJobController extends HttpServlet {

    private static final String CREATE_JOB_VIEW
            = "/view/recruiter/createjob.jsp";

    private final NotificationDAO notificationDAO
            = new NotificationDAO();

    private final NotificationService notificationService
            = new NotificationService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        User user = session == null
                ? null
                : (User) session.getAttribute("user");

        Company company = session == null
                ? null
                : (Company) session.getAttribute("company");

        if (user == null || company == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        if (company.getStatus() == CompanyStatus.LOCKED) {
            request.setAttribute("type", "error");
            request.setAttribute(
                    "mess",
                    "Công ty của bạn đang bị khóa. "
                    + "Bạn không thể đăng tuyển dụng."
            );

            request.getRequestDispatcher(
                    "/view/public/notify.jsp"
            ).forward(request, response);
            return;
        }

        request.setAttribute("company", company);
        loadFormData(request);

        request.getRequestDispatcher(
                CREATE_JOB_VIEW
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        User user = session == null
                ? null
                : (User) session.getAttribute("user");

        Company company = session == null
                ? null
                : (Company) session.getAttribute("company");

        if (user == null || company == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login"
            );
            return;
        }

        if (company.getStatus() == CompanyStatus.LOCKED) {
            request.setAttribute("type", "error");
            request.setAttribute(
                    "mess",
                    "Công ty của bạn đang bị khóa. "
                    + "Bạn không thể đăng tuyển dụng."
            );

            request.getRequestDispatcher(
                    "/view/public/notify.jsp"
            ).forward(request, response);
            return;
        }

        Job job = new Job();
        String[] skillIds = request.getParameterValues("skills");

        try {
            job.setJobId(UUID.randomUUID().toString());
            job.setCompanyId(company.getCompanyId());
            job.setUserCreated(user.getUserId());

            String title = normalizeText(
                    request.getParameter("job_title")
            );

            if (title.isBlank()) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Vui lòng nhập tiêu đề công việc."
                );
                return;
            }

            job.setTitle(title);

            JobSalary salary = parseEnum(
                    JobSalary.class,
                    request.getParameter("salary"),
                    null
            );

            if (salary == null) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Mức lương không hợp lệ."
                );
                return;
            }

            job.setSalary(salary);

            JobExperience experience = parseEnum(
                    JobExperience.class,
                    request.getParameter("experience"),
                    null
            );

            if (experience == null) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Yêu cầu kinh nghiệm không hợp lệ."
                );
                return;
            }

            job.setExperience(experience);

            JobLevel level = parseEnum(
                    JobLevel.class,
                    request.getParameter("level"),
                    null
            );

            if (level == null) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Cấp bậc công việc không hợp lệ."
                );
                return;
            }

            job.setLevel(level);

            JobEducation education = parseEnum(
                    JobEducation.class,
                    request.getParameter("education"),
                    JobEducation.NO_REQUIREMENT
            );

            job.setEducation(education);

            String location = normalizeText(
                    request.getParameter("location")
            );

            if (location.isBlank()) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Vui lòng chọn tỉnh/thành phố."
                );
                return;
            }

            job.setLocation(location);

            job.setDescription(
                    safeTrim(request.getParameter("description"))
            );

            job.setRequirements(
                    safeTrim(request.getParameter("requirements"))
            );

            job.setBenefits(
                    safeTrim(request.getParameter("benefits"))
            );

            applyRequestedImportance(request, job);

            /*
             * Không yêu cầu học vấn thì tuyệt đối không được lưu
             * học vấn là tiêu chí AI Matching quan trọng.
             */
            if (job.getEducation()
                    == JobEducation.NO_REQUIREMENT) {
                job.setEducationImportant(false);
            }

            String quantityStr
                    = request.getParameter("quantity");

            int quantity;

            try {
                quantity = Integer.parseInt(
                        safeTrim(quantityStr)
                );
            } catch (NumberFormatException ex) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Số lượng tuyển không hợp lệ."
                );
                return;
            }

            if (quantity <= 0) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Số lượng tuyển phải lớn hơn 0."
                );
                return;
            }

            job.setQuantity(quantity);

            String expiredDateStr
                    = request.getParameter("expired_at");

            LocalDate expiredDate;

            try {
                expiredDate = LocalDate.parse(
                        safeTrim(expiredDateStr)
                );
            } catch (Exception ex) {
                request.setAttribute(
                        "invalidDate",
                        expiredDateStr
                );

                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Hạn nộp hồ sơ không hợp lệ."
                );
                return;
            }

            if (expiredDate.getYear() > 2040) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Năm không được vượt quá 2040."
                );
                return;
            }

            if (expiredDate.isBefore(LocalDate.now())) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Hạn nộp hồ sơ phải lớn hơn "
                        + "hoặc bằng ngày hiện tại."
                );
                return;
            }

            job.setExpiredAt(
                    expiredDate.atStartOfDay()
            );

            JobDAO jobDAO = new JobDAO();

            if (jobDAO.isDuplicateJobTitle(
                    company.getCompanyId(),
                    job.getTitle()
            )) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Bạn đã có một tin tuyển dụng "
                        + "với tiêu đề này."
                );
                return;
            }

            SkillDAO skillDAO = new SkillDAO();

            List<Skill> selectedSkills
                    = skillDAO.getSkillsByIds(skillIds);

            /*
             * Chuẩn hóa các checkbox AI Matching dựa trên
             * dữ liệu thực tế của tin tuyển dụng.
             */
            JobMatchingCriteria.normalizeImportance(
                    job,
                    selectedSkills
            );

            /*
             * Bảo đảm quy tắc học vấn vẫn đúng sau khi
             * normalizeImportance() chạy.
             */
            if (job.getEducation()
                    == JobEducation.NO_REQUIREMENT) {
                job.setEducationImportant(false);
            }

            try {
                JobMatchingCriteria.requireAnyActive(
                        job,
                        selectedSkills
                );
            } catch (IllegalArgumentException ex) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        ex.getMessage()
                );
                return;
            }

            job.setStatus(JobStatus.PENDING);

            boolean success = jobDAO.insertJob(job);

            if (!success) {
                forwardWithError(
                        request,
                        response,
                        job,
                        skillIds,
                        "Tạo tin tuyển dụng thất bại."
                );
                return;
            }

            insertJobSkills(job.getJobId(), skillIds);
            notifyAdminsNewJobPending(user, job);

            response.sendRedirect(
                    request.getContextPath()
                    + "/recruiter/job-list"
            );

        } catch (IllegalArgumentException ex) {
            ex.printStackTrace();

            forwardWithError(
                    request,
                    response,
                    job,
                    skillIds,
                    "Dữ liệu gửi lên không hợp lệ."
            );

        } catch (Exception ex) {
            ex.printStackTrace();

            forwardWithError(
                    request,
                    response,
                    job,
                    skillIds,
                    "Đã xảy ra lỗi khi tạo tin tuyển dụng."
            );
        }
    }

    private void loadFormData(
            HttpServletRequest request
    ) {
        SkillDAO skillDAO = new SkillDAO();

        request.setAttribute(
                "skills",
                skillDAO.getAllSkills()
        );

        if (request.getAttribute("selectedSkills") == null) {
            request.setAttribute(
                    "selectedSkills",
                    new String[0]
            );
        }
    }

    private void forwardWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            Job job,
            String[] skillIds,
            String errorMessage
    ) throws ServletException, IOException {

        request.setAttribute("job", job);

        request.setAttribute(
                "selectedSkills",
                skillIds == null
                        ? new String[0]
                        : skillIds
        );

        request.setAttribute(
                "error",
                errorMessage
        );

        loadFormData(request);

        request.getRequestDispatcher(
                CREATE_JOB_VIEW
        ).forward(request, response);
    }

    private void applyRequestedImportance(
            HttpServletRequest request,
            Job job
    ) {
        job.setTechnicalImportant(
                request.getParameter(
                        "technical_important"
                ) != null
        );

        job.setExperienceImportant(
                request.getParameter(
                        "experience_important"
                ) != null
        );

        job.setProjectImportant(
                request.getParameter(
                        "project_important"
                ) != null
        );

        job.setEducationImportant(
                request.getParameter(
                        "education_important"
                ) != null
        );

        job.setLanguageImportant(
                request.getParameter(
                        "language_important"
                ) != null
        );
    }

    private void insertJobSkills(
            String jobId,
            String[] skillIds
    ) {
        if (skillIds == null || skillIds.length == 0) {
            return;
        }

        JobSkillDAO jobSkillDAO = new JobSkillDAO();

        for (String skillId : skillIds) {
            if (skillId == null || skillId.isBlank()) {
                continue;
            }

            jobSkillDAO.insertJobSkill(
                    UUID.randomUUID().toString(),
                    skillId,
                    jobId
            );
        }
    }

    private void notifyAdminsNewJobPending(
            User user,
            Job job
    ) {
        for (String adminId
                : notificationDAO.getSystemAdminUserIds()) {

            notificationService.send(
                    adminId,
                    user.getUserId(),
                    NotificationType.NEW_JOB_PENDING,
                    "Tin tuyển dụng chờ duyệt",
                    user.getFullName()
                    + " đã tạo tin tuyển dụng mới: "
                    + job.getTitle(),
                    NotificationRoutes.adminPendingJobs()
            );
        }
    }

    private String normalizeText(String value) {
        return safeTrim(value)
                .replaceAll("\\s+", " ");
    }

    private String safeTrim(String value) {
        return value == null
                ? ""
                : value.trim();
    }

    private <E extends Enum<E>> E parseEnum(
            Class<E> enumClass,
            String value,
            E defaultValue
    ) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        try {
            return Enum.valueOf(
                    enumClass,
                    value.trim()
            );
        } catch (IllegalArgumentException ex) {
            return defaultValue;
        }
    }
}