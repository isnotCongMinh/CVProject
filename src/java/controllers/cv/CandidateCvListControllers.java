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
import dal.matching.CandidateAiUsageDAO;
import dal.skill.SkillDAO;
import enums.CvStatus;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import model.Candidate;
import model.User;
import model.cv.Cv;

@WebServlet(urlPatterns = {"/cv"})
public class CandidateCvListControllers extends HttpServlet {

    private final String URL_FE = "/view/candidate/cv/view-list-cv.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            CvDAO cvDAO = new CvDAO();
            ActivityDAO activityDAO = new ActivityDAO();
            AwardDAO awardDAO = new AwardDAO();
            CertificateDAO certificateDAO = new CertificateDAO();
            EducationDAO educationDAO = new EducationDAO();
            ProjectDAO projectDAO = new ProjectDAO();
            ReferenceDAO referenceDAO = new ReferenceDAO();
            WorkExperienceDAO workExperienceDAO = new WorkExperienceDAO();
            SkillDAO skillDAO = new SkillDAO();
            CandidateAiUsageDAO aiUsage = new CandidateAiUsageDAO();

            User user = (User) request.getSession().getAttribute("user");
            if (user == null || user.getRole() == null
                    || !user.getRole().getValue().equalsIgnoreCase("candidate")) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này");
                request.setAttribute("href", request.getContextPath() + "/logout");
            } else {
                String userId = user.getUserId();

                String id = request.getParameter("id");
                String type = request.getParameter("type");
                if (id != null && type != null && type.equals("delete")) {
                    CandidateDAO candidateDAO = new CandidateDAO();
                    Candidate candidate = candidateDAO.getCandidateDetailByUserId(userId);
                    Cv cv = cvDAO.getDetailCv(id);

                    if (candidate == null || candidate.getCandidateId() == null
                            || cv == null
                            || !candidate.getCandidateId().equals(cv.getCandidateId())) {
                        request.setAttribute("type", "error");
                        request.setAttribute("mess",
                                "CV không tồn tại hoặc bạn không có quyền xóa CV này.");
                        request.setAttribute("href", request.getContextPath() + "/cv");
                        return;
                    }

                    activityDAO.deleteByCvId(id);
                    awardDAO.deleteByCvId(id);
                    certificateDAO.deleteByCvId(id);
                    educationDAO.deleteByCvId(id);
                    projectDAO.deleteByCvId(id);
                    referenceDAO.deleteByCvId(id);
                    workExperienceDAO.deleteByCvId(id);
                    skillDAO.deleteCvSkillByCvId(id);
                    aiUsage.deleteCandidateAIUsageByCvId(id);
                    cvDAO.deleteByCvId(id);

                    request.setAttribute("type", "success");
                    request.setAttribute("mess", "Xóa CV thành công");
                    request.setAttribute("href", request.getContextPath() + "/cv");
                } else {
                    int page = 1;
                    int pageSize = 10;

                    try {
                        String pageParam = request.getParameter("page");
                        if (pageParam != null) {
                            page = Integer.parseInt(pageParam);
                        }
                    } catch (NumberFormatException e) {
                        page = 1;
                    }

                    // lấy filter
                    String keyword = request.getParameter("keyword");
                    String statusFilter = request.getParameter("status");

                    if (keyword == null) {
                        keyword = "";
                    }
                    if (statusFilter == null) {
                        statusFilter = "";
                    }

                    CandidateDAO candidateDAO = new CandidateDAO();
                    Candidate candidate = candidateDAO.getCandidateDetailByUserId(userId);

                    // total records
                    int totalCv = cvDAO.countCv(keyword, statusFilter, candidate.getCandidateId());
                    // total pages
                    int totalPages = (int) Math.ceil((double) totalCv / pageSize);
                    // query có phân trang
                    List<Cv> cv = cvDAO.getAllCV(keyword, statusFilter, page, pageSize, candidate.getCandidateId());

                    request.setAttribute("cvList", cv);
                    List<CvStatus> CvStatusList = Arrays.asList(CvStatus.values());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                    request.setAttribute("formatter", formatter);
                    request.setAttribute("statusFilter", statusFilter);
                    request.setAttribute("searchQuery", keyword);
                    request.setAttribute("CvStatusList", CvStatusList);
                    request.setAttribute("currentPage", page);
                    request.setAttribute("totalPages", totalPages);
                }
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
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
            request.setAttribute("type", "error");
            request.setAttribute("mess", "The system error. Please try again!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }
}
