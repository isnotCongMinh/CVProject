package utils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.CvMatchResult;

/**
 * Builds candidate-facing presentation text from the shared matching result.
 * The scoring result stays unchanged; only the wording is adapted so the
 * candidate receives practical CV-improvement guidance.
 */
public final class CandidateAiMatchingDisplayTextFormatter {

    private static final double TECHNICAL_MAX = 45.0;
    private static final double EXPERIENCE_MAX = 15.0;
    private static final double PROJECT_MAX = 15.0;
    private static final double EDUCATION_MAX = 10.0;
    private static final double LANGUAGE_MAX = 15.0;
    private static final double STRONG_EVIDENCE_RATIO = 0.65;
    private static final double IMPROVEMENT_RATIO = 0.85;

    private CandidateAiMatchingDisplayTextFormatter() {
    }

    public static List<String> formatStrengthItems(CvMatchResult result) {
        List<EvidenceArea> areas = evidenceAreas(result);
        areas.sort(Comparator.comparingDouble(EvidenceArea::ratio).reversed());

        List<String> strengths = new ArrayList<>();
        for (EvidenceArea area : areas) {
            if (area.ratio() >= STRONG_EVIDENCE_RATIO) {
                strengths.add(area.strengthText);
            }
            if (strengths.size() == 3) {
                break;
            }
        }

        if (strengths.isEmpty()) {
            strengths.add("CV của bạn đã cung cấp những thông tin nền tảng để đối chiếu với yêu cầu của vị trí.");
        }
        return strengths;
    }

    public static List<String> formatImprovementItems(CvMatchResult result) {
        List<EvidenceArea> areas = evidenceAreas(result);
        areas.sort(Comparator.comparingDouble(EvidenceArea::ratio));

        List<String> improvements = new ArrayList<>();
        for (EvidenceArea area : areas) {
            if (area.ratio() < IMPROVEMENT_RATIO) {
                improvements.add(area.improvementText);
            }
            if (improvements.size() == 3) {
                break;
            }
        }

        if (improvements.isEmpty()) {
            improvements.add("CV của bạn chưa có điểm cần cải thiện đáng kể theo dữ liệu hiện tại. Bạn vẫn nên bổ sung số liệu hoặc kết quả cụ thể để tăng sức thuyết phục trước khi ứng tuyển.");
        }
        return improvements;
    }

    public static String formatComment(CvMatchResult result) {
        if (result == null || result.getTotalScore() == null) {
            return "Chưa có đủ dữ liệu để đưa ra lời khuyên. Bạn nên kiểm tra và bổ sung thông tin CV trước khi thử lại.";
        }

        EvidenceArea strongest = evidenceAreas(result).stream()
                .max(Comparator.comparingDouble(EvidenceArea::ratio))
                .orElse(null);
        EvidenceArea weakest = evidenceAreas(result).stream()
                .min(Comparator.comparingDouble(EvidenceArea::ratio))
                .orElse(null);

        StringBuilder comment = new StringBuilder();
        if (strongest != null && strongest.ratio() >= STRONG_EVIDENCE_RATIO) {
            comment.append(strongest.commentStrengthText);
        } else {
            comment.append("CV của bạn đã có một số thông tin liên quan đến vị trí, nhưng bằng chứng phù hợp chưa thật sự nổi bật.");
        }

        if (weakest != null && weakest.ratio() < IMPROVEMENT_RATIO) {
            comment.append(' ').append(weakest.commentActionText);
        } else {
            comment.append(" Bạn nên làm rõ vai trò, công nghệ đã sử dụng và kết quả đạt được trong các kinh nghiệm hoặc project tiêu biểu để CV thuyết phục hơn.");
        }
        return comment.toString();
    }

    private static List<EvidenceArea> evidenceAreas(CvMatchResult result) {
        List<EvidenceArea> areas = new ArrayList<>();
        areas.add(new EvidenceArea(score(result == null ? null
                : result.getSkillScore()), TECHNICAL_MAX,
                "CV của bạn thể hiện nền tảng kỹ thuật có liên quan đến yêu cầu của vị trí.",
                "CV chưa cung cấp đủ bằng chứng thực hành cho một số yêu cầu kỹ thuật. Bạn nên bổ sung project liên quan hoặc mô tả rõ vai trò kỹ thuật của mình trong các project hiện có.",
                "CV của bạn có nền tảng kỹ thuật tương đối phù hợp với vị trí.",
                "Bạn nên ưu tiên bổ sung bằng chứng thực hành, nêu rõ công nghệ đã dùng và phần việc do bạn trực tiếp thực hiện trước khi ứng tuyển."));
        areas.add(new EvidenceArea(score(result == null ? null
                : result.getExperienceScore()), EXPERIENCE_MAX,
                "Kinh nghiệm được trình bày trong CV của bạn có mức độ liên quan tích cực với vị trí.",
                "Kinh nghiệm trong CV chưa thể hiện đủ rõ phạm vi công việc và mức độ liên quan trực tiếp. Bạn nên mô tả cụ thể trách nhiệm, thời gian và kết quả đạt được ở từng vai trò.",
                "Kinh nghiệm trong CV của bạn là một nền tảng phù hợp để tiếp cận vị trí này.",
                "Bạn nên làm rõ kinh nghiệm thực tế trong CV và chuẩn bị ví dụ cụ thể về trách nhiệm, cách xử lý công việc và kết quả để trao đổi khi phỏng vấn."));
        areas.add(new EvidenceArea(score(result == null ? null
                : result.getProjectScore()), PROJECT_MAX,
                "Các project trong CV của bạn đã cung cấp bằng chứng thực hành có liên quan đến định hướng của vị trí.",
                "Các project trong CV chưa thể hiện rõ kinh nghiệm thực hành trực tiếp tương ứng với định hướng kỹ thuật của tin tuyển dụng. Bạn nên bổ sung hoặc làm rõ project có liên quan hơn đến yêu cầu chuyên môn của vị trí.",
                "Các project hiện có giúp CV của bạn thể hiện được một phần năng lực thực hành phù hợp.",
                "Bạn nên ưu tiên làm rõ project gần nhất với JD, bao gồm mục tiêu, vai trò cá nhân, công nghệ sử dụng và kết quả đạt được."));
        areas.add(new EvidenceArea(score(result == null ? null
                : result.getEducationScore()), EDUCATION_MAX,
                "Thông tin học vấn trong CV của bạn hỗ trợ tốt cho nền tảng chuyên môn của vị trí.",
                "Thông tin học vấn chưa làm rõ đầy đủ nền tảng chuyên môn liên quan. Bạn nên bổ sung chuyên ngành, môn học, đồ án hoặc thành tích phù hợp nếu có.",
                "Nền tảng học vấn trong CV của bạn có mức độ phù hợp tốt với vị trí.",
                "Bạn nên làm rõ hơn chuyên ngành, đồ án hoặc nội dung học tập có liên quan trực tiếp đến công việc để tăng sức thuyết phục."));
        areas.add(new EvidenceArea(score(result == null ? null
                : result.getLanguageScore()), LANGUAGE_MAX,
                "Khả năng ngôn ngữ được thể hiện trong CV của bạn đáp ứng tốt một phần yêu cầu của vị trí.",
                "CV chưa cung cấp đủ bằng chứng về yêu cầu ngôn ngữ của vị trí. Bạn nên làm rõ trình độ sử dụng thực tế, chứng chỉ hoặc môi trường đã áp dụng nếu có.",
                "Thông tin ngôn ngữ là một điểm hỗ trợ tích cực trong CV của bạn.",
                "Bạn nên bổ sung bằng chứng cụ thể về trình độ hoặc tình huống sử dụng ngôn ngữ trong học tập và công việc nếu có."));
        return areas;
    }

    private static double score(Double value) {
        return value == null ? 0.0 : Math.max(0.0, value);
    }

    private static final class EvidenceArea {

        private final double score;
        private final double maximum;
        private final String strengthText;
        private final String improvementText;
        private final String commentStrengthText;
        private final String commentActionText;

        private EvidenceArea(double score, double maximum,
                String strengthText, String improvementText,
                String commentStrengthText, String commentActionText) {
            this.score = score;
            this.maximum = maximum;
            this.strengthText = strengthText;
            this.improvementText = improvementText;
            this.commentStrengthText = commentStrengthText;
            this.commentActionText = commentActionText;
        }

        private double ratio() {
            return maximum <= 0.0 ? 0.0 : Math.min(1.0, score / maximum);
        }
    }
}
