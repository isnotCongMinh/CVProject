package utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import model.User;

public final class JobAnalyticsUtils {

    private JobAnalyticsUtils() {
    }

    public static String getVisitorKey(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        Object value = session.getAttribute("user");
        if (value instanceof User) {
            User user = (User) value;
            if (user.getUserId() != null && !user.getUserId().isBlank()) {
                return "user:" + user.getUserId();
            }
        }
        return "session:" + session.getId();
    }
}
