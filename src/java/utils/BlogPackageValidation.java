package utils;

/**
 * Server-side validation rules shared by blog and AI package write flows.
 */
public final class BlogPackageValidation {

    public static final int POST_TITLE_MAX_LENGTH = 255;
    public static final int POST_CONTENT_MAX_LENGTH = 5000;
    public static final int COMMENT_MAX_LENGTH = 1000;
    public static final int PACKAGE_NAME_MAX_LENGTH = 255;
    public static final int PACKAGE_DESCRIPTION_MAX_LENGTH = 5000;
    public static final int PACKAGE_DURATION_MIN_MONTHS = 1;
    public static final int PACKAGE_DURATION_MAX_MONTHS = 120;

    private BlogPackageValidation() {
    }

    public static String getPostError(String title, String content) {
        String normalizedTitle = normalize(title);
        String normalizedContent = normalize(content);
        if (normalizedTitle == null || normalizedContent == null) {
            return "Vui lòng nhập đầy đủ thông tin!";
        }
        if (normalizedTitle.length() > POST_TITLE_MAX_LENGTH) {
            return "Tiêu đề không được vượt quá "
                    + POST_TITLE_MAX_LENGTH + " ký tự.";
        }
        if (normalizedContent.length() > POST_CONTENT_MAX_LENGTH) {
            return "Nội dung không được vượt quá "
                    + POST_CONTENT_MAX_LENGTH + " ký tự.";
        }
        return null;
    }

    public static String getCommentError(String content) {
        String normalizedContent = normalize(content);
        if (normalizedContent == null) {
            return "Bình luận không được để trống.";
        }
        if (normalizedContent.length() > COMMENT_MAX_LENGTH) {
            return "Bình luận không được vượt quá "
                    + COMMENT_MAX_LENGTH + " ký tự.";
        }
        return null;
    }

    public static String getPackageNameError(String name) {
        String normalizedName = normalize(name);
        if (normalizedName == null) {
            return "Tên mức gói không được để trống";
        }
        if (normalizedName.length() > PACKAGE_NAME_MAX_LENGTH) {
            return "Tên mức gói không được vượt quá "
                    + PACKAGE_NAME_MAX_LENGTH + " ký tự";
        }
        return null;
    }

    public static String getPackageDescriptionError(String description) {
        String normalizedDescription = normalizeOptional(description);
        if (normalizedDescription.length() > PACKAGE_DESCRIPTION_MAX_LENGTH) {
            return "Mô tả không được vượt quá "
                    + PACKAGE_DESCRIPTION_MAX_LENGTH + " ký tự";
        }
        return null;
    }

    public static String getPackageDurationError(int durationMonths) {
        if (durationMonths < PACKAGE_DURATION_MIN_MONTHS
                || durationMonths > PACKAGE_DURATION_MAX_MONTHS) {
            return "Thời hạn phải từ " + PACKAGE_DURATION_MIN_MONTHS
                    + " đến " + PACKAGE_DURATION_MAX_MONTHS + " tháng";
        }
        return null;
    }

    public static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    public static String normalizeOptional(String value) {
        return value == null ? "" : value.trim();
    }
}
