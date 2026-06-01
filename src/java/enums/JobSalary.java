package enums;

public enum JobSalary {

    UNDER_10_MILLION("Dưới 10 triệu"),
    FROM_10_TO_15_MILLION("10-15 triệu"),
    FROM_15_TO_20_MILLION("15-20 triệu"),
    FROM_20_TO_25_MILLION("20-25 triệu"),
    FROM_25_TO_30_MILLION("25-30 triệu"),
    FROM_30_TO_50_MILLION("30-50 triệu"),
    OVER_50_MILLION("Trên 50 triệu"),
    NEGOTIABLE("Thỏa Thuận");

    private final String value;

    JobSalary(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}