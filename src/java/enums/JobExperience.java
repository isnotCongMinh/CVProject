package enums;

public enum JobExperience {

    NO_EXPERIENCE("Không yêu cầu"),
    UNDER_1_YEAR("Dưới 1 năm"),
    ONE_YEAR("1 năm"),
    TWO_YEARS("2 năm"),
    THREE_YEARS("3 năm"),
    FOUR_YEARS("4 năm"),
    FIVE_YEARS("5 năm"),
    OVER_5_YEARS("Trên 5 năm");

    private final String value;

    JobExperience(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}