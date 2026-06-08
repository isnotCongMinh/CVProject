package enums;

public enum JobStatus {

    PENDING("pending"),
    APPROVE("approve"),
    REJECT("reject"),
    DRAFT("draft"),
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
     public static JobStatus fromValue(String value) {

        for (JobStatus status : values()) {

            if (status.getValue()
                    .equalsIgnoreCase(value)) {

                return status;

            }

        }

        throw new IllegalArgumentException(
                "Invalid JobStatus: " + value
        );
    }
}