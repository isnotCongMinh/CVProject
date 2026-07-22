package enums;

public enum JobEducation {

    NO_REQUIREMENT("Không yêu cầu"),
    HIGH_SCHOOL_GRADUATE("Tốt nghiệp THPT"),
    COLLEGE("Cao đẳng"),
    UNIVERSITY("Đại học");

    private final String value;

    JobEducation(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}