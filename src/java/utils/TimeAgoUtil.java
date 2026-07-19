package utils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class TimeAgoUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private TimeAgoUtil() {
    }

    public static String formatRelative(LocalDateTime dateTime) {
        if (dateTime == null) return "--";

        Duration duration = Duration.between(dateTime, LocalDateTime.now());
        if (duration.isNegative() || duration.toMinutes() < 1) return "Vừa xong";
        if (duration.toMinutes() < 60) return duration.toMinutes() + " phút trước";
        if (duration.toHours() < 24) return duration.toHours() + " giờ trước";
        if (duration.toDays() < 7) return duration.toDays() + " ngày trước";
        return dateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public static String formatLastActive(LocalDateTime lastLoginAt, boolean isOwnProfile) {

        if (isOwnProfile) {
            return "Đang hoạt động";
        }

        return formatLastActive(lastLoginAt);
    }

    public static String formatLastActive(LocalDateTime lastLoginAt) {

        if (lastLoginAt == null) {
            return "--";
        }

        Duration duration = Duration.between(lastLoginAt, LocalDateTime.now());

        if (duration.isNegative() || duration.toMinutes() <= 5) {
            return "Đang hoạt động";
        }

        long minutes = duration.toMinutes();
        if (minutes <= 59) {
            return minutes + " phút trước";
        }

        long hours = duration.toHours();
        if (hours <= 23) {
            return hours + " giờ trước";
        }

        long days = duration.toDays();
        if (days <= 6) {
            return days + " ngày trước";
        }

        return lastLoginAt.format(DATE_FORMATTER);
    }
}
