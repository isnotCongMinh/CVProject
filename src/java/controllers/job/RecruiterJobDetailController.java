package controllers.job;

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
import model.Job;
import model.Skill;

@WebServlet(urlPatterns = {"/recruiter/detail-job"})
public class RecruiterJobDetailController extends HttpServlet {
    
    private final String URL_FE = "/view/recruiter/view-detail-job.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            if (id == null || id.isBlank()) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Không tìm thấy job"); 
                request.setAttribute("href", request.getContextPath() + "/recruiter/job-list");
            }
            JobDAO jobDao = new JobDAO();
            jobDao.updateExpiredJobs();
            Job job = jobDao.getJobDetail(id);
            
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
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "Hệ thống lỗi, vui lòng thử lại sau.");      
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }
}
