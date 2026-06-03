package enums;

public enum UserStatus {
    ACTIVE ("active"),
    INACTIVE ("inactive"),
    PENDING("pending"),
    BANNED("banned");
    
    private final String value;
    
    UserStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}