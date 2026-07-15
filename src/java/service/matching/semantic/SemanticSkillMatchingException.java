package service.matching.semantic;

public class SemanticSkillMatchingException extends RuntimeException {

    public static final String PUBLIC_MESSAGE
            = "Không thể đánh giá mức độ liên quan giữa các kỹ năng tại thời điểm này. Vui lòng thử lại sau.";

    public SemanticSkillMatchingException(String detail) {
        super(detail);
    }

    public SemanticSkillMatchingException(String detail, Throwable cause) {
        super(detail, cause);
    }
}
