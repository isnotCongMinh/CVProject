package model;

public class AiRecommendConfig {

    private String packageId;
    private String packageName;
    private int dailyUsageLimit;
    private int recommendLimit;
    private boolean hasAiSummary;

    public AiRecommendConfig() {
    }

    public AiRecommendConfig(String packageId, String packageName,
                             int dailyUsageLimit, int recommendLimit,
                             boolean hasAiSummary) {
        this.packageId = packageId;
        this.packageName = packageName;
        this.dailyUsageLimit = dailyUsageLimit;
        this.recommendLimit = recommendLimit;
        this.hasAiSummary = hasAiSummary;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public void setDailyUsageLimit(int dailyUsageLimit) {
        this.dailyUsageLimit = dailyUsageLimit;
    }

    public void setRecommendLimit(int recommendLimit) {
        this.recommendLimit = recommendLimit;
    }

    public void setHasAiSummary(boolean hasAiSummary) {
        this.hasAiSummary = hasAiSummary;
    }

    public String getPackageId() {
        return packageId;
    }

    public String getPackageName() {
        return packageName;
    }

    public int getDailyUsageLimit() {
        return dailyUsageLimit;
    }

    public int getRecommendLimit() {
        return recommendLimit;
    }

    public boolean isHasAiSummary() {
        return hasAiSummary;
    }
}