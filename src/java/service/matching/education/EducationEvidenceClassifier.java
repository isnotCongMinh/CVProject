package service.matching.education;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import enums.EducationClassificationSource;
import enums.EducationCompletionStatus;
import enums.EducationLevel;
import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import model.EducationEvidence;
import service.matching.extraction.GeminiAiCvExtractionClient;

/** Centralized rule-first Education evidence classifier. */
public class EducationEvidenceClassifier {

    public static final double GEMINI_EDUCATION_CONFIDENCE_THRESHOLD = 0.80;

    private static final Logger LOGGER = Logger.getLogger(
            EducationEvidenceClassifier.class.getName());
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Map<EducationLevel, List<String>> LEVEL_ALIASES
            = buildLevelAliases();
    private static final List<String> COMPLETED_ALIASES = List.of(
            "tot nghiep", "da tot nghiep", "da hoan thanh", "graduated",
            "graduation", "completed", "degree awarded", "received degree");
    private static final List<String> IN_PROGRESS_ALIASES = List.of(
            "dang hoc", "dang theo hoc", "hien tai", "present", "current",
            "currently studying", "currently studying for",
            "expected graduation",
            "expected to graduate", "sinh vien", "final year student");
    private static final List<String> UNSTRUCTURED_IN_PROGRESS_ALIASES = List.of(
            "dang hoc", "dang theo hoc", "present", "currently studying",
            "currently studying for", "expected graduation",
            "expected to graduate", "sinh vien", "final year student",
            "second year student", "third year student");
    private static final List<String> NOT_COMPLETED_ALIASES = List.of(
            "chua hoan thanh", "bo hoc", "dropped out", "discontinued",
            "incomplete", "not completed");

    private final EducationClassificationFallback fallback;
    private final Clock clock;

    public EducationEvidenceClassifier() {
        this(new GeminiEducationClassificationFallback(),
                Clock.systemDefaultZone());
    }

    public EducationEvidenceClassifier(
            EducationClassificationFallback fallback) {
        this(fallback, Clock.systemDefaultZone());
    }

    public EducationEvidenceClassifier(EducationClassificationFallback fallback,
            Clock clock) {
        this.fallback = fallback;
        this.clock = clock == null ? Clock.systemDefaultZone() : clock;
    }

    public List<EducationEvidence> classify(List<EducationEvidence> entries) {
        List<EducationEvidence> classified = new ArrayList<>();
        List<EducationEvidence> fallbackEntries = new ArrayList<>();
        List<Integer> fallbackIndexes = new ArrayList<>();
        if (entries == null) {
            return classified;
        }
        for (int i = 0; i < entries.size(); i++) {
            EducationEvidence result = classifyByRule(entries.get(i));
            classified.add(result);
            if (result.getNormalizedLevel() == EducationLevel.NO_EVIDENCE
                    || result.getNormalizedStatus()
                    == EducationCompletionStatus.UNKNOWN) {
                fallbackEntries.add(result);
                fallbackIndexes.add(i);
            }
        }
        if (!fallbackEntries.isEmpty()) {
            applyFallback(classified, fallbackEntries, fallbackIndexes);
        }
        return classified;
    }

    EducationEvidence classifyByRule(EducationEvidence input) {
        EducationEvidence result = new EducationEvidence(input);
        result.setNormalizedLevel(EducationLevel.NO_EVIDENCE);
        result.setNormalizedStatus(EducationCompletionStatus.UNKNOWN);
        result.setClassificationSource(EducationClassificationSource.UNKNOWN);
        result.setLevelSource(EducationClassificationSource.UNKNOWN);
        result.setStatusSource(EducationClassificationSource.UNKNOWN);
        result.setConfidence(0.0);
        result.setMatchedKeyword(null);
        result.setMatchedEvidence(null);
        result.setReason(null);

        String normalized = normalizeText(result.combinedEvidenceText());
        LevelMatch levelMatch = matchLevel(normalized);
        if (levelMatch == null && isHigherEducationYearStudent(normalized)) {
            levelMatch = new LevelMatch(EducationLevel.UNIVERSITY,
                    "higher-education year student");
        }
        if (levelMatch != null) {
            result.setNormalizedLevel(levelMatch.level);
            result.setLevelSource(EducationClassificationSource.RULE);
            result.setMatchedKeyword(levelMatch.alias);
        }
        StatusMatch statusMatch = matchStatus(result, normalized);
        if (statusMatch != null) {
            result.setNormalizedStatus(statusMatch.status);
            result.setStatusSource(EducationClassificationSource.RULE);
        }
        if (result.getLevelSource() == EducationClassificationSource.RULE
                || result.getStatusSource()
                == EducationClassificationSource.RULE) {
            result.setClassificationSource(EducationClassificationSource.RULE);
            result.setConfidence(1.0);
            result.setReason(buildRuleReason(levelMatch, statusMatch));
        }
        return result;
    }

    public static String normalizeText(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.toLowerCase(Locale.ROOT)
                .replace('\u0111', 'd').replace('\u0110', 'd')
                .replace('\u2018', '\'').replace('\u2019', '\'')
                .replace('\u02bc', '\'');
        normalized = Normalizer.normalize(normalized, Normalizer.Form.NFD);
        normalized = DIACRITICS.matcher(normalized).replaceAll("");
        normalized = normalized.replaceAll("\\b([a-z]+)'s\\b", "$1");
        return normalized.replaceAll("[^a-z0-9+]+", " ")
                .replaceAll("\\s+", " ").trim();
    }

    private void applyFallback(List<EducationEvidence> classified,
            List<EducationEvidence> unknownEntries,
            List<Integer> originalIndexes) {
        if (fallback == null) {
            return;
        }
        try {
            String response = fallback.classify(unknownEntries,
                    originalIndexes);
            applyFallbackResponse(classified, response, originalIndexes);
        } catch (Exception | LinkageError exception) {
            LOGGER.log(Level.WARNING,
                    "Education Gemini fallback failed; keeping UNKNOWN: {0}",
                    exception.getMessage());
        }
    }

    private void applyFallbackResponse(List<EducationEvidence> classified,
            String response, List<Integer> allowedIndexes) {
        try {
            String cleaned = GeminiAiCvExtractionClient.cleanJsonOutput(
                    response);
            JsonObject root = JsonParser.parseString(cleaned).getAsJsonObject();
            JsonElement resultsElement = root.get("results");
            if (resultsElement == null || !resultsElement.isJsonArray()) {
                return;
            }
            JsonArray results = resultsElement.getAsJsonArray();
            for (JsonElement element : results) {
                if (element != null && element.isJsonObject()) {
                    applyFallbackItem(classified, element.getAsJsonObject(),
                            allowedIndexes);
                }
            }
        } catch (RuntimeException exception) {
            LOGGER.log(Level.WARNING,
                    "Invalid Education Gemini JSON; keeping UNKNOWN: {0}",
                    exception.getMessage());
        }
    }

    private void applyFallbackItem(List<EducationEvidence> classified,
            JsonObject item, List<Integer> allowedIndexes) {
        Integer entryIndex = integerValue(item, "entryIndex");
        Double confidence = doubleValue(item, "confidence");
        String levelValue = stringValue(item, "level");
        String statusValue = stringValue(item, "status");
        String matchedEvidence = stringValue(item, "matchedEvidence");
        if (entryIndex == null || entryIndex < 0
                || entryIndex >= classified.size()
                || allowedIndexes == null
                || !allowedIndexes.contains(entryIndex)
                || confidence == null || !Double.isFinite(confidence)
                || confidence < 0.0 || confidence > 1.0
                || confidence < GEMINI_EDUCATION_CONFIDENCE_THRESHOLD
                || !isValidLevelValue(levelValue)
                || !isValidStatusValue(statusValue)) {
            return;
        }
        EducationEvidence target = classified.get(entryIndex);
        if (!matchesInputEvidence(target, matchedEvidence)) {
            return;
        }
        EducationLevel level = parseLevel(levelValue);
        EducationCompletionStatus status = parseStatus(statusValue);
        boolean accepted = false;
        if (target.getNormalizedLevel() == EducationLevel.NO_EVIDENCE
                && level != EducationLevel.NO_EVIDENCE) {
            target.setNormalizedLevel(level);
            target.setLevelSource(EducationClassificationSource.GEMINI);
            accepted = true;
        }
        if (target.getNormalizedStatus()
                == EducationCompletionStatus.UNKNOWN
                && status != EducationCompletionStatus.UNKNOWN) {
            target.setNormalizedStatus(status);
            target.setStatusSource(EducationClassificationSource.GEMINI);
            accepted = true;
        }
        if (!accepted) {
            return;
        }
        if (target.getLevelSource() == EducationClassificationSource.RULE
                || target.getStatusSource()
                == EducationClassificationSource.RULE) {
            target.setClassificationSource(EducationClassificationSource.RULE);
            target.setConfidence(1.0);
        } else {
            target.setClassificationSource(
                    EducationClassificationSource.GEMINI);
            target.setConfidence(confidence);
        }
        target.setMatchedEvidence(matchedEvidence.trim());
        String reason = stringValue(item, "reason");
        target.setReason(appendReason(target.getReason(), reason == null
                ? "Gemini classified supplied Education evidence" : reason));
    }

    private LevelMatch matchLevel(String normalized) {
        List<LevelMatch> matches = new ArrayList<>();
        for (Map.Entry<EducationLevel, List<String>> entry
                : LEVEL_ALIASES.entrySet()) {
            for (String alias : entry.getValue()) {
                if (containsAlias(normalized, normalizeText(alias))) {
                    matches.add(new LevelMatch(entry.getKey(), alias));
                }
            }
        }
        return matches.stream()
                .max(Comparator.comparingInt(
                        (LevelMatch match) -> match.level.getRank())
                        .thenComparingInt(match -> match.alias.length()))
                .orElse(null);
    }

    private StatusMatch matchStatus(EducationEvidence evidence,
            String normalizedAll) {
        StatusMatch explicit = matchStatusAliases(
                normalizeText(evidence.getStatusText()), "explicit status",
                true);
        if (explicit != null) {
            return explicit;
        }
        StatusMatch keyword = matchStatusAliases(normalizedAll,
                "education evidence", false);
        if (keyword != null) {
            return keyword;
        }
        if (normalizedAll.matches(
                ".*\\b(?:high school diploma|upper secondary diploma)\\b.*")) {
            return new StatusMatch(EducationCompletionStatus.COMPLETED,
                    "education credential implies completed high school");
        }
        if (isHigherEducationYearStudent(normalizedAll)
                || normalizedAll.matches(".*\\bgrade\\s+(?:9|10|11|12)\\s+student\\b.*")) {
            return new StatusMatch(EducationCompletionStatus.IN_PROGRESS,
                    "education evidence describes a current year student");
        }
        LocalDate endDate = evidence.getEndDate();
        if (endDate != null) {
            return endDate.isAfter(LocalDate.now(clock))
                    ? new StatusMatch(EducationCompletionStatus.IN_PROGRESS,
                            "future end date")
                    : new StatusMatch(EducationCompletionStatus.COMPLETED,
                            "past end date");
        }
        return null;
    }

    private StatusMatch matchStatusAliases(String text, String source,
            boolean structuredStatus) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String alias = firstMatchedAlias(text, NOT_COMPLETED_ALIASES);
        if (alias != null) {
            return new StatusMatch(EducationCompletionStatus.NOT_COMPLETED,
                    source + " matched " + alias);
        }
        alias = firstMatchedAlias(text, COMPLETED_ALIASES);
        if (alias != null) {
            return new StatusMatch(EducationCompletionStatus.COMPLETED,
                    source + " matched " + alias);
        }
        alias = firstMatchedAlias(text, structuredStatus
                ? IN_PROGRESS_ALIASES : UNSTRUCTURED_IN_PROGRESS_ALIASES);
        if (alias != null) {
            return new StatusMatch(EducationCompletionStatus.IN_PROGRESS,
                    source + " matched " + alias);
        }
        return null;
    }

    private String firstMatchedAlias(String text, List<String> aliases) {
        return aliases.stream()
                .sorted(Comparator.comparingInt(String::length).reversed())
                .filter(alias -> containsAlias(text, normalizeText(alias)))
                .findFirst().orElse(null);
    }

    private boolean containsAlias(String text, String alias) {
        return alias != null && !alias.isBlank()
                && (" " + text + " ").contains(" " + alias + " ");
    }

    private boolean isHigherEducationYearStudent(String text) {
        return text != null && text.matches(
                ".*\\b(?:first|second|third|fourth|final|1st|2nd|3rd|4th)"
                + "\\s+year(?:\\s+[a-z0-9+]+){0,6}\\s+student\\b.*");
    }

    private boolean matchesInputEvidence(EducationEvidence evidence,
            String matchedEvidence) {
        String normalizedMatch = normalizeText(matchedEvidence);
        String normalizedInput = normalizeText(evidence == null
                ? null : evidence.combinedEvidenceText());
        return !normalizedMatch.isBlank() && !normalizedInput.isBlank()
                && normalizedInput.contains(normalizedMatch);
    }

    private boolean isValidLevelValue(String value) {
        if (value == null) {
            return false;
        }
        if ("UNKNOWN".equalsIgnoreCase(value.trim())) {
            return true;
        }
        try {
            EducationLevel parsed = EducationLevel.valueOf(
                    value.trim().toUpperCase(Locale.ROOT));
            return parsed != EducationLevel.NO_EVIDENCE;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private boolean isValidStatusValue(String value) {
        if (value == null) {
            return false;
        }
        try {
            EducationCompletionStatus.valueOf(
                    value.trim().toUpperCase(Locale.ROOT));
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private EducationLevel parseLevel(String value) {
        if (value == null || "UNKNOWN".equalsIgnoreCase(value.trim())) {
            return EducationLevel.NO_EVIDENCE;
        }
        return EducationLevel.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    private EducationCompletionStatus parseStatus(String value) {
        return EducationCompletionStatus.valueOf(
                value.trim().toUpperCase(Locale.ROOT));
    }

    private Integer integerValue(JsonObject object, String name) {
        try {
            JsonElement value = object.get(name);
            if (value == null || !value.isJsonPrimitive()) {
                return null;
            }
            String raw = value.getAsString();
            return raw != null && raw.matches("\\d+")
                    ? Integer.valueOf(raw) : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private Double doubleValue(JsonObject object, String name) {
        try {
            JsonElement value = object.get(name);
            return value != null && value.isJsonPrimitive()
                    ? value.getAsDouble() : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private String stringValue(JsonObject object, String name) {
        try {
            JsonElement value = object.get(name);
            return value != null && value.isJsonPrimitive()
                    ? value.getAsString() : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private String buildRuleReason(LevelMatch level, StatusMatch status) {
        List<String> reasons = new ArrayList<>();
        if (level != null) {
            reasons.add("Matched level keyword " + level.alias);
        }
        if (status != null) {
            reasons.add(status.reason);
        }
        return String.join("; ", reasons);
    }

    private String appendReason(String current, String added) {
        if (current == null || current.isBlank()) {
            return added;
        }
        if (added == null || added.isBlank()) {
            return current;
        }
        return current + "; " + added;
    }

    private static Map<EducationLevel, List<String>> buildLevelAliases() {
        EnumMap<EducationLevel, List<String>> aliases
                = new EnumMap<>(EducationLevel.class);
        aliases.put(EducationLevel.HIGH_SCHOOL, List.of(
                "thpt", "trung hoc pho thong", "tot nghiep thpt",
                "tot nghiep lop 12", "high school", "high school diploma",
                "upper secondary school", "secondary education", "grade 12"));
        aliases.put(EducationLevel.COLLEGE, List.of(
                "cao dang", "college", "associate degree", "associate of science",
                "associate of arts", "college diploma", "higher diploma",
                "advanced diploma"));
        aliases.put(EducationLevel.UNIVERSITY, List.of(
                "dai hoc", "university", "cu nhan", "bachelor", "bachelor degree",
                "bachelor of science", "bachelor of arts",
                "bachelor of engineering", "bsc", "b s c", "ba", "beng",
                "btech", "bang ky su", "engineer degree"));
        aliases.put(EducationLevel.POSTGRADUATE, List.of(
                "sau dai hoc", "postgraduate", "thac si", "master", "master degree",
                "master of science", "master of arts", "mba", "msc",
                "tien si", "doctorate", "doctoral", "phd", "ph d"));
        return aliases;
    }

    private record LevelMatch(EducationLevel level, String alias) { }
    private record StatusMatch(EducationCompletionStatus status,
            String reason) { }
}
