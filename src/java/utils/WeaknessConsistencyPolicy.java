package utils;

import enums.MatchingCriterion;
import enums.SkillRelationLevel;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.CriterionScore;
import model.CvMatchResult;
import model.RelatedSkillMatch;

/**
 * Enforces display-only consistency rules for AI matching weaknesses.
 * Scoring values are read from the result and are never recalculated here.
 */
public final class WeaknessConsistencyPolicy {

    public static final String NO_NOTABLE_WEAKNESS
            = "Không có điểm yếu đáng chú ý.";

    private static final double LOW_CRITERION_RATIO = 0.60;
    private static final double LOW_TOTAL_SCORE = 60.0;
    private static final double IMPORTANT_GAP_PRIORITY_MULTIPLIER = 1.25;

    private static final int EXISTING_ASSESSMENT_PRIORITY = 10;
    private static final int FALLBACK_ASSESSMENT_PRIORITY = 70;
    private static final int LIGHT_ASSESSMENT_PRIORITY = 80;
    private static final int IMPORTANT_ASSESSMENT_PRIORITY = 90;
    private static final int MISSING_ASSESSMENT_PRIORITY = 100;

    private static final Set<String> EMPTY_WEAKNESS_MESSAGES = Set.of(
            NO_NOTABLE_WEAKNESS,
            "Chưa ghi nhận khoảng thiếu đáng kể từ dữ liệu CV hiện có.",
            "Chưa ghi nhận điểm yếu đáng kể theo các tiêu chí rule-based.");

    private WeaknessConsistencyPolicy() {
    }

    /**
     * Groups assessments by criterion/reason, keeps one consolidated item per
     * criterion and adds every mandatory weakness implied by the result.
     *
     * @param result shared matching result
     * @param weaknessText existing generated or formatted weakness text
     * @return a newline-separated, internally consistent weakness value
     */
    public static String enforce(CvMatchResult result, String weaknessText) {
        Map<WeaknessKey, Assessment> assessments = new LinkedHashMap<>();
        for (String item : splitItems(weaknessText)) {
            if (!EMPTY_WEAKNESS_MESSAGES.contains(item)) {
                addAssessment(assessments, classifyExisting(item));
            }
        }
        for (Assessment assessment : buildRequiredAssessments(result)) {
            addAssessment(assessments, assessment);
        }
        if (assessments.isEmpty() && isLowTotal(result)) {
            addAssessment(assessments, buildFallbackAssessment(result));
        }

        List<String> items = renderGroupedAssessments(assessments);
        return items.isEmpty()
                ? NO_NOTABLE_WEAKNESS : String.join("\n", items);
    }

    /**
     * Returns assessments required by missing skills, low active criteria and
     * low-total fallback. Candidate Preview uses the same invariant list before
     * appending candidate-facing guidance.
     *
     * @param result shared matching result
     * @return ordered mandatory assessment items
     */
    public static List<String> requiredAssessmentItems(CvMatchResult result) {
        Map<WeaknessKey, Assessment> assessments = new LinkedHashMap<>();
        for (Assessment assessment : buildRequiredAssessments(result)) {
            addAssessment(assessments, assessment);
        }
        if (assessments.isEmpty() && isLowTotal(result)) {
            addAssessment(assessments, buildFallbackAssessment(result));
        }
        return renderGroupedAssessments(assessments);
    }

    private static List<Assessment> buildRequiredAssessments(
            CvMatchResult result) {
        List<Assessment> assessments = new ArrayList<>();
        if (result == null) {
            return assessments;
        }

        MissingSkills missing = parseMissingSkills(result.getMissingSkills());
        boolean technicalLowCovered = false;
        boolean languageLowCovered = false;

        if (!missing.technical.isEmpty()) {
            CriterionScore technical = result.getCriterionScore(
                    MatchingCriterion.TECHNICAL);
            boolean low = isActive(technical)
                    && isSignificantlyLow(technical);
            assessments.add(new Assessment(MatchingCriterion.TECHNICAL,
                    WeaknessReason.MISSING_EVIDENCE,
                    buildTechnicalMissingAssessment(result,
                            missing.technical, technical, low),
                    MISSING_ASSESSMENT_PRIORITY));
            technicalLowCovered = low;
        }
        if (!missing.language.isEmpty()) {
            CriterionScore language = result.getCriterionScore(
                    MatchingCriterion.LANGUAGE);
            boolean low = isActive(language)
                    && isSignificantlyLow(language);
            assessments.add(new Assessment(MatchingCriterion.LANGUAGE,
                    WeaknessReason.MISSING_EVIDENCE,
                    buildLanguageMissingAssessment(
                            missing.language, language, low),
                    MISSING_ASSESSMENT_PRIORITY));
            languageLowCovered = low;
        }
        if (missing.hasUnclassifiedValue) {
            assessments.add(new Assessment(null,
                    WeaknessReason.MISSING_EVIDENCE,
                    "CV chưa chứng minh trực tiếp một số kỹ năng bắt buộc "
                    + "theo yêu cầu của JD; cần xác minh thêm khi phỏng vấn.",
                    MISSING_ASSESSMENT_PRIORITY));
        }

        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            CriterionScore score = result.getCriterionScore(criterion);
            if (!isActive(score) || !isSignificantlyLow(score)) {
                continue;
            }
            if ((criterion == MatchingCriterion.TECHNICAL
                    && technicalLowCovered)
                    || (criterion == MatchingCriterion.LANGUAGE
                    && languageLowCovered)) {
                continue;
            }
            boolean importantLow = isImportantLow(score);
            assessments.add(new Assessment(criterion,
                    WeaknessReason.LOW_RATIO,
                    buildCriterionAssessment(criterion, importantLow),
                    importantLow ? IMPORTANT_ASSESSMENT_PRIORITY
                            : LIGHT_ASSESSMENT_PRIORITY));
        }
        return assessments;
    }

    private static Assessment classifyExisting(String text) {
        MatchingCriterion criterion = classifyCriterion(text);
        String sanitized = sanitizeExistingAssessment(text, criterion);
        if (sanitized == null) {
            return null;
        }
        WeaknessReason reason = classifyReason(sanitized);
        int priority = criterion == MatchingCriterion.EDUCATION
                && reason == WeaknessReason.LOW_RATIO
                        ? MISSING_ASSESSMENT_PRIORITY + 1
                        : EXISTING_ASSESSMENT_PRIORITY;
        return new Assessment(criterion, reason, sanitized,
                priority);
    }

    private static String sanitizeExistingAssessment(String text,
            MatchingCriterion criterion) {
        String sanitized = clean(text);
        if (sanitized == null) {
            return null;
        }
        if (criterion != null) {
            sanitized = sanitized.replace(
                    buildCriterionAssessment(criterion, true), "");
            sanitized = sanitized.replace(
                    buildCriterionAssessment(criterion, false), "");
        }
        sanitized = sanitized.replace(
                "Đây là tiêu chí Important nên cần được ưu tiên xác minh.",
                "");
        return deduplicateSentenceFragments(sanitized);
    }

    private static MatchingCriterion classifyCriterion(String text) {
        String normalized = text.toLowerCase(Locale.ROOT);
        if (containsAny(normalized, "project", "dự án")) {
            return MatchingCriterion.PROJECT;
        }
        if (containsAny(normalized, "ngoại ngữ", "ngôn ngữ")) {
            return MatchingCriterion.LANGUAGE;
        }
        if (normalized.contains("education")) {
            return MatchingCriterion.EDUCATION;
        }
        if (containsAny(normalized, "học vấn", "chuyên ngành")) {
            return MatchingCriterion.EDUCATION;
        }
        if (containsAny(normalized, "kinh nghiệm", "trách nhiệm")) {
            return MatchingCriterion.EXPERIENCE;
        }
        if (containsAny(normalized, "kỹ năng kỹ thuật", "yêu cầu kỹ thuật",
                "công nghệ")) {
            return MatchingCriterion.TECHNICAL;
        }
        return null;
    }

    private static WeaknessReason classifyReason(String text) {
        String normalized = text.toLowerCase(Locale.ROOT);
        if (normalized.contains("ty le dap ung con thap")) {
            return WeaknessReason.LOW_RATIO;
        }
        if (normalized.contains("education")
                && normalized.contains("t\u1ef7 l\u1ec7 \u0111\u00e1p \u1ee9ng c\u00f2n th\u1ea5p")) {
            return WeaknessReason.LOW_RATIO;
        }
        if (containsAny(normalized, "năm kinh nghiệm", "chênh lệch")) {
            return WeaknessReason.REQUIREMENT_GAP;
        }
        if (containsAny(normalized, "chưa chứng minh", "chưa có",
                "chưa cung cấp", "chưa thể hiện", "còn thiếu")) {
            return WeaknessReason.MISSING_EVIDENCE;
        }
        if (containsAny(normalized, "mức thấp", "liên quan thấp",
                "tỷ lệ thấp", "đáp ứng")) {
            return WeaknessReason.LOW_RATIO;
        }
        return WeaknessReason.GENERAL;
    }

    private static void addAssessment(
            Map<WeaknessKey, Assessment> assessments,
            Assessment assessment) {
        if (assessment == null || clean(assessment.text) == null) {
            return;
        }
        String generalDiscriminator = assessment.criterion == null
                && assessment.reason == WeaknessReason.GENERAL
                        ? assessment.text : "";
        WeaknessKey key = new WeaknessKey(assessment.criterion,
                assessment.reason, generalDiscriminator);
        Assessment existing = assessments.get(key);
        if (existing == null || assessment.priority > existing.priority) {
            assessments.put(key, assessment);
        }
    }

    private static List<String> renderGroupedAssessments(
            Map<WeaknessKey, Assessment> assessments) {
        Map<MatchingCriterion, LinkedHashSet<String>> criterionItems
                = new EnumMap<>(MatchingCriterion.class);
        LinkedHashSet<String> generalItems = new LinkedHashSet<>();
        for (Assessment assessment : assessments.values()) {
            if (assessment.criterion == null) {
                generalItems.add(deduplicateSentenceFragments(
                        assessment.text));
            } else {
                criterionItems.computeIfAbsent(assessment.criterion,
                        ignored -> new LinkedHashSet<>())
                        .add(deduplicateSentenceFragments(assessment.text));
            }
        }

        List<String> result = new ArrayList<>(generalItems);
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            Set<String> parts = criterionItems.get(criterion);
            if (parts != null && !parts.isEmpty()) {
                result.add(deduplicateSentenceFragments(
                        String.join(" ", parts)));
            }
        }
        return result;
    }

    private static String deduplicateSentenceFragments(String value) {
        String text = clean(value);
        if (text == null) {
            return null;
        }
        LinkedHashMap<String, String> unique = new LinkedHashMap<>();
        for (String fragment : text.split("(?<=[.!?;])\\s+")) {
            String display = clean(fragment);
            if (display == null) {
                continue;
            }
            String key = display.toLowerCase(Locale.ROOT)
                    .replaceAll("\\s+", " ").trim();
            unique.putIfAbsent(key, display);
        }
        return String.join(" ", unique.values())
                .replaceAll("\\s{2,}", " ").trim();
    }

    private static String buildTechnicalMissingAssessment(CvMatchResult result,
            List<String> missingSkills, CriterionScore technical,
            boolean technicalLow) {
        StringBuilder assessment = new StringBuilder(
                "CV chưa chứng minh trực tiếp ");
        if (missingSkills.size() == 1) {
            assessment.append("kỹ năng bắt buộc ")
                    .append(missingSkills.get(0));
        } else {
            assessment.append("các kỹ năng bắt buộc: ")
                    .append(joinVietnamese(missingSkills));
        }
        assessment.append(" theo yêu cầu của JD.");

        if (hasOnlyWeakRelatedEvidence(result, missingSkills)) {
            assessment.append(" Bằng chứng kỹ thuật liên quan hiện chỉ ở mức yếu.");
        }
        appendSeverity(assessment, MatchingCriterion.TECHNICAL,
                technical, technicalLow);
        assessment.append(" Cần xác minh thêm qua phỏng vấn kỹ thuật.");
        return assessment.toString();
    }

    private static String buildLanguageMissingAssessment(
            List<String> missingSkills, CriterionScore language,
            boolean languageLow) {
        StringBuilder assessment = new StringBuilder(
                "CV chưa chứng minh trực tiếp yêu cầu ngoại ngữ bắt buộc");
        if (!missingSkills.isEmpty()) {
            assessment.append(": ").append(joinVietnamese(missingSkills));
        }
        assessment.append(".");
        appendSeverity(assessment, MatchingCriterion.LANGUAGE,
                language, languageLow);
        return assessment.toString();
    }

    private static void appendSeverity(StringBuilder assessment,
            MatchingCriterion criterion, CriterionScore score, boolean low) {
        if (!low || score == null) {
            return;
        }
        assessment.append(' ').append(buildCriterionAssessment(
                criterion, isImportantLow(score)));
    }

    private static String buildCriterionAssessment(MatchingCriterion criterion,
            boolean importantLow) {
        String label = criterionLabel(criterion);
        if (importantLow) {
            return label + " là tiêu chí quan trọng nhưng mới đáp ứng dưới 60% "
                    + "so với yêu cầu của JD; đây là điểm yếu ưu tiên cao.";
        }
        return label + " có tỷ lệ đáp ứng còn thấp, nhưng không phải tiêu chí "
                + "Important; đây là điểm yếu nhẹ cần được làm rõ thêm.";
    }

    private static Assessment buildFallbackAssessment(CvMatchResult result) {
        MatchingCriterion criterion = selectFallbackCriterion(result);
        if (criterion == null) {
            return new Assessment(null, WeaknessReason.SCORE_GAP,
                    "Tổng điểm phù hợp đang ở mức thấp; CV còn khoảng cách "
                    + "đáng kể so với yêu cầu của JD.",
                    FALLBACK_ASSESSMENT_PRIORITY);
        }
        CriterionScore score = result.getCriterionScore(criterion);
        String severity = score != null && score.isImportant()
                ? " Đây là tiêu chí Important nên cần được ưu tiên xác minh."
                : "";
        return new Assessment(criterion, WeaknessReason.SCORE_GAP,
                "CV còn khoảng cách đáng kể ở tiêu chí "
                + criterionLabel(criterion)
                + " so với yêu cầu của JD do đây là tiêu chí gây mất điểm "
                + "nhiều nhất." + severity,
                FALLBACK_ASSESSMENT_PRIORITY);
    }

    /** Package-private for deterministic fallback regression tests. */
    static MatchingCriterion selectFallbackCriterion(CvMatchResult result) {
        if (result == null) {
            return null;
        }
        MatchingCriterion selected = null;
        double largestPriorityGap = Double.NEGATIVE_INFINITY;
        for (MatchingCriterion criterion : MatchingCriterion.values()) {
            CriterionScore score = result.getCriterionScore(criterion);
            if (!isActive(score) || score.getEffectiveWeight() <= 0.0) {
                continue;
            }
            double scoreGap = score.getEffectiveWeight()
                    * (1.0 - score.getAdjustedMatchRatio());
            double priorityGap = score.isImportant()
                    ? scoreGap * IMPORTANT_GAP_PRIORITY_MULTIPLIER : scoreGap;
            if (priorityGap > largestPriorityGap) {
                selected = criterion;
                largestPriorityGap = priorityGap;
            }
        }
        return selected;
    }

    private static boolean hasOnlyWeakRelatedEvidence(CvMatchResult result,
            List<String> missingSkills) {
        if (result == null || result.getRelatedSkills() == null) {
            return false;
        }
        Set<String> required = new LinkedHashSet<>();
        for (String skill : missingSkills) {
            required.add(skill.toLowerCase(Locale.ROOT));
        }
        boolean found = false;
        for (RelatedSkillMatch relation : result.getRelatedSkills()) {
            if (relation == null || relation.getRelationLevel() == null
                    || clean(relation.getRequiredSkill()) == null
                    || !required.contains(relation.getRequiredSkill().trim()
                            .toLowerCase(Locale.ROOT))) {
                continue;
            }
            found = true;
            if (relation.getRelationLevel() != SkillRelationLevel.WEAK
                    && relation.getRelationLevel() != SkillRelationLevel.NONE) {
                return false;
            }
        }
        return found;
    }

    private static boolean isSignificantlyLow(CriterionScore score) {
        return score.getRawMatchRatio() < LOW_CRITERION_RATIO
                || score.getAdjustedMatchRatio() < LOW_CRITERION_RATIO;
    }

    private static boolean isImportantLow(CriterionScore score) {
        return score != null && score.isImportant()
                && score.getAdjustedMatchRatio() < LOW_CRITERION_RATIO;
    }

    private static boolean isActive(CriterionScore score) {
        return score != null && score.isActive();
    }

    private static boolean isLowTotal(CvMatchResult result) {
        return result != null && result.getTotalScore() != null
                && result.getTotalScore() < LOW_TOTAL_SCORE;
    }

    private static String criterionLabel(MatchingCriterion criterion) {
        return switch (criterion) {
            case TECHNICAL -> "Kỹ năng kỹ thuật";
            case EXPERIENCE -> "Kinh nghiệm";
            case PROJECT -> "Kinh nghiệm dự án";
            case EDUCATION -> "Học vấn";
            case LANGUAGE -> "Ngoại ngữ";
        };
    }

    private static MissingSkills parseMissingSkills(String value) {
        MissingSkills missing = new MissingSkills();
        String text = clean(value);
        if (text == null) {
            return missing;
        }
        for (String line : text.split("\\R")) {
            String item = clean(line);
            if (item == null) {
                continue;
            }
            if (addPrefixedSkills(item, "Technical missing skills:",
                    missing.technical)
                    || addPrefixedSkills(item,
                            "Kỹ năng kỹ thuật còn thiếu:",
                            missing.technical)
                    || addPrefixedSkills(item, "Language missing skills:",
                            missing.language)
                    || addPrefixedSkills(item, "Ngôn ngữ còn thiếu:",
                            missing.language)) {
                continue;
            }
            if (!isNoMissingMessage(item)) {
                missing.hasUnclassifiedValue = true;
            }
        }
        return missing;
    }

    private static boolean addPrefixedSkills(String line, String prefix,
            List<String> destination) {
        if (!line.regionMatches(true, 0, prefix, 0, prefix.length())) {
            return false;
        }
        String content = clean(line.substring(prefix.length()));
        if (content == null || isNoMissingMessage(content)) {
            return true;
        }
        for (String value : content.split(",")) {
            String skill = clean(value);
            if (skill != null && !destination.contains(skill)) {
                destination.add(skill);
            }
        }
        return true;
    }

    private static boolean isNoMissingMessage(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.contains("không phát hiện")
                || normalized.contains("không có kỹ năng")
                || normalized.contains("no missing skill");
    }

    private static List<String> splitItems(String value) {
        List<String> items = new ArrayList<>();
        String text = clean(value);
        if (text == null) {
            return items;
        }
        for (String line : text.split("\\R")) {
            String item = clean(line);
            if (item != null) {
                item = item.replaceFirst("^[-•]\\s*", "").trim();
                if (!item.isEmpty()) {
                    items.add(item);
                }
            }
        }
        return items;
    }

    private static boolean containsAny(String value, String... tokens) {
        for (String token : tokens) {
            if (value.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private static String joinVietnamese(List<String> values) {
        if (values.size() == 1) {
            return values.get(0);
        }
        return String.join(", ", values.subList(0, values.size() - 1))
                + " và " + values.get(values.size() - 1);
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private enum WeaknessReason {
        MISSING_EVIDENCE,
        REQUIREMENT_GAP,
        LOW_RATIO,
        SCORE_GAP,
        GENERAL
    }

    private record WeaknessKey(MatchingCriterion criterion,
            WeaknessReason reason, String discriminator) {
    }

    private record Assessment(MatchingCriterion criterion,
            WeaknessReason reason, String text, int priority) {
    }

    private static final class MissingSkills {

        private final List<String> technical = new ArrayList<>();
        private final List<String> language = new ArrayList<>();
        private boolean hasUnclassifiedValue;
    }
}
