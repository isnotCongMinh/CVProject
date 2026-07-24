package service.matching.education;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import model.EducationEvidence;

/**
 * Finds explicit education statements in raw CV text. Classification remains
 * the responsibility of {@link EducationEvidenceClassifier}.
 */
public final class EducationDocumentEvidenceExtractor {

    private static final Pattern EDUCATION_SIGNAL = Pattern.compile(
            "(?i)\\b(high school|grade\\s+(?:9|10|11|12)|college|"
            + "university|postgraduate|bachelor(?:'s)?|master(?:'s)?|"
            + "doctorate|ph\\.?d|associate degree|diploma|"
            + "(?:first|second|third|fourth|final|1st|2nd|3rd|4th)"
            + "[- ]year(?:\\s+[a-z0-9+]+){0,6}\\s+student|"
            + "currently studying|expected graduation|expected to graduate|"
            + "graduated|degree completed|"
            + "trung h[oọ]c ph[oổ] th[oô]ng|cao [đd]ẳng|[đd]ại h[oọ]c|"
            + "c[uử] nh[aâ]n|thạc s[iĩ]|tiến s[iĩ]|sinh vi[eê]n)\\b");

    public List<EducationEvidence> merge(String rawText,
            List<EducationEvidence> existing) {
        Map<String, EducationEvidence> unique = new LinkedHashMap<>();
        for (EducationEvidence item : safe(existing)) {
            add(unique, item);
        }
        if (rawText != null && !rawText.isBlank()) {
            for (String fragment : rawText.split(
                    "(?m)\\R|(?<=[.!?;])\\s+")) {
                String value = clean(fragment);
                if (value != null && EDUCATION_SIGNAL.matcher(value).find()) {
                    EducationEvidence evidence = new EducationEvidence();
                    evidence.setRawEvidence(value);
                    add(unique, evidence);
                }
            }
        }
        return new ArrayList<>(unique.values());
    }

    private void add(Map<String, EducationEvidence> values,
            EducationEvidence evidence) {
        if (evidence == null) {
            return;
        }
        String text = clean(evidence.combinedEvidenceText());
        if (text != null) {
            values.putIfAbsent(text.toLowerCase(Locale.ROOT), evidence);
        }
    }

    private String clean(String value) {
        return value == null || value.isBlank()
                ? null : value.replaceAll("\\s+", " ").trim();
    }

    private <T> List<T> safe(List<T> values) {
        return values == null ? List.of() : values;
    }
}
