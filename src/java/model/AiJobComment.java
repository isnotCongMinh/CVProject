
package model;

public class AiJobComment {
    private String summary;
    private String strengths;
    private String improvements;

    public AiJobComment(String summary, String strengths, String improvements) {
        this.summary = summary;
        this.strengths = strengths;
        this.improvements = improvements;
    }

    public AiJobComment() {
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getImprovements() {
        return improvements;
    }

    public void setImprovements(String improvements) {
        this.improvements = improvements;
    }
    
    
}
