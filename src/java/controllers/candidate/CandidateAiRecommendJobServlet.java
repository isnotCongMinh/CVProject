package controllers.candidate;

import dal.candidate.CandidateDAO;
import dal.matching.CandidateAiPackageDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.JobMatchResult;
import model.User;
import dal.matching.CandidateAiUsageDAO;
import dal.matching.CandidateJobRecommendDAO;
import dal.job.JobAnalyticsDAO;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import model.AiRecommendConfig;
import model.Candidate;
import utils.JobAnalyticsUtils;
import service.matching.CandidateJobRecommendationService;

@WebServlet(name = "CandidateAiRecommendJobServlet", urlPatterns = {"/candidate/ai-recommend-jobs"})
public class CandidateAiRecommendJobServlet extends HttpServlet {

    private final CandidateAiUsageDAO usageDAO = new CandidateAiUsageDAO();
    private final CandidateJobRecommendDAO recommendDAO = new CandidateJobRecommendDAO();
    private final CandidateAiPackageDAO packageDAO = new CandidateAiPackageDAO();
    private final CandidateJobRecommendationService recommendationService = new CandidateJobRecommendationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        String cvId = request.getParameter("cvId");

        CandidateDAO candidateDAO = new CandidateDAO();
        Candidate candidate = candidateDAO.getCandidateDetailByUserId(user.getUserId());

        if (candidate == null) {
            request.setAttribute("error", "Không tìm thấy hồ sơ candidate của tài khoản này.");
            request.getRequestDispatcher("/view/candidate/ai-recommend-jobs.jsp")
                    .forward(request, response);
            return;
        }

        String candidateId = candidate.getCandidateId();

        if (cvId == null || cvId.trim().isEmpty()) {
            request.setAttribute("error", "Không tìm thấy CV để gợi ý việc làm.");
            request.getRequestDispatcher("/view/candidate/ai-recommend-jobs.jsp")
                    .forward(request, response);
            return;
        }

        if (candidateId == null || candidateId.trim().isEmpty()) {
            request.setAttribute("error", "Không tìm thấy thông tin candidate.");
            request.getRequestDispatcher("/view/candidate/ai-recommend-jobs.jsp")
                    .forward(request, response);
            return;
        }

        if (!recommendDAO.isCvOwnedByCandidate(cvId, candidateId)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền dùng CV này.");
            return;
        }

        AiRecommendConfig config = packageDAO.getActiveJobRecommendationPackage(candidateId);

        if (config == null) {
            config = packageDAO.getFreeConfig();
        }

        String packageId = config.getPackageId();

        boolean isFree = (packageId == null);

        int dailyLimit;
        int recommendLimit;

        if (isFree) {
            dailyLimit = 1;
            recommendLimit = 3;
        } else {
            /*
        Gói trả phí:
        - Không giới hạn số lần dùng
        - Nếu recommend_limit trong DB > 0 thì dùng theo DB
        - Nếu recommend_limit = 0 hoặc NULL thì cho lấy nhiều job
             */
            dailyLimit = -1; // -1 nghĩa là không giới hạn

            if (config.getRecommendLimit() > 0) {
                recommendLimit = config.getRecommendLimit();
            } else {
                recommendLimit = 999;
            }
        }

        int usedToday = usageDAO.countTodayUsage(candidateId, packageId);

        /*
    Chỉ chặn lượt đối với FREE.
    Gói trả phí thì bỏ qua check limit.
         */
        if (isFree && usedToday >= dailyLimit) {
            request.setAttribute("error",
                    "Bạn đã dùng hết 1 lượt AI Recommend Jobs miễn phí hôm nay. Hãy quay lại vào ngày mai hoặc nâng cấp gói để dùng thêm.");

            request.setAttribute("usedToday", Math.min(usedToday, dailyLimit));
            request.setAttribute("dailyLimit", dailyLimit);
            request.setAttribute("recommendLimit", recommendLimit);
            request.setAttribute("packageName", config.getPackageName());
            request.setAttribute("isUnlimited", false);

            request.getRequestDispatcher("/view/candidate/ai-recommend-jobs.jsp")
                    .forward(request, response);
            return;
        }

        boolean hasAiSummary = config.isHasAiSummary();
        List<JobMatchResult> results;

        try {
            results = recommendationService.recommendJobs(
                    cvId,
                    recommendLimit
            );
        } catch (Exception e) {
            e.printStackTrace();

            String message = e.getMessage();

            if (message != null
                    && (message.contains("HTTP 429")
                    || message.contains("too_many_requests")
                    || message.contains("quota"))) {

                request.setAttribute(
                        "error",
                        "Hệ thống AI đang vượt giới hạn lượt gọi Gemini. "
                        + "Vui lòng chờ một lúc rồi thử lại."
                );

            } else {
                request.setAttribute(
                        "error",
                        "Không thể phân tích CV vào lúc này. "
                        + "Vui lòng thử lại sau."
                );
            }

            request.setAttribute("cvId", cvId);
            request.setAttribute("candidateId", candidateId);
            request.setAttribute(
                    "recommendLimit",
                    recommendLimit
            );
            request.setAttribute(
                    "packageName",
                    config.getPackageName()
            );

            request.getRequestDispatcher(
                    "/view/candidate/ai-recommend-jobs.jsp"
            ).forward(request, response);

            return;
        }
        trackImpressions(request, results);

        usageDAO.insertUsage(candidateId, cvId, packageId);

        request.setAttribute("results", results);
        request.setAttribute("cvId", cvId);
        request.setAttribute("candidateId", candidateId);

        if (isFree) {
            request.setAttribute("usedToday", usedToday + 1);
            request.setAttribute("dailyLimit", dailyLimit);
            request.setAttribute("isUnlimited", false);
        } else {
            request.setAttribute("usedToday", usedToday + 1);
            request.setAttribute("dailyLimit", -1);
            request.setAttribute("isUnlimited", true);
        }

        request.setAttribute("recommendLimit", recommendLimit);
        request.setAttribute("packageName", config.getPackageName());

        request.getRequestDispatcher("/view/candidate/ai-recommend-jobs.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
    }

    private void trackImpressions(HttpServletRequest request,
            List<JobMatchResult> results) {
        if (results == null || results.isEmpty()) {
            return;
        }
        try {
            List<String> jobIds = results.stream()
                    .map(JobMatchResult::getJobId)
                    .toList();
            new JobAnalyticsDAO().recordImpressionsByJobIds(
                    jobIds, JobAnalyticsUtils.getVisitorKey(request));
        } catch (IllegalArgumentException e) {
            System.err.println("Job analytics error: " + e.getMessage());
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
