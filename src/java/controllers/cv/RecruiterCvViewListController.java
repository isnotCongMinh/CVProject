//package controllers.cv;
//
//import dal.cv.CvDAO;
//import dal.jobcategory.JobCategoryDAO;
//import dal.skill.SkillDAO;
//import enums.JobCategoryStatus;
//import java.io.IOException;
//import java.time.format.DateTimeFormatter;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import model.JobCategory;
//import model.Skill;
//import model.User;
//import model.cv.Cv;
//
//@WebServlet(urlPatterns = {"/recruiter/find-cv"})
//public class RecruiterCvViewListController extends HttpServlet {
//
//    private final String URL_FE = "/view/recruiter/cv/view-list-cv.jsp";
//
//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        try {
//            User user = (User) request.getSession().getAttribute("user");
//            if (user == null || user.getRole() == null
//                    || !user.getRole().getValue().equalsIgnoreCase("recruiter")) {
//                request.setAttribute("type", "error");
//                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này");
//                request.setAttribute("href", request.getContextPath() + "/logout");
//                return;
//            }
//
//            int page = parsePage(request.getParameter("page"));
//            int pageSize = 9;
//            String keyword = normalize(request.getParameter("keyword"));
//            String category = normalize(request.getParameter("category"));
//
//            CvDAO cvDAO = new CvDAO();
//            int totalCv = cvDAO.countPublicCvForRecruiter(keyword, category);
//            int totalPages = (int) Math.ceil((double) totalCv / pageSize);
//            if (totalPages > 0 && page > totalPages) {
//                page = totalPages;
//            }
//
//            List<Cv> cvs = cvDAO.getPublicCvForRecruiter(keyword, category, page, pageSize);
//
//            SkillDAO skillDAO = new SkillDAO();
//            Map<String, List<Skill>> skillMap = new HashMap<>();
//            for (Cv cv : cvs) {
//                skillMap.put(cv.getCvId(), skillDAO.getListSkillByCvId(cv.getCvId()));
//            }
//
//            JobCategoryDAO jobCategoryDAO = new JobCategoryDAO();
//            List<JobCategory> categorys = jobCategoryDAO.getListJobCategory(
//                    null,
//                    JobCategoryStatus.ACTIVE,
//                    "created_desc"
//            );
//
//            request.setAttribute("cvs", cvs);
//            request.setAttribute("skillMap", skillMap);
//            request.setAttribute("categorys", categorys);
//            request.setAttribute("keyword", keyword);
//            request.setAttribute("category", category);
//            request.setAttribute("currentPage", page);
//            request.setAttribute("totalPages", totalPages);
//            request.setAttribute("totalCv", totalCv);
//            request.setAttribute("formatter", DateTimeFormatter.ofPattern("dd/MM/yyyy"));
//        } catch (Exception e) {
//            System.err.println("Error: " + e.getMessage());
//            request.setAttribute("type", "error");
//            request.setAttribute("mess", "Hệ thống lỗi. Vui lòng thử lại sau!");
//        } finally {
//            request.getRequestDispatcher(URL_FE).forward(request, response);
//        }
//    }
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        doGet(request, response);
//    }
//
//    private int parsePage(String rawPage) {
//        try {
//            if (rawPage != null && !rawPage.isBlank()) {
//                return Math.max(1, Integer.parseInt(rawPage));
//            }
//        } catch (NumberFormatException e) {
//            return 1;
//        }
//        return 1;
//    }
//
//    private String normalize(String value) {
//        return value == null ? "" : value.trim();
//    }
//}
