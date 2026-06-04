package enums;

public enum CompanyStatus {


    APPROVED("APPROVED"),
    REJECTED("REJECTED"),

    PENDING("PENDING"),
    LOCKED("LOCKED");

    private final String value;

    CompanyStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
