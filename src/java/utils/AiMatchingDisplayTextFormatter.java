package utils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.CvMatchResult;

public final class AiMatchingDisplayTextFormatter {

    private static final Pattern BRACKETED_DEBUG_TEXT = Pattern.compile(
            "\\[[^\\]]*(?:EXTRACTION_SOURCE|GEMINI_API|RULE_BASED|DEBUG|RAW_RESPONSE|JSON)[^\\]]*\\]\\s*",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern DEBUG_TOKEN = Pattern.compile(
            "\\b(?:EXTRACTION_SOURCE|GEMINI_API|RULE_BASED|DEBUG|RAW_RESPONSE|JSON)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern LANGUAGE_MATCH_COUNT = Pattern.compile(
            "Candidate has\\s+(\\d+)\\s+required language skill match(?:\\(es\\)|es)?\\.",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern LANGUAGE_MISSING_COUNT = Pattern.compile(
            "Candidate is missing\\s+(\\d+)\\s+required language skill(?:\\(s\\)|s)?\\.",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern TECHNICAL_DIRECT_MATCH_COUNT = Pattern.compile(
            "Ứng viên có\\s+(\\d+)\\s+kỹ năng trùng trực tiếp với yêu cầu công việc\\.",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern TECHNICAL_MISSING_COUNT = Pattern.compile(
            "Ứng viên còn thiếu\\s+(\\d+)\\s+kỹ năng theo yêu cầu công việc\\.",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private AiMatchingDisplayTextFormatter() {
    }

    public static String formatMatchedSkills(CvMatchResult result) {
        String text = normalizeCommon(result == null
                ? null : result.getMatchedSkills());
        text = replaceEmptyLine(text,
                "Kỹ năng kỹ thuật phù hợp:",
                "Kỹ năng kỹ thuật phù hợp: Chưa phát hiện kỹ năng kỹ thuật phù hợp.");
        text = replaceEmptyLine(text,
                "Ngôn ngữ phù hợp:",
                "Ngôn ngữ phù hợp: Chưa phát hiện ngôn ngữ phù hợp.");
        return blankToDefault(text, "Chưa phát hiện kỹ năng phù hợp.");
    }

    public static String formatMissingSkills(CvMatchResult result) {
        String text = normalizeCommon(result == null
                ? null : result.getMissingSkills());
        text = replaceEmptyLine(text,
                "Kỹ năng kỹ thuật còn thiếu:",
                "Kỹ năng kỹ thuật còn thiếu: Không phát hiện kỹ năng kỹ thuật còn thiếu.");
        text = replaceEmptyLine(text,
                "Ngôn ngữ còn thiếu:",
                "Ngôn ngữ còn thiếu: Không phát hiện ngôn ngữ còn thiếu.");
        return blankToDefault(text, "Không phát hiện kỹ năng còn thiếu.");
    }

    public static String formatStrengths(CvMatchResult result) {
        String text = result == null ? null : result.getStrengths();
        text = replaceWithCount(text, LANGUAGE_MATCH_COUNT,
                "Ứng viên đáp ứng ", " yêu cầu ngôn ngữ của vị trí tuyển dụng.");
        text = replaceWithCount(text, TECHNICAL_DIRECT_MATCH_COUNT,
                "Ứng viên có ", " kỹ năng kỹ thuật phù hợp trực tiếp với yêu cầu công việc.");
        text = normalizeCommon(text);
        text = text.replace(
                "Chưa ghi nhận điểm mạnh nổi bật từ dữ liệu CV hiện có.",
                "Chưa có điểm mạnh nổi bật.");
        return blankToDefault(normalizeCommon(text), "Chưa có điểm mạnh nổi bật.");
    }

    public static String formatWeaknesses(CvMatchResult result) {
        String text = result == null ? null : result.getWeaknesses();
        text = replaceWithCount(text, LANGUAGE_MISSING_COUNT,
                "Ứng viên còn thiếu ", " yêu cầu ngôn ngữ so với yêu cầu tuyển dụng.");
        text = replaceWithCount(text, TECHNICAL_MISSING_COUNT,
                "Ứng viên còn thiếu ", " kỹ năng kỹ thuật so với yêu cầu tuyển dụng.");
        text = normalizeCommon(text);
        text = text.replace(
                "Candidate has no required language skill match.",
                "Ứng viên chưa đáp ứng yêu cầu ngôn ngữ của vị trí tuyển dụng.");
        text = text.replace(
                "Chưa ghi nhận điểm yếu đáng kể theo các tiêu chí rule-based.",
                "Không có điểm yếu đáng chú ý.");
        return blankToDefault(normalizeCommon(text), "Không có điểm yếu đáng chú ý.");
    }

    public static List<String> formatStrengthItems(CvMatchResult result) {
        return splitDisplayItems(formatStrengths(result));
    }

    public static List<String> formatWeaknessItems(CvMatchResult result) {
        return splitDisplayItems(formatWeaknesses(result));
    }

    public static String formatSummary(CvMatchResult result) {
        if (result == null || result.getTotalScore() == null) {
            return "Không có nhận xét bổ sung.";
        }

        String storedSummary = normalizeCommon(result.getAiSummary());
        if (trimToNull(storedSummary) != null) {
            return storedSummary;
        }

        return buildDefaultSummary(result);
    }

    public static String formatOverview(CvMatchResult result) {
        if (result == null || result.getTotalScore() == null) {
            return "Chưa có dữ liệu đánh giá phù hợp.";
        }

        return overviewLabel(result.getTotalScore());
    }

    private static String buildDefaultSummary(CvMatchResult result) {
        double score = result.getTotalScore();
        String level;
        String detail;
        if (score >= 80.0) {
            level = "phù hợp cao";
            detail = "Các kỹ năng, kinh nghiệm, dự án và ngôn ngữ có độ liên quan tốt với yêu cầu tuyển dụng.";
        } else if (score >= 65.0) {
            level = "phù hợp khá";
            detail = "Nhiều tiêu chí chính đáp ứng yêu cầu tuyển dụng, nhưng vẫn nên đối chiếu thêm với nội dung CV chi tiết.";
        } else if (score >= 50.0) {
            level = "có thể cân nhắc";
            detail = "Một số tiêu chí đã phù hợp, một số điểm còn cần được kiểm tra kỹ hơn trong quá trình sàng lọc.";
        } else {
            level = "phù hợp thấp";
            detail = "CV hiện chưa thể hiện đủ nhiều điểm phù hợp với yêu cầu tuyển dụng.";
        }

        return "Ứng viên có mức độ " + level + " với vị trí này. "
                + detail
                + " Nhà tuyển dụng nên tiếp tục xem xét CV chi tiết trước khi đưa ra quyết định.";
    }

    private static String overviewLabel(double score) {
        if (score < 50.0) {
            return "Phù hợp thấp - Cần xem xét kĩ lưỡng";
        }
        if (score <= 75.0) {
            return "Phù hợp trung bình - Có thể xem xét";
        }
        return "Phù hợp cao - Ưu tiên xem xét";
    }

    private static String normalizeCommon(String value) {
        String text = trimToNull(value);
        if (text == null) {
            return "";
        }

        text = BRACKETED_DEBUG_TEXT.matcher(text).replaceAll("");
        text = text.replace("Technical matched skills:",
                "Kỹ năng kỹ thuật phù hợp:");
        text = text.replace("Language matched skills:",
                "Ngôn ngữ phù hợp:");
        text = text.replace("Technical missing skills:",
                "Kỹ năng kỹ thuật còn thiếu:");
        text = text.replace("Language missing skills:",
                "Ngôn ngữ còn thiếu:");
        text = text.replace("required language skill match(es)",
                "yêu cầu ngôn ngữ phù hợp");
        text = text.replace("required language skill(s)",
                "yêu cầu ngôn ngữ");
        text = text.replace("technical skills", "các kỹ năng kỹ thuật");
        text = text.replace("technical skill", "kỹ năng kỹ thuật");
        text = text.replace("Technical skills", "Các kỹ năng kỹ thuật");
        text = text.replace("Technical skill", "Kỹ năng kỹ thuật");
        text = text.replace("software development", "phát triển phần mềm");
        text = text.replace("Software development", "Phát triển phần mềm");
        text = text.replace("recruiter", "nhà tuyển dụng");
        text = text.replace("Recruiter", "Nhà tuyển dụng");
        text = text.replace("Gemini API", "");
        text = text.replace("Gemini", "");
        text = text.replace("rule-based", "");
        text = text.replace("Rule-based", "");
        text = DEBUG_TOKEN.matcher(text).replaceAll("");

        return text
                .replaceAll("\\[\\s*\\]", "")
                .replaceAll("\\(\\s*\\)", "")
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .replaceAll("[ \\t]{2,}", " ")
                .replaceAll(" +([.,:])", "$1")
                .trim();
    }

    private static String replaceWithCount(String value, Pattern pattern,
            String prefix, String suffix) {
        Matcher matcher = pattern.matcher(value == null ? "" : value);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(buffer,
                    Matcher.quoteReplacement(prefix + matcher.group(1) + suffix));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String replaceEmptyLine(String value, String label,
            String replacement) {
        String text = value == null ? "" : value;
        return text.replaceAll("(?m)^\\Q" + label + "\\E\\s*$",
                Matcher.quoteReplacement(replacement));
    }

    private static List<String> splitDisplayItems(String value) {
        List<String> items = new ArrayList<>();
        String text = trimToNull(value);
        if (text == null) {
            return items;
        }
        for (String line : text.split("\\r?\\n")) {
            String item = trimToNull(line);
            if (item == null) {
                continue;
            }
            item = item.replaceFirst("^[-•]\\s*", "").trim();
            if (!item.isEmpty()) {
                items.add(item);
            }
        }
        if (items.isEmpty()) {
            items.add(text);
        }
        return items;
    }

    private static String blankToDefault(String value, String defaultText) {
        String text = trimToNull(value);
        return text == null ? defaultText : text;
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
