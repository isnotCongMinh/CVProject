package controllers.job;
import dal.company.CompanyDAO;
import dal.job.JobDAO;
import dal.skill.SkillDAO;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import model.Company;
import model.Job;
import model.Skill;

@WebServlet(urlPatterns = {"/job-detail"})
public class CandidateJobDetailController extends HttpServlet {
    
    private final String URL_FE = "/view/job/CandidateViewDetail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            if (id == null || id.isBlank()) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Không tìm thấy job"); 
                request.setAttribute("href", request.getContextPath() + "/jobs");
            }
            
            JobDAO jobDao = new JobDAO();
            Job job = jobDao.getJobDetail(id);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // format ngày hết hạn
            String expiredAtFormatted = job.getExpiredAt().format(formatter);

            // ngày hiện tại
            LocalDateTime now = LocalDateTime.now();

            // số ngày còn lại
            long daysLeft =
                    ChronoUnit.DAYS.between(
                            now.toLocalDate(),
                            job.getExpiredAt().toLocalDate()
                    );

            // kiểm tra hết hạn chưa
            boolean expired = daysLeft < 0;
            
            CompanyDAO companyDAO = new CompanyDAO();
                                                    
            Company company = companyDAO.getDetailCompany(job.getCompanyId());

            SkillDAO skillDAO = new SkillDAO();
            List<Skill> skillList = skillDAO.getListSkillByJobId(job.getJobId());
            
            
            request.setAttribute("skillList", skillList);
            request.setAttribute("company", company);
            request.setAttribute("expiredAtFormatted",expiredAtFormatted);
            request.setAttribute("daysLeft",daysLeft);
            request.setAttribute("expired",expired);
            request.setAttribute("createdAtAtFormatted", job.getCreatedAt().format(formatter));
           
            request.setAttribute("job", job);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error" );
            request.setAttribute("mess", "The system error. Please try again!");      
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
