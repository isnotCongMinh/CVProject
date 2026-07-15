package service;

import dal.NotificationDAO;
import enums.NotificationType;

public class NotificationService {

    private final NotificationDAO notificationDAO;

    public NotificationService() {
        this(new NotificationDAO());
    }

    public NotificationService(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    public boolean send(String userId, String senderId, NotificationType type,
            String title, String message, String actionUrl) {
        if (isBlank(userId) || type == null || isBlank(title)
                || isBlank(message) || isBlank(actionUrl)
                || !actionUrl.startsWith("/")) {
            System.err.println("Notification skipped because required data is invalid. Type: " + type);
            return false;
        }
        if (senderId != null && userId.equals(senderId)) {
            return false;
        }

        boolean created = notificationDAO.createNotification(
                userId, senderId, type.name(), title, message, actionUrl);
        if (!created) {
            System.err.println("Notification could not be created. Type: " + type
                    + ", recipient: " + userId);
        }
        return created;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
