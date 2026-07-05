package model;

import java.time.LocalDateTime;

public class LoginHistory {

    private int loginHistoryId;
    private String userId;
    private String email;
    private String role;
    private LocalDateTime loginTime;
    private String ipAddress;
    private String userAgent;
    private String status;

    public LoginHistory() {
    }

    public int getLoginHistoryId() {
        return loginHistoryId;
    }

    public void setLoginHistoryId(int loginHistoryId) {
        this.loginHistoryId = loginHistoryId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    
    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(LocalDateTime loginTime) {
        this.loginTime = loginTime;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}