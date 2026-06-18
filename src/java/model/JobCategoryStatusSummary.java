package model;

public class JobCategoryStatusSummary {

    private final int total;
    private final int active;
    private final int inactive;

    public JobCategoryStatusSummary(int total, int active, int inactive) {
        this.total = total;
        this.active = active;
        this.inactive = inactive;
    }

    public int getTotal() {
        return total;
    }

    public int getActive() {
        return active;
    }

    public int getInactive() {
        return inactive;
    }
}
