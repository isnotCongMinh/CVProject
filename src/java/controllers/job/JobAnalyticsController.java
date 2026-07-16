package controllers.job;

import dal.job.JobAnalyticsDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import utils.JobAnalyticsUtils;

@WebServlet(urlPatterns = {"/analytics/job-event"})
public class JobAnalyticsController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String jobId = request.getParameter("jobId");
        String eventType = request.getParameter("eventType");
        if (jobId == null || jobId.isBlank()
                || !JobAnalyticsDAO.EVENT_APPLY_CLICK.equals(eventType)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            new JobAnalyticsDAO().recordEvent(
                    jobId, eventType, JobAnalyticsUtils.getVisitorKey(request));
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
