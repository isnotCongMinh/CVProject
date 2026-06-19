package controllers.cv;

import dal.candidate.CandidateDAO;
import dal.cv.ActivityDAO;
import dal.cv.AwardDAO;
import dal.cv.CertificateDAO;
import dal.cv.CvDAO;
import dal.cv.EducationDAO;
import dal.cv.ProjectDAO;
import dal.cv.ReferenceDAO;
import dal.cv.WorkExperienceDAO;
import dal.skill.SkillDAO;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.Candidate;
import model.Skill;
import model.User;
import model.cv.Activity;
import model.cv.Award;
import model.cv.Certificate;
import model.cv.Cv;
import model.cv.Education;
import model.cv.Project;
import model.cv.Reference;
import model.cv.WorkExperience;

@WebServlet(urlPatterns = {"/detail-cv"})
public class CandidateViewDetailCvControllers extends HttpServlet {
    
    private final String URL_FE = "/view/candidate/cv/view-detail-cv.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            
            String id = request.getParameter("id");
            if (id == null || id.isEmpty()) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Không tìm thấy CV cần xem.");
                return;
            }

            User user = (User) request.getSession().getAttribute("user");
            if (user == null || user.getRole() == null
                    || (!user.getRole().getValue().equalsIgnoreCase("candidate")
                    && !user.getRole().getValue().equalsIgnoreCase("recruiter"))) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này.");
                request.setAttribute("href", request.getContextPath() + "/logout");
                return;
            }
            
            CvDAO cvDAO = new CvDAO();
            Cv cv = cvDAO.getDetailCv(id);
            boolean isCandidateOwner = false;
            if (user.getRole().getValue().equalsIgnoreCase("candidate")) {
                CandidateDAO candidateDAO = new CandidateDAO();
                Candidate candidate = candidateDAO.getCandidateDetailByUserId(user.getUserId());
                isCandidateOwner = candidate != null
                        && candidate.getCandidateId() != null
                        && candidate.getCandidateId().equals(cv == null ? null : cv.getCandidateId());
            }

            boolean isRecruiterViewingPublicCv = user.getRole().getValue().equalsIgnoreCase("recruiter")
                    && cv != null
                    && cv.getStatus() != null
                    && "public".equalsIgnoreCase(cv.getStatus().getValue());

            if (cv == null || (!isCandidateOwner && !isRecruiterViewingPublicCv)) {
                request.setAttribute("type", "error" );
                request.setAttribute("mess", "CV không tồn tại hoặc bạn không có quyền xem CV này.");
                return;
            }

            ActivityDAO activityDAO = new ActivityDAO();
            AwardDAO awardDAO = new AwardDAO();
            CertificateDAO certificateDAO = new CertificateDAO();
            EducationDAO educationDAO = new EducationDAO();
            ProjectDAO projectDAO = new ProjectDAO();
            ReferenceDAO referenceDAO = new ReferenceDAO();
            WorkExperienceDAO workExperienceDAO = new WorkExperienceDAO();
            SkillDAO skillDAO = new SkillDAO();
            
            
            
            List<Activity> activityList = activityDAO.getListActivityByCvId(id.trim());
            List<Award> awardList = awardDAO.getListAwardByCvId(id.trim());
            List<Certificate> certificateList = certificateDAO.getListCertificateByCvId(id.trim());
            List<Education> educationList = educationDAO.getListEducationByCvId(id.trim());
            List<Project> projectList = projectDAO.getListProjectByCvId(id.trim());
            List<Reference> referenceList = referenceDAO.getListReferenceByCvId(id.trim());
            List<WorkExperience> workExperienceList = workExperienceDAO.getListWorkExperienceByCvId(id.trim());
            List<Skill> skillList = skillDAO.getListSkillByCvId(cv.getCvId());
            
            
            request.setAttribute("cv", cv);
            request.setAttribute("activityList", activityList);
            request.setAttribute("awardList", awardList);
            request.setAttribute("certificateList", certificateList);
            request.setAttribute("educationList", educationList);
            request.setAttribute("projectList", projectList);
            request.setAttribute("referenceList", referenceList);
            request.setAttribute("workExperienceList", workExperienceList);
            request.setAttribute("skillList", skillList);
            request.setAttribute("formatter", DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            
            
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
