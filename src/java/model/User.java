package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import enums.Role;
import enums.UserStatus;
import java.time.format.DateTimeFormatter;

public class User {

    private String userId;

    private String username;

    private String email;

    private String phoneNumber;

    private String password;

    private String fullName;

    private String avatarUrl;

    private LocalDate dateOfBirth;

    private String gender;

    private UserStatus status;

    private Role role;

    private String emailVerifiedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime lastLoginAt;
    private String createdAtDisplay;
    private String lastLoginAtDisplay;
    private String membershipLevel;
    private LocalDateTime membershipExpiredAt;
    private LocalDateTime membershipUpdatedAt;

    private String address;

    public User() {
    }

    public User(String userId, String username, String email, String phoneNumber, String password, String fullName, String avatarUrl, LocalDate dateOfBirth, String gender, UserStatus status, Role role, String emailVerifiedAt, LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime lastLoginAt, String createdAtDisplay, String lastLoginAtDisplay, String membershipLevel, LocalDateTime membershipExpiredAt, LocalDateTime membershipUpdatedAt, String address) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.fullName = fullName;
        this.avatarUrl = avatarUrl;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.status = status;
        this.role = role;
        this.emailVerifiedAt = emailVerifiedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastLoginAt = lastLoginAt;
        this.createdAtDisplay = createdAtDisplay;
        this.lastLoginAtDisplay = lastLoginAtDisplay;
        this.membershipLevel = membershipLevel;
        this.membershipExpiredAt = membershipExpiredAt;
        this.membershipUpdatedAt = membershipUpdatedAt;
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMembershipLevel() {
        return membershipLevel;
    }

    public void setMembershipLevel(String membershipLevel) {
        this.membershipLevel = membershipLevel;
    }

    public LocalDateTime getMembershipExpiredAt() {
        return membershipExpiredAt;
    }

    public void setMembershipExpiredAt(LocalDateTime membershipExpiredAt) {
        this.membershipExpiredAt = membershipExpiredAt;
    }

    public LocalDateTime getMembershipUpdatedAt() {
        return membershipUpdatedAt;
    }

    public void setMembershipUpdatedAt(LocalDateTime membershipUpdatedAt) {
        this.membershipUpdatedAt = membershipUpdatedAt;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    public void setEmailVerifiedAt(String emailVerifiedAt) {
        this.emailVerifiedAt = emailVerifiedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public String getCreatedAtDisplay() {
        return createdAtDisplay;
    }

    public void setCreatedAtDisplay(String createdAtDisplay) {
        this.createdAtDisplay = createdAtDisplay;
    }

    public String getLastLoginAtDisplay() {
        return lastLoginAtDisplay;
    }

    public void setLastLoginAtDisplay(String lastLoginAtDisplay) {
        this.lastLoginAtDisplay = lastLoginAtDisplay;
    }

    public String getMembershipUpdatedAtText() {
        if (membershipUpdatedAt == null) {
            return "";
        }

        return membershipUpdatedAt.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        );
    }

    public String getMembershipExpiredAtText() {
        if (membershipExpiredAt == null) {
            return "";
        }

        return membershipExpiredAt.format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        );
    }

}
