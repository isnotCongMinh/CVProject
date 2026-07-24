package enums;

/** Education requirement configured explicitly by the recruiter. */
public enum JobEducation {

    NO_REQUIREMENT("Kh\u00f4ng y\u00eau c\u1ea7u"),
    GRADUATED("T\u1ed1t nghi\u1ec7p THPT"),
    COLLEGE("Cao \u0111\u1eb3ng"),
    UNIVERSITY("\u0110\u1ea1i h\u1ecdc");

    private final String value;

    JobEducation(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /** Maps the persisted legacy GRADUATED value to HIGH_SCHOOL. */
    public EducationLevel getRequiredLevel() {
        return switch (this) {
            case NO_REQUIREMENT -> EducationLevel.NO_EVIDENCE;
            case GRADUATED -> EducationLevel.HIGH_SCHOOL;
            case COLLEGE -> EducationLevel.COLLEGE;
            case UNIVERSITY -> EducationLevel.UNIVERSITY;
        };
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
