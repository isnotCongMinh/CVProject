package utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.CvMatchResult;
import model.RelatedSkillMatch;

public final class AiMatchingDisplayTextFormatter {

    private static final double DIRECT_PROJECT_STRENGTH_RATIO = 0.60;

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

    public static List<String> formatRelatedSkillItems(CvMatchResult result) {
        List<String> items = new ArrayList<>();
        if (result == null || result.getRelatedSkills() == null) {
            return items;
        }
        for (RelatedSkillMatch relation : result.getRelatedSkills()) {
            if (relation == null || trimToNull(relation.getRequiredSkill()) == null
                    || trimToNull(relation.getCandidateSkill()) == null) {
                continue;
            }
            items.add(buildRecruiterRelatedSkillText(relation));
        }
        return items;
    }

    public static String formatStrengths(CvMatchResult result) {
        String text = result == null ? null : result.getStrengths();
        text = replaceWithCount(text, LANGUAGE_MATCH_COUNT,
                "Ứng viên đáp ứng ", " yêu cầu ngôn ngữ của vị trí tuyển dụng.");
        text = replaceWithCount(text, TECHNICAL_DIRECT_MATCH_COUNT,
                "Ứng viên có ", " kỹ năng kỹ thuật phù hợp trực tiếp với yêu cầu công việc.");
        text = normalizeCommon(text);
        text = keepQualifiedProjectStrengths(text, result);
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
        text = appendUnqualifiedProjectAssessments(text, result);
        text = appendCriterionPriorityAssessments(text, result);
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
            return appendRelatedSummary(storedSummary, result);
        }

        return appendRelatedSummary(buildDefaultSummary(result), result);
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

    private static String appendRelatedSummary(String summary,
            CvMatchResult result) {
        List<String> related = formatRelatedSkillItems(result);
        if (related.isEmpty()) {
            return summary;
        }
        return summary + " Ứng viên có kỹ năng nền tảng liên quan, nhưng các kỹ năng yêu cầu tương ứng vẫn chưa được đáp ứng trực tiếp.";
    }

    private static String buildRecruiterRelatedSkillText(
            RelatedSkillMatch relation) {
        String candidateSkill = relation.getCandidateSkill().trim();
        String requiredSkill = relation.getRequiredSkill().trim();
        if (isJavaToJavaScript(candidateSkill, requiredSkill)) {
            return "Java cung cấp nền tảng về tư duy lập trình và các khái niệm phát triển phần mềm có thể hỗ trợ ứng viên tiếp cận JavaScript. "
                    + "Tuy nhiên, Java và JavaScript là hai ngôn ngữ khác nhau, vì vậy yêu cầu JavaScript vẫn chưa được đáp ứng trực tiếp.";
        }

        String foundation = relation.getRelationLevel() == null
                ? "có một số kiến thức nền tảng có thể hỗ trợ ứng viên tiếp cận "
                : switch (relation.getRelationLevel()) {
                    case STRONG -> "có nền tảng gần với yêu cầu và có thể hỗ trợ tốt ứng viên khi tiếp cận ";
                    case MODERATE -> "cung cấp một phần kiến thức nền tảng có thể hỗ trợ ứng viên tiếp cận ";
                    case WEAK -> "cung cấp một số khái niệm nền tảng có thể hỗ trợ ứng viên bước đầu tiếp cận ";
                    case EXACT -> "có nền tảng tương đương với ";
                    case NONE -> "không cung cấp đủ nền tảng để xác định mức liên quan với ";
                };
        return candidateSkill + " " + foundation + requiredSkill + ". "
                + "Tuy nhiên, " + candidateSkill + " và " + requiredSkill
                + " là hai kỹ năng hoặc công nghệ khác nhau, vì vậy yêu cầu "
                + requiredSkill + " vẫn chưa được đáp ứng trực tiếp.";
    }

    private static boolean isJavaToJavaScript(String candidateSkill,
            String requiredSkill) {
        return "java".equalsIgnoreCase(candidateSkill)
                && "javascript".equalsIgnoreCase(requiredSkill);
    }

    private static String keepQualifiedProjectStrengths(String value,
            CvMatchResult result) {
        List<String> strengths = new ArrayList<>();
        for (String item : splitDisplayItems(value)) {
            if (!isProjectEvidence(item)) {
                strengths.add(item);
            } else if (isQualifiedProjectStrength(item, result)) {
                strengths.add(projectSubject(item)
                        + " cung cấp bằng chứng thực hành liên quan trực tiếp đến yêu cầu kỹ thuật của tin tuyển dụng.");
            }
        }
        return String.join("\n", strengths);
    }

    private static String appendUnqualifiedProjectAssessments(String value,
            CvMatchResult result) {
        List<String> weaknesses = splitDisplayItems(value);
        List<String> projectEvidence = projectEvidenceItems(result);
        if (result == null || !result.isProjectActive()) {
            return String.join("\n", weaknesses);
        }
        List<String> missingTechnical = extractTechnicalMissingSkills(result);
        if (!projectEvidence.isEmpty()) {
            weaknesses.removeIf(
                    AiMatchingDisplayTextFormatter::isGenericProjectWeakness);
        }
        for (String evidence : projectEvidence) {
            if (isQualifiedProjectStrength(evidence, result)) {
                continue;
            }
            if (weaknesses.size() == 1
                    && "Không có điểm yếu đáng chú ý."
                            .equals(weaknesses.get(0))) {
                weaknesses.clear();
            }
            String assessment = buildRecruiterProjectAssessment(
                    evidence, missingTechnical);
            if (!weaknesses.contains(assessment)) {
                weaknesses.add(assessment);
            }
        }
        return String.join("\n", weaknesses);
    }

    private static boolean isGenericProjectWeakness(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.contains("các project trong cv")
                && normalized.contains("chưa thể hiện rõ");
    }

    private static List<String> projectEvidenceItems(CvMatchResult result) {
        List<String> projectItems = new ArrayList<>();
        String strengths = normalizeCommon(result == null
                ? null : result.getStrengths());
        for (String item : splitDisplayItems(strengths)) {
            if (isProjectEvidence(item)) {
                projectItems.add(item);
            }
        }
        return projectItems;
    }

    private static boolean isProjectEvidence(String value) {
        String item = trimToNull(value);
        return item != null && (item.startsWith("Project ")
                || item.startsWith("Dự án "));
    }

    private static boolean isQualifiedProjectStrength(String evidence,
            CvMatchResult result) {
        if (result == null || !result.isProjectActive()) {
            return false;
        }
        double projectRatio = result.getProjectRawMatchRatio();
        if (projectRatio < DIRECT_PROJECT_STRENGTH_RATIO
                || !hasDirectProjectEvidence(evidence)) {
            return false;
        }
        return !(isHardwareProject(evidence)
                && hasFrontendRequirement(
                        extractTechnicalMissingSkills(result)));
    }

    private static String appendCriterionPriorityAssessments(String value,
            CvMatchResult result) {
        if (result == null) {
            return value;
        }
        List<String> items = splitDisplayItems(value);
        if (items.size() == 1
                && "Không có điểm yếu đáng chú ý.".equals(items.get(0))) {
            items.clear();
        }
        appendZeroRatioAssessment(items, "Kinh nghiệm",
                result.isExperienceActive(), result.isExperienceImportant(),
                result.getExperienceRawMatchRatio(),
                "CV chưa thể hiện kinh nghiệm làm việc");
        appendZeroRatioAssessment(items, "Kinh nghiệm dự án",
                result.isProjectActive(), result.isProjectImportant(),
                result.getProjectRawMatchRatio(),
                "CV chưa cung cấp bằng chứng dự án đáp ứng yêu cầu");
        appendZeroRatioAssessment(items, "Học vấn",
                result.isEducationActive(), result.isEducationImportant(),
                result.getEducationRawMatchRatio(),
                "CV chưa cung cấp bằng chứng học vấn đáp ứng yêu cầu");
        appendZeroRatioAssessment(items, "Ngoại ngữ",
                result.isLanguageActive(), result.isLanguageImportant(),
                result.getLanguageRawMatchRatio(),
                "CV chưa cung cấp bằng chứng ngoại ngữ đáp ứng yêu cầu");
        return String.join("\n", items);
    }

    private static void appendZeroRatioAssessment(List<String> items,
            String criterionLabel, boolean active, boolean important,
            double rawRatio, String evidenceText) {
        if (!active || rawRatio > 0.0) {
            return;
        }
        String assessment = important
                ? criterionLabel + " là tiêu chí quan trọng. " + evidenceText
                        + ", vì vậy tiêu chí này không nhận điểm."
                : criterionLabel
                        + " không được đánh dấu là tiêu chí quan trọng. "
                        + evidenceText
                        + ", vì vậy hệ thống áp dụng mức điểm nền thay vì loại bỏ toàn bộ điểm của tiêu chí này.";
        if (!items.contains(assessment)) {
            items.add(assessment);
        }
    }

    private static boolean hasDirectProjectEvidence(String evidence) {
        String normalized = evidence.toLowerCase(Locale.ROOT);
        if (containsAny(normalized, "chỉ liên quan gián tiếp",
                "chưa phải", "một phần liên quan",
                "liên quan một phần")) {
            return false;
        }
        return containsAny(normalized, "phù hợp trực tiếp",
                "gần với yêu cầu", "kinh nghiệm frontend",
                "kinh nghiệm javascript", "sử dụng javascript",
                "phát triển frontend");
    }

    private static boolean isHardwareProject(String evidence) {
        String normalized = evidence.toLowerCase(Locale.ROOT);
        return containsAny(normalized, "rfid", "arduino", "ultra sonic",
                "ultrasonic", "servo", "iot", "cảm biến", "sensor",
                "embedded", "esp32", "raspberry", "phần cứng");
    }

    private static String buildRecruiterProjectAssessment(String evidence,
            List<String> missingTechnical) {
        String subject = projectSubject(evidence);
        String missingEvidence = missingRequirementEvidence(missingTechnical);
        if (isHardwareProject(evidence)) {
            return subject
                    + " thể hiện kinh nghiệm triển khai một sản phẩm kỹ thuật và tích hợp phần cứng, nhưng chưa thể hiện rõ "
                    + missingEvidence
                    + " theo yêu cầu của tin tuyển dụng.";
        }
        if (!missingTechnical.isEmpty()) {
            return subject
                    + " thể hiện kinh nghiệm triển khai một sản phẩm kỹ thuật, nhưng chưa thể hiện rõ "
                    + missingEvidence
                    + " theo yêu cầu của tin tuyển dụng.";
        }
        return subject
                + " thể hiện kinh nghiệm triển khai một sản phẩm kỹ thuật, nhưng chưa có đủ bằng chứng để xác định đây là điểm mạnh liên quan trực tiếp đến tin tuyển dụng.";
    }

    private static String projectSubject(String evidence) {
        String value = evidence.startsWith("Project ")
                ? evidence.substring("Project ".length()).trim()
                : evidence.substring("Dự án ".length()).trim();
        int end = firstPositiveIndex(value, ". Nội dung này", " thể hiện",
                " phù hợp", " có liên quan", " cho thấy", " chứng minh",
                " sử dụng", " gần với yêu cầu");
        String name = (end > 0 ? value.substring(0, end) : value)
                .replaceFirst("[.]$", "").trim();
        return name.isEmpty() ? "Dự án trong CV" : "Dự án " + name;
    }

    private static int firstPositiveIndex(String value, String... markers) {
        int first = -1;
        for (String marker : markers) {
            int index = value.indexOf(marker);
            if (index > 0 && (first < 0 || index < first)) {
                first = index;
            }
        }
        return first;
    }

    private static List<String> extractTechnicalMissingSkills(
            CvMatchResult result) {
        List<String> skills = new ArrayList<>();
        String missing = normalizeCommon(result == null
                ? null : result.getMissingSkills());
        String prefix = "Kỹ năng kỹ thuật còn thiếu:";
        for (String line : missing.split("\\R")) {
            String value = line.trim();
            if (!value.startsWith(prefix)) {
                continue;
            }
            for (String skill : value.substring(prefix.length()).split(",")) {
                String item = trimToNull(skill);
                if (item != null) {
                    skills.add(item);
                }
            }
        }
        return skills;
    }

    private static boolean hasFrontendRequirement(List<String> skills) {
        for (String skill : skills) {
            String normalized = skill.toLowerCase(Locale.ROOT);
            if (containsAny(normalized, "javascript", "typescript", "react",
                    "angular", "vue", "html", "css", "frontend")
                    || "js".equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    private static String missingRequirementEvidence(List<String> skills) {
        if (skills.isEmpty()) {
            return "kinh nghiệm trực tiếp với yêu cầu kỹ thuật của vị trí";
        }
        String skillText = joinVietnamese(skills);
        return hasFrontendRequirement(skills)
                ? "kinh nghiệm Frontend hoặc " + skillText
                : "kinh nghiệm trực tiếp với " + skillText;
    }

    private static String joinVietnamese(List<String> values) {
        if (values.size() == 1) {
            return values.get(0);
        }
        return String.join(", ", values.subList(0, values.size() - 1))
                + " và " + values.get(values.size() - 1);
    }

    private static boolean containsAny(String value, String... tokens) {
        for (String token : tokens) {
            if (value.contains(token)) {
                return true;
            }
        }
        return false;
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
