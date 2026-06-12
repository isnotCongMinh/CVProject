
package model;

import java.time.LocalDateTime;

public class Token {
    private String token;
    private String companyId;
    private String userId;
    private LocalDateTime expiredAt;
    private boolean used;

    public Token() {
    }

    public Token(String token, String companyId, String userId, LocalDateTime expiredAt, boolean used) {
        this.token = token;
        this.companyId = companyId;
        this.userId = userId;
        this.expiredAt = expiredAt;
        this.used = used;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDateTime getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(LocalDateTime expiredAt) {
        this.expiredAt = expiredAt;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }
    
    
    
}
