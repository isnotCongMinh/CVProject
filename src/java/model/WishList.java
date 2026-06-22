package model;

public class WishList {
    private String wishlistId, userId, jobId;

    public WishList() {
    }

    public WishList(String wishlistId, String userId, String jobId) {
        this.wishlistId = wishlistId;
        this.userId = userId;
        this.jobId = jobId;
    }

    public String getWishlistId() {
        return wishlistId;
    }

    public void setWishlistId(String wishlistId) {
        this.wishlistId = wishlistId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }
    
    
}
