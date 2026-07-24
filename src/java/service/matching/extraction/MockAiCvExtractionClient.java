package service.matching.extraction;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.CvExtractedData;
import model.EducationEvidence;
import model.LanguageData;
import model.ProjectExperienceData;

public class MockAiCvExtractionClient implements AiCvExtractionClient {

    private static final Pattern GENERAL_SKILL_SECTION = Pattern.compile(
            "(?is)(?:^|\\R)\\s*(?:general\\s+skills?|technical\\s+skills?|skills?)"
            + "\\s*:?[ \\t]*(.*?)"
            + "(?=\\R\\s*(?:projects?|project\\s+experience|work\\s+experience|"
            + "professional\\s+experience|experience|education|languages?|"
            + "soft\\s+skills?|certificates?)\\s*:?[ \\t]*(?:\\R|$)|\\z)");
    private static final Pattern EDUCATION_SECTION = Pattern.compile(
            "(?is)(?:^|\\R)\\s*education\\s*:?[ \\t]*(.*?)"
            + "(?=\\R\\s*(?:projects?|project\\s+experience|work\\s+experience|"
            + "professional\\s+experience|experience|languages?|skills?|"
            + "soft\\s+skills?|certificates?)\\s*:?[ \\t]*(?:\\R|$)|\\z)");

    /**
     * Mock AI extraction client for testing the hybrid AI matching flow.
     * This class does not call any real API; it will be replaced by a real
     * provider-backed client in a later integration step.
     */
    @Override
    public CvExtractedData extractCvData(String rawCvText, String jobContext)
            throws Exception {
        CvExtractedData data = createEmptyData();
        String normalizedText = normalizeText(rawCvText);
        if (normalizedText.isEmpty()) {
            data.setSummary(
                    "Keyword-based mock extraction received empty CV text.");
            return data;
        }

        List<String> generalSkills = extractGeneralSkills(rawCvText);
        List<LanguageData> languages = extractLanguages(normalizedText);
        List<ProjectExperienceData> projects = extractProjects(normalizedText);

        data.setGeneralSkills(generalSkills);
        data.setLanguages(languages);
        data.setProjects(projects);
        data.setYearsOfExperience(extractYearsOfExperience(normalizedText));
        applyEducation(rawCvText, data);
        data.setSoftSkills(extractSoftSkills(normalizedText));
        data.setCertificates(extractCertificates(normalizedText));
        data.setSummary(buildSummary(data));
        return data;
    }

    private CvExtractedData createEmptyData() {
        CvExtractedData data = new CvExtractedData();
        data.setGeneralSkills(new ArrayList<>());
        data.setYearsOfExperience(0.0);
        data.setWorkExperiences(new ArrayList<>());
        data.setEducations(new ArrayList<>());
        data.setProjects(new ArrayList<>());
        data.setLanguages(new ArrayList<>());
        data.setSoftSkills(new ArrayList<>());
        data.setCertificates(new ArrayList<>());
        data.setSummary("");
        return data;
    }

    private List<String> extractGeneralSkills(String rawText) {
        Matcher section = GENERAL_SKILL_SECTION.matcher(
                rawText == null ? "" : rawText);
        String text = section.find() ? normalizeText(section.group(1)) : "";
        Set<String> skills = new LinkedHashSet<>();
        addIfContainsWord(skills, text, "Java", "java");
        addIfContainsWord(skills, text, "SQL", "sql");
        addIfContainsWord(skills, text, "HTML", "html");
        addIfContainsWord(skills, text, "CSS", "css");
        addIfContainsWord(skills, text, "Bootstrap", "bootstrap");
        addIfContainsWord(skills, text, "Git", "git");
        addIfContainsWord(skills, text, "JSP", "jsp");
        addIfContainsWord(skills, text, "Servlet", "servlet");

        if (containsWord(text, "javascript")
                || containsPhrase(text, "java script")) {
            skills.add("JavaScript");
        }

        addIfContainsWord(skills, text, "Python", "python");
        if (containsPhrase(text, "c/c++") || containsPhrase(text, "c++")) {
            skills.add("C/C++");
        }
        addIfContainsWord(skills, text, "Arduino", "arduino");
        addIfContainsWord(skills, text, "RFID", "rfid");
        addIfContainsPhrase(skills, text, "Servo Motor", "servo motor");
        addIfContainsPhrase(
                skills, text, "Ultrasonic Sensor", "ultrasonic sensor");
        addIfContainsWord(skills, text, "Frontend", "frontend");
        addIfContainsWord(skills, text, "Backend", "backend");
        return new ArrayList<>(skills);
    }

    private List<LanguageData> extractLanguages(String text) {
        List<LanguageData> languages = new ArrayList<>();
        if (containsPhrase(text, "english: intermediate")
                || containsPhrase(text, "english intermediate")
                || containsPhrase(
                        text, "english: intermediate proficiency")) {
            languages.add(createLanguage(
                    "English", "Intermediate", "English Intermediate"));
        }
        if (containsPhrase(text, "japanese: intermediate level n4")
                || containsPhrase(text, "japanese n4")
                || containsWord(text, "n4")) {
            languages.add(createLanguage("Japanese", "N4", "Japanese N4"));
        }
        if (containsPhrase(text, "vietnamese: native")
                || containsPhrase(text, "vietnamese native")) {
            languages.add(createLanguage(
                    "Vietnamese", "Native", "Vietnamese Native"));
        }
        return languages;
    }

    private void applyEducation(String rawText, CvExtractedData data) {
        Matcher section = EDUCATION_SECTION.matcher(
                rawText == null ? "" : rawText);
        if (!section.find()) {
            return;
        }
        String rawEvidence = section.group(1).trim();
        String text = normalizeText(rawEvidence);
        if (rawEvidence.isBlank()) {
            return;
        }
        EducationEvidence education = new EducationEvidence();
        education.setRawEvidence(rawEvidence);
        if (containsPhrase(text, "fpt university")) {
            education.setInstitution("FPT University");
        }
        if (containsPhrase(text, "bachelor of software engineering")) {
            education.setDegreeName("Bachelor of Software Engineering");
            education.setFieldOfStudy("Software Engineering");
            data.setEducationLevel("Bachelor");
            data.setEducationMajor("Software Engineering");
        }
        if (containsPhrase(text, "graduated")) {
            education.setStatusText("graduated");
        } else if (containsPhrase(text, "present")) {
            education.setStatusText("present");
        }
        data.getEducations().add(education);
    }

    private Double extractYearsOfExperience(String text) {
        Pattern pattern = Pattern.compile(
                "(\\d+(?:\\.\\d+)?)\\s*\\+?\\s*"
                + "(?:years?|yrs?)\\s+(?:of\\s+)?"
                + "(?:work\\s+)?experience");
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(matcher.group(1));
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private List<ProjectExperienceData> extractProjects(String text) {
        List<ProjectExperienceData> projects = new ArrayList<>();
        if (containsPhrase(text, "online reading website")) {
            String projectText = projectEvidenceText(text,
                    "online reading website", "automatic parking system");
            ProjectExperienceData project = new ProjectExperienceData();
            project.setName("Online Reading Website");
            project.setDescription(projectText);
            project.setTechnologies(extractProjectTechnologies(
                    projectText, "Java", "JavaScript", "Git", "JSP",
                    "Servlet", "SQL"));
            project.setResponsibilities(new ArrayList<>());
            project.setRole(containsWord(projectText, "developer")
                    ? "Developer" : null);
            projects.add(project);
        }
        if (containsPhrase(text, "automatic parking system")) {
            String projectText = projectEvidenceText(text,
                    "automatic parking system", "online reading website");
            ProjectExperienceData project = new ProjectExperienceData();
            project.setName("Automatic Parking System");
            project.setDescription(projectText);
            project.setTechnologies(extractProjectTechnologies(
                    projectText, "Arduino", "RFID", "Servo Motor",
                    "Ultrasonic Sensor"));
            project.setResponsibilities(new ArrayList<>());
            project.setRole(containsWord(projectText, "developer")
                    ? "Developer" : null);
            projects.add(project);
        }
        return projects;
    }

    private String projectEvidenceText(String text, String projectMarker,
            String otherProjectMarker) {
        int start = text.indexOf(normalizeText(projectMarker));
        if (start < 0) {
            return "";
        }
        int end = text.length();
        String[] boundaries = {
            otherProjectMarker, "technical skills", "general skills",
            "work experience", "professional experience", "education",
            "languages", "certificates", "soft skills"
        };
        for (String boundary : boundaries) {
            int candidate = text.indexOf(normalizeText(boundary), start + 1);
            if (candidate > start && candidate < end) {
                end = candidate;
            }
        }
        return text.substring(start, end).trim();
    }

    private List<String> extractProjectTechnologies(
            String text, String... technologyNames) {
        Set<String> technologies = new LinkedHashSet<>();
        for (String technologyName : technologyNames) {
            if (technologyName.contains(" ")) {
                addIfContainsPhrase(
                        technologies, text, technologyName, technologyName);
            } else {
                addIfContainsWord(
                        technologies, text, technologyName, technologyName);
            }
        }
        return new ArrayList<>(technologies);
    }

    private List<String> extractSoftSkills(String text) {
        Set<String> softSkills = new LinkedHashSet<>();
        if (containsPhrase(text, "soft skills")) {
            softSkills.add("Soft skills section found");
        }
        addIfContainsWord(softSkills, text, "Teamwork", "teamwork");
        addIfContainsWord(softSkills, text, "Communication", "communication");
        return new ArrayList<>(softSkills);
    }

    private List<String> extractCertificates(String text) {
        Set<String> certificates = new LinkedHashSet<>();
        addIfContainsWord(certificates, text, "Coursera", "coursera");
        addIfContainsWord(certificates, text, "edX", "edx");
        return new ArrayList<>(certificates);
    }

    private String buildSummary(CvExtractedData data) {
        List<String> details = new ArrayList<>();
        List<String> skills = data.getGeneralSkills();
        if (skills.contains("Java") || skills.contains("JSP")
                || skills.contains("Servlet") || skills.contains("SQL")) {
            details.add("Java web development skills");
        } else if (!skills.isEmpty()) {
            details.add("technical skills");
        }
        if (!data.getProjects().isEmpty()) {
            details.add("academic projects");
        }
        if (!data.getEducations().isEmpty()) {
            details.add("Software Engineering education");
        }
        String languageSummary = buildLanguageSummary(data.getLanguages());
        if (!languageSummary.isEmpty()) {
            details.add(languageSummary);
        }

        String summary
                = "Keyword-based mock extraction from uploaded CV PDF.";
        if (!details.isEmpty()) {
            summary += " Candidate has " + joinWithAnd(details) + ".";
        }
        return summary;
    }

    private String buildLanguageSummary(List<LanguageData> languages) {
        List<String> values = new ArrayList<>();
        for (LanguageData language : languages) {
            if (language == null || language.getName() == null) {
                continue;
            }
            String value = language.getName();
            if (language.getLevel() != null && !language.getLevel().isBlank()) {
                value += " " + language.getLevel();
            }
            values.add(value);
        }
        return joinWithAnd(values);
    }

    private LanguageData createLanguage(
            String name, String level, String evidence) {
        LanguageData language = new LanguageData();
        language.setName(name);
        language.setLevel(level);
        language.setEvidence(evidence);
        return language;
    }

    private void addIfContainsWord(
            Set<String> values, String text, String value, String keyword) {
        if (containsWord(text, keyword)) {
            values.add(value);
        }
    }

    private void addIfContainsPhrase(
            Set<String> values, String text, String value, String phrase) {
        if (containsPhrase(text, phrase)) {
            values.add(value);
        }
    }

    private boolean containsWord(String text, String keyword) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        String normalizedKeyword = normalizeText(keyword);
        Pattern pattern = Pattern.compile(
                "(^|[^a-z0-9+])" + Pattern.quote(normalizedKeyword)
                + "([^a-z0-9+]|$)");
        return pattern.matcher(text).find();
    }

    private boolean containsPhrase(String text, String phrase) {
        return text != null && text.contains(normalizeText(phrase));
    }

    private String normalizeText(String value) {
        if (value == null) {
            return "";
        }
        return value
                .trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }

    private String joinWithAnd(List<String> values) {
        if (values == null || values.isEmpty()) {
            return "";
        }
        if (values.size() == 1) {
            return values.get(0);
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                builder.append(i == values.size() - 1 ? " and " : ", ");
            }
            builder.append(values.get(i));
        }
        return builder.toString();
    }
}
