package service.matching.language;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.LanguageData;

/**
 * Extracts and canonicalizes language evidence from any CV section.
 * Certificate frameworks are compared only within the same framework; this
 * class deliberately contains no IELTS/TOEIC/TOEFL/CEFR conversion table.
 */
public final class LanguageEvidenceNormalizer {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern IELTS = Pattern.compile(
            "(?i)\\bIELTS(?:\\s*(?:band\\s*)?[:=\\-]?\\s*\\(?\\s*"
            + "(\\d(?:\\.\\d)?)\\s*\\)?)?");
    private static final Pattern TOEIC = Pattern.compile(
            "(?i)\\bTOEIC(?:\\s*[:=\\-]?\\s*(\\d{2,4}))?");
    private static final Pattern TOEFL = Pattern.compile(
            "(?i)\\bTOEFL(?:\\s*(?:iBT|PBT)?\\s*[:=\\-]?\\s*(\\d{1,3}))?");
    private static final Pattern JLPT = Pattern.compile(
            "(?i)\\b(?:JLPT\\s*)?(?:Japanese\\s*)?(N[1-5])\\b");
    private static final Pattern JAPANESE = Pattern.compile(
            "(?i)\\b(?:Japanese|ti[eế]ng\\s+Nh[aậ]t)\\b");
    private static final Pattern CEFR = Pattern.compile(
            "(?i)\\bCEFR\\s*[:=\\-]?\\s*([ABC][12])\\b");
    private static final Pattern ENGLISH = Pattern.compile(
            "(?i)\\b(?:English|ti[eế]ng\\s+Anh)\\b");
    private static final Pattern ENGLISH_LEVEL = Pattern.compile(
            "(?i)\\b(?:English|ti[eế]ng\\s+Anh)\\s*[:=\\-]?\\s*"
            + "(A1|A2|B1|B2|C1|C2|beginner|elementary|intermediate|"
            + "upper[- ]intermediate|advanced|fluent|native)\\b");
    private static final Pattern SECTION_HEADING = Pattern.compile(
            "(?i)^\\s*(languages?|foreign languages?|certificates?|"
            + "certifications?|skills?|technical skills?|summary|profile|"
            + "objective|education|academic background|work experience|"
            + "employment|experience|projects?)\\s*:?[\\s]*$");
    private static final Pattern INLINE_SECTION = Pattern.compile(
            "(?i)^\\s*(languages?|foreign languages?|certificates?|"
            + "certifications?|skills?|technical skills?|summary|profile|"
            + "objective|education|academic background|work experience|"
            + "employment|experience|projects?)\\s*:\\s*(.+)$");

    public List<LanguageData> normalize(List<LanguageData> existing,
            List<SectionText> sectionTexts) {
        Map<String, LanguageData> unique = new LinkedHashMap<>();
        for (LanguageData item : safe(existing)) {
            add(unique, normalizeExisting(item));
        }
        for (SectionText source : safe(sectionTexts)) {
            if (source != null) {
                extract(source.text(), source.section(), unique);
            }
        }
        return new ArrayList<>(unique.values());
    }

    public List<LanguageData> normalizeDocument(String rawText,
            List<LanguageData> existing) {
        List<SectionText> sections = splitDocument(rawText);
        return normalize(existing, sections);
    }

    public List<LanguageData> normalizeText(String text, String sourceSection) {
        return normalize(List.of(), List.of(
                new SectionText(sourceSection, text)));
    }

    private List<SectionText> splitDocument(String rawText) {
        List<SectionText> values = new ArrayList<>();
        if (rawText == null || rawText.isBlank()) {
            return values;
        }
        String section = "CV";
        StringBuilder buffer = new StringBuilder();
        for (String rawLine : rawText.split("\\R")) {
            String line = rawLine == null ? "" : rawLine.trim();
            Matcher inline = INLINE_SECTION.matcher(line);
            if (inline.matches()) {
                flush(values, section, buffer);
                section = canonicalSection(inline.group(1));
                values.add(new SectionText(section, inline.group(2)));
                continue;
            }
            if (SECTION_HEADING.matcher(line).matches()) {
                flush(values, section, buffer);
                section = canonicalSection(line.replace(":", "").trim());
                continue;
            }
            if (!line.isBlank()) {
                if (buffer.length() > 0) {
                    buffer.append('\n');
                }
                buffer.append(line);
            }
        }
        flush(values, section, buffer);
        return values;
    }

    private void flush(List<SectionText> values, String section,
            StringBuilder buffer) {
        if (buffer.length() > 0) {
            values.add(new SectionText(section, buffer.toString()));
            buffer.setLength(0);
        }
    }

    private void extract(String text, String sourceSection,
            Map<String, LanguageData> unique) {
        if (text == null || text.isBlank()) {
            return;
        }
        boolean frameworkEvidence = false;
        frameworkEvidence |= extractCertificate(text, sourceSection,
                IELTS, "English", "IELTS", unique);
        frameworkEvidence |= extractCertificate(text, sourceSection,
                TOEIC, "English", "TOEIC", unique);
        frameworkEvidence |= extractCertificate(text, sourceSection,
                TOEFL, "English", "TOEFL", unique);

        Matcher jlpt = JLPT.matcher(text);
        while (jlpt.find()) {
            add(unique, evidence("Japanese", "JLPT",
                    jlpt.group(1).toUpperCase(Locale.ROOT), null,
                    snippet(text, jlpt.start(), jlpt.end()), sourceSection));
            frameworkEvidence = true;
        }

        Matcher englishLevel = ENGLISH_LEVEL.matcher(text);
        while (englishLevel.find()) {
            String level = canonicalLevel(englishLevel.group(1));
            String certificate = isCefrLevel(level) ? "CEFR" : null;
            add(unique, evidence("English", certificate, level, null,
                    snippet(text, englishLevel.start(), englishLevel.end()),
                    sourceSection));
            frameworkEvidence = true;
        }

        Matcher cefr = CEFR.matcher(text);
        while (cefr.find()) {
            String evidenceText = snippet(text, cefr.start(), cefr.end());
            String context = normalized(evidenceText);
            if (context.contains("n1") || context.contains("n2")
                    || context.contains("n3") || context.contains("n4")
                    || context.contains("n5")) {
                continue;
            }
            add(unique, evidence("English", "CEFR",
                    cefr.group(1).toUpperCase(Locale.ROOT), null,
                    evidenceText, sourceSection));
            frameworkEvidence = true;
        }

        if (!frameworkEvidence) {
            Matcher english = ENGLISH.matcher(text);
            if (english.find()) {
                add(unique, evidence("English", null, null, null,
                        snippet(text, english.start(), english.end()),
                        sourceSection));
            }
            Matcher japanese = JAPANESE.matcher(text);
            if (japanese.find()) {
                add(unique, evidence("Japanese", null, null, null,
                        snippet(text, japanese.start(), japanese.end()),
                        sourceSection));
            }
        }
    }

    private boolean extractCertificate(String text, String sourceSection,
            Pattern pattern, String language, String certificate,
            Map<String, LanguageData> unique) {
        boolean found = false;
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            String rawScore = matcher.groupCount() == 0
                    ? null : matcher.group(1);
            Double score = parseScore(rawScore);
            String level = score == null ? null : formatScore(score);
            add(unique, evidence(language, certificate, level, score,
                    snippet(text, matcher.start(), matcher.end()),
                    sourceSection));
            found = true;
        }
        return found;
    }

    private LanguageData normalizeExisting(LanguageData source) {
        if (source == null) {
            return null;
        }
        String evidenceText = first(source.getEvidenceText(),
                source.getEvidence(), source.getName());
        List<LanguageData> parsed = normalizeText(evidenceText,
                first(source.getSourceSection(), "Languages"));
        if (!parsed.isEmpty()) {
            LanguageData result = parsed.get(0);
            if (blank(result.getLanguage())) {
                result.setLanguage(canonicalLanguage(source.getLanguage()));
            }
            if (blank(result.getCertificateType())) {
                result.setCertificateType(canonicalCertificate(
                        source.getCertificateType()));
            }
            if (blank(result.getLevel())) {
                result.setLevel(canonicalLevel(source.getLevel()));
            }
            if (result.getNumericScore() == null) {
                result.setNumericScore(source.getNumericScore());
            }
            return result;
        }
        LanguageData result = evidence(
                canonicalLanguage(first(source.getLanguage(),
                        source.getName())),
                canonicalCertificate(source.getCertificateType()),
                canonicalLevel(source.getLevel()),
                source.getNumericScore(), evidenceText,
                first(source.getSourceSection(), "Languages"));
        return blank(result.getLanguage()) && blank(result.getCertificateType())
                ? null : result;
    }

    private LanguageData evidence(String language, String certificate,
            String level, Double numericScore, String evidenceText,
            String sourceSection) {
        LanguageData value = new LanguageData();
        value.setLanguage(canonicalLanguage(language));
        value.setName(value.getLanguage());
        value.setCertificateType(canonicalCertificate(certificate));
        value.setLevel(canonicalLevel(level));
        value.setNumericScore(numericScore);
        value.setEvidenceText(clean(evidenceText));
        value.setEvidence(value.getEvidenceText());
        value.setSourceSection(canonicalSection(sourceSection));
        return value;
    }

    private void add(Map<String, LanguageData> unique, LanguageData value) {
        if (value == null) {
            return;
        }
        String key = normalized(value.getLanguage()) + "|"
                + normalized(value.getCertificateType()) + "|"
                + normalized(value.getLevel()) + "|"
                + (value.getNumericScore() == null ? ""
                        : formatScore(value.getNumericScore()));
        if ("|||".equals(key)) {
            return;
        }
        LanguageData previous = unique.get(key);
        if (previous == null || isMoreSpecificSource(
                value.getSourceSection(), previous.getSourceSection())) {
            unique.put(key, value);
        }
    }

    private boolean isMoreSpecificSource(String candidate, String previous) {
        return ("CV".equalsIgnoreCase(previous)
                || "Languages".equalsIgnoreCase(previous))
                && candidate != null
                && !"CV".equalsIgnoreCase(candidate)
                && !"Languages".equalsIgnoreCase(candidate);
    }

    private String snippet(String text, int start, int end) {
        int left = start;
        while (left > 0 && "\n.;".indexOf(text.charAt(left - 1)) < 0
                && start - left < 50) {
            left--;
        }
        int right = end;
        while (right < text.length()
                && "\n.;".indexOf(text.charAt(right)) < 0
                && right - end < 50) {
            right++;
        }
        return clean(text.substring(left, right));
    }

    private String canonicalLanguage(String value) {
        String normalized = normalized(value);
        if (normalized.contains("english") || normalized.contains("tieng anh")
                || normalized.equals("en")) {
            return "English";
        }
        if (normalized.contains("japanese")
                || normalized.contains("tieng nhat")
                || normalized.equals("jp") || normalized.equals("ja")) {
            return "Japanese";
        }
        return clean(value);
    }

    private String canonicalCertificate(String value) {
        String normalized = normalized(value);
        if (normalized.contains("ielts")) {
            return "IELTS";
        }
        if (normalized.contains("toeic")) {
            return "TOEIC";
        }
        if (normalized.contains("toefl")) {
            return "TOEFL";
        }
        if (normalized.contains("jlpt")) {
            return "JLPT";
        }
        if (normalized.contains("cefr")) {
            return "CEFR";
        }
        return clean(value);
    }

    private String canonicalLevel(String value) {
        String clean = clean(value);
        if (clean == null) {
            return null;
        }
        if (clean.matches("(?i)[abc][12]|n[1-5]")) {
            return clean.toUpperCase(Locale.ROOT);
        }
        Double numeric = parseScore(clean);
        return numeric == null ? clean : formatScore(numeric);
    }

    private boolean isCefrLevel(String value) {
        return value != null && value.matches("[ABC][12]");
    }

    private String canonicalSection(String value) {
        String normalized = normalized(value);
        if (normalized.contains("certif")) {
            return "Certificates";
        }
        if (normalized.contains("language")) {
            return "Languages";
        }
        if (normalized.contains("skill")) {
            return "Skills";
        }
        if (normalized.contains("education")
                || normalized.contains("academic")) {
            return "Education";
        }
        if (normalized.contains("work") || normalized.contains("employment")
                || normalized.equals("experience")) {
            return "Work Experience";
        }
        if (normalized.contains("project")) {
            return "Project";
        }
        if (normalized.contains("summary") || normalized.contains("profile")
                || normalized.contains("objective")) {
            return "Summary";
        }
        return blank(value) ? "CV" : clean(value);
    }

    private Double parseScore(String value) {
        if (value == null || !value.trim().matches("\\d+(?:\\.\\d+)?")) {
            return null;
        }
        try {
            return Double.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String formatScore(Double value) {
        if (value == null) {
            return "";
        }
        return value.doubleValue() == Math.rint(value.doubleValue())
                ? String.format(Locale.ROOT, "%.0f", value)
                : String.format(Locale.ROOT, "%.1f", value);
    }

    private String normalized(String value) {
        String clean = clean(value);
        if (clean == null) {
            return "";
        }
        String result = Normalizer.normalize(
                clean.toLowerCase(Locale.ROOT).replace('\u0111', 'd'),
                Normalizer.Form.NFD);
        return DIACRITICS.matcher(result).replaceAll("")
                .replaceAll("[^a-z0-9.]+", " ").trim();
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.replaceAll("\\s+", " ").trim();
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private String first(String... values) {
        for (String value : values) {
            if (!blank(value)) {
                return value.trim();
            }
        }
        return null;
    }

    private <T> List<T> safe(List<T> values) {
        return values == null ? List.of() : values;
    }

    public record SectionText(String section, String text) { }
}
