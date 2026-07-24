package service.matching.language;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import model.LanguageData;

/** Immutable evidence/result snapshot consumed by score and explanations. */
public final class LanguageMatchResult {

    private final double rawRatio;
    private final List<String> matchedRequirements;
    private final List<String> missingRequirements;
    private final List<LanguageData> matchedEvidence;
    private final boolean active;

    LanguageMatchResult(double rawRatio, List<String> matchedRequirements,
            List<String> missingRequirements,
            List<LanguageData> matchedEvidence, boolean active) {
        this.rawRatio = clamp(rawRatio);
        this.matchedRequirements = copy(matchedRequirements);
        this.missingRequirements = copy(missingRequirements);
        this.matchedEvidence = matchedEvidence == null
                ? new ArrayList<>() : new ArrayList<>(matchedEvidence);
        this.active = active;
    }

    public static LanguageMatchResult inactive() {
        return new LanguageMatchResult(0.0, List.of(), List.of(),
                List.of(), false);
    }

    public double getRawRatio() { return rawRatio; }
    public List<String> getMatchedRequirements() {
        return copy(matchedRequirements);
    }
    public List<String> getMissingRequirements() {
        return copy(missingRequirements);
    }
    public List<LanguageData> getMatchedEvidence() {
        return new ArrayList<>(matchedEvidence);
    }
    public boolean isActive() { return active; }
    public boolean hasLanguageEvidence() {
        return !matchedEvidence.isEmpty();
    }
    public boolean isFullyMatched() {
        return active && missingRequirements.isEmpty();
    }

    public String formatExplanation() {
        if (!active || matchedEvidence.isEmpty()) {
            return "";
        }
        String candidate = formatEvidence(matchedEvidence.get(0));
        String requirement = matchedRequirements.isEmpty()
                ? null : formatRequirement(matchedRequirements.get(0));
        if (candidate == null || requirement == null) {
            return "Ứng viên đáp ứng yêu cầu ngoại ngữ của JD.";
        }
        String subject = clean(matchedEvidence.get(0).getCertificateType())
                == null ? "Khả năng " : "Chứng chỉ ";
        return subject + candidate + " đáp ứng yêu cầu "
                + requirement + " của JD.";
    }

    private String formatRequirement(String value) {
        List<LanguageData> parsed = new LanguageEvidenceNormalizer()
                .normalizeText(value, "Yêu cầu công việc");
        return parsed.isEmpty() ? clean(value) : formatEvidence(parsed.get(0));
    }

    private String formatEvidence(LanguageData value) {
        if (value == null) {
            return null;
        }
        String certificate = canonicalCertificate(value.getCertificateType());
        String score = value.getNumericScore() == null
                ? clean(value.getLevel())
                : formatScore(value.getNumericScore(), certificate);
        if (certificate != null) {
            return score == null ? certificate : certificate + " " + score;
        }
        String language = clean(value.getLanguage());
        if (language == null) {
            return score;
        }
        String vietnameseLanguage = switch (language.toLowerCase(Locale.ROOT)) {
            case "english" -> "tiếng Anh";
            case "japanese" -> "tiếng Nhật";
            default -> language;
        };
        return score == null ? vietnameseLanguage
                : vietnameseLanguage + " " + score;
    }

    private String canonicalCertificate(String value) {
        String certificate = clean(value);
        if (certificate == null) {
            return null;
        }
        return switch (certificate.toUpperCase(Locale.ROOT)) {
            case "IELTS" -> "IELTS";
            case "TOEIC" -> "TOEIC";
            case "TOEFL" -> "TOEFL";
            case "JLPT" -> "JLPT";
            case "CEFR" -> "CEFR";
            default -> certificate;
        };
    }

    private String formatScore(double value, String certificate) {
        if ("IELTS".equals(certificate)) {
            return String.format(Locale.ROOT, "%.1f", value);
        }
        if (Math.abs(value - Math.rint(value)) < 0.0001) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static List<String> copy(List<String> values) {
        return values == null ? new ArrayList<>() : new ArrayList<>(values);
    }

    private static double clamp(double value) {
        return Double.isFinite(value)
                ? Math.max(0.0, Math.min(1.0, value)) : 0.0;
    }
}
