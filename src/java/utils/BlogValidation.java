package utils;

/**
 * Server-side validation rules shared by blog post and comment write flows.
 */
public final class BlogValidation {

    public static final int POST_TITLE_MAX_LENGTH = 255;
    public static final int POST_CONTENT_MAX_LENGTH = 5000;
    public static final int COMMENT_MAX_LENGTH = 1000;

    private BlogValidation() {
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

    public static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
