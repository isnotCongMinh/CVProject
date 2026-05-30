package enums;

public enum CompanyStatus {

    APPROVE("APPROVE"),
    REJECT("REJECT"),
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
