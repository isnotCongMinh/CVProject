package controllers.cv;

import dal.candidate.CandidateDAO;
import dal.cv.CvDAO;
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
public class CandidateCvControllers extends HttpServlet {

    private final String URL_FE = "/view/candidate/cv/view-list-cv.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            User user = (User) request.getSession().getAttribute("user");
            if (user == null || !user.getRole().getValue().equalsIgnoreCase("candidate")) {
                request.setAttribute("type", "error");
                request.setAttribute("mess", "Bạn không có quyền truy cập vào trang này");
                request.setAttribute("href", request.getContextPath() + "/logout");
            } else {
                String userId = user.getUserId();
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

                CvDAO cvDAO = new CvDAO();

                // total records
                int totalCv = cvDAO.countCv(keyword, statusFilter, candidate.getCandidateId());
                // total pages
                int totalPages = (int) Math.ceil((double) totalCv / pageSize);
                // query có phân trang
                List<Cv> cv = cvDAO.getAllCV( keyword,statusFilter, page, pageSize, candidate.getCandidateId() );
                
                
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
