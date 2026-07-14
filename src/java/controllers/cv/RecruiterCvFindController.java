package controllers.cv;

import dal.company.CompanyDAO;
import dal.cv.CvDAO;
import dal.jobcategory.JobCategoryDAO;
import dal.skill.SkillDAO;
import enums.JobCategoryStatus;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Collections;
import model.Company;
import model.JobCategory;
import model.Skill;
import model.User;
import model.cv.Cv;

@WebServlet(urlPatterns = {"/recruiter/find-cv"})
public class RecruiterCvFindController extends HttpServlet {

    private final String URL_FE = "/view/recruiter/cv/find-cv.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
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

            User user = (User) request.getSession().getAttribute("user");
            if (user == null || user.getRole() == null
                    || !user.getRole().getValue().equalsIgnoreCase("recruiter")) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này");
                request.setAttribute("href", request.getContextPath() + "/logout");
                return;
            }
            CompanyDAO companyDAO = new CompanyDAO();
            Company company = companyDAO.getDetailCompanyByUserId(user.getUserId());

            boolean locked = false;

            if (company != null && company.getStatus() != null) {
                locked = company.getStatus().toString().equalsIgnoreCase("LOCKED");
            }

            if (locked) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Công ty của bạn đã bị khóa, bạn không thể xem và thao tác trên trang này.");
                request.setAttribute("href", request.getContextPath() + "/recruiter/job-list");

                request.setAttribute("locked", true);
                request.setAttribute("cvs", Collections.emptyList());
                request.setAttribute("skillMap", new HashMap<String, List<Skill>>());
                request.setAttribute("categorys", Collections.emptyList());
                request.setAttribute("keyword", "");
                request.setAttribute("category", "");
                request.setAttribute("currentPage", 1);
                request.setAttribute("totalPages", 0);
                request.setAttribute("totalCv", 0);
                request.setAttribute("formatter", DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                return;
            }
            String keyword = request.getParameter("keyword");
            String category = request.getParameter("category");

            CvDAO cvDAO = new CvDAO();
            int totalCv = cvDAO.countPublicCvForRecruiter(keyword, category);
            int totalPages = (int) Math.ceil((double) totalCv / pageSize);
            if (totalPages > 0 && page > totalPages) {
                page = totalPages;
            }

            List<Cv> cvs = cvDAO.getPublicCvForRecruiter(keyword, category, page, pageSize);

            SkillDAO skillDAO = new SkillDAO();
            Map<String, List<Skill>> skillMap = new HashMap<>();
            for (Cv cv : cvs) {
                skillMap.put(cv.getCvId(), skillDAO.getListSkillByCvId(cv.getCvId()));
            }

            JobCategoryDAO jobCategoryDAO = new JobCategoryDAO();
            List<JobCategory> categorys = jobCategoryDAO.getListJobCategory(null, JobCategoryStatus.ACTIVE, "created_desc");

            request.setAttribute("cvs", cvs);
            request.setAttribute("skillMap", skillMap);
            request.setAttribute("categorys", categorys);
            request.setAttribute("keyword", keyword);
            request.setAttribute("category", category);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalCv", totalCv);
            request.setAttribute("formatter", DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            request.setAttribute("type", "error");
            request.setAttribute("mess", "Hệ thống lỗi. Vui lòng thử lại sau!");
        } finally {
            request.getRequestDispatcher(URL_FE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
