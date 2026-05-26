package enums;

public enum JobLevel {

    INTERN("Intern"),
    FRESHER("Fresher"),
    JUNIOR("Junior"),
    MIDDLE("Middle"),
    SENIOR("Senior"),
    LEADER("Leader"),
    TEAM_LEADER("Team Leader"),
    MANAGER("Manager"),
    DIRECTOR("Director");

    private final String value;

    JobLevel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static JobLevel fromValue(String value) {

        for (JobLevel level : JobLevel.values()) {

            if (level.getValue()
                    .equalsIgnoreCase(value)) {

                return level;
            }
        }

        throw new IllegalArgumentException(
                "Invalid JobLevel: " + value
        );
    }
}