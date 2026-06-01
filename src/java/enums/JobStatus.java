package enums;

public enum JobStatus {

    PENDING("pending"),
    APPROVE("approve"),
    REJECT("reject"),
    EXPIRED("expired"),
    DELETED("deleted"),
    ;
    
    private final String value;

    JobStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}