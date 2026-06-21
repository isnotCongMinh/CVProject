package model.cvapply;

public class CvApplySummary {

    private final int total;
    private final int unread;

    public CvApplySummary(int total, int unread) {
        this.total = total;
        this.unread = unread;
    }

    public int getTotal() {
        return total;
    }

    public int getUnread() {
        return unread;
    }
}
