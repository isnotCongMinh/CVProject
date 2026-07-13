package controllers.job;

import dal.company.CompanyDAO;
import dal.cvapply.CvApplyDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import model.Company;
import model.Job;
import model.Skill;
import model.User;
import utils.RecruiterJobAccessUtils;

@WebServlet(urlPatterns = {"/recruiter/detail-job"})
public class RecruiterJobDetailController extends HttpServlet {

    private final String URL_FE = "/view/recruiter/view-detail-job.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User recruiter = RecruiterJobAccessUtils
                .getAuthenticatedRecruiter(request);
        if (recruiter == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            String id = request.getParameter("id");
            if (id == null || id.isBlank()) {
                response.sendRedirect(
                        request.getContextPath() + "/recruiter/job-list");
                return;
            }
            JobDAO jobDao = new JobDAO();

            jobDao.updateExpiredJobs();
            if (!RecruiterJobAccessUtils.canManageJob(
                    request, jobDao, id, recruiter)) {
                response.sendRedirect(
                        request.getContextPath() + "/recruiter/job-list");
                return;
            }

            Job job = jobDao.getJobDetail(id);
            if (job == null) {
                response.sendRedirect(
                        request.getContextPath() + "/recruiter/job-list");
                return;
            }
            CompanyDAO companyDAO = new CompanyDAO();
            Company company = companyDAO.getCompanyById(job.getCompanyId());
            boolean locked = false;
            if (company != null && company.getStatus() != null) {
                locked = company.getStatus().toString().equalsIgnoreCase("LOCKED");
            }

            request.setAttribute("company", company);
            request.setAttribute("locked", locked);
            SkillDAO skillDAO = new SkillDAO();
            List<Skill> skillList = skillDAO.getListSkillByJobId(job.getJobId());

            String skills = skillList.stream()
                    .map(Skill::getName)
                    .collect(Collectors.joining(", "));

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            request.setAttribute("expiredAtFormatted", job.getExpiredAt().format(formatter));
            request.setAttribute("createdAtAtFormatted", job.getCreatedAt().format(formatter));
            request.setAttribute("updatedAtFormatted", job.getUpdatedAt().format(formatter));
            request.setAttribute("job", job);
            request.setAttribute("skills", skills);
            request.setAttribute("applicationCount",
                    new CvApplyDAO().getSummaryByJobId(id).getTotal());
            request.getRequestDispatcher(URL_FE).forward(request, response);
        } catch (Exception e) {
            response.sendRedirect(
                    request.getContextPath() + "/recruiter/job-list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }
}
