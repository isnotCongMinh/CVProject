package model;

public class LanguageData {

    private String name;
    private String language;
    private String certificateType;
    private String level;
    private Double numericScore;
    private String evidence;
    private String evidenceText;
    private String sourceSection;

    public LanguageData() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLanguage() {
        return language == null ? name : language;
    }

    public void setLanguage(String language) {
        this.language = language;
        if (name == null || name.isBlank()) {
            this.name = language;
        }
    }

    public String getCertificateType() {
        return certificateType;
    }

    public void setCertificateType(String certificateType) {
        this.certificateType = certificateType;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Double getNumericScore() {
        return numericScore;
    }

    public void setNumericScore(Double numericScore) {
        this.numericScore = numericScore;
    }

    public String getEvidence() {
        return evidence == null ? evidenceText : evidence;
    }

    public void setEvidence(String evidence) {
        this.evidence = evidence;
        if (evidenceText == null || evidenceText.isBlank()) {
            this.evidenceText = evidence;
        }
    }

    public String getEvidenceText() {
        return evidenceText == null ? evidence : evidenceText;
    }

    public void setEvidenceText(String evidenceText) {
        this.evidenceText = evidenceText;
        if (evidence == null || evidence.isBlank()) {
            this.evidence = evidenceText;
        }
    }

    public String getSourceSection() {
        return sourceSection;
    }

    public void setSourceSection(String sourceSection) {
        this.sourceSection = sourceSection;
    }
}
