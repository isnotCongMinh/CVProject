package model.cvupload;

public class ReferenceApply {

    private String referenceId;
    private String cvId;
    private String name;

    public ReferenceApply() {
    }

    public ReferenceApply(String referenceId, String cvId, String name) {
        this.referenceId = referenceId;
        this.cvId = cvId;
        this.name = name;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getCvId() {
        return cvId;
    }

    public void setCvId(String cvId) {
        this.cvId = cvId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    
}