package enums;

/** Education requirement configured explicitly by the recruiter. */
public enum JobEducation {

    NO_REQUIREMENT("Không yêu cầu"),
    GRADUATED("Tốt nghiệp"),
    COLLEGE("Cao đẳng"),
    UNIVERSITY("Đại học");

    private final String value;

    JobEducation(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static JobEducation fromDatabaseValue(String value) {
        if (value == null || value.isBlank()) {
            return NO_REQUIREMENT;
        }
        try {
            return JobEducation.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            return NO_REQUIREMENT;
        }
    }
}
