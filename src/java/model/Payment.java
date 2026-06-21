package model;

import java.time.LocalDateTime;

public class Payment {

    private String paymentId;
    private String userId;
    private String packageId;
    private float amount;
    private String paymentMethod;  
    private String transactionCode;
    private String status;         
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    public Payment() {
    }

    public Payment(String paymentId, String userId, String packageId, float amount, String paymentMethod, String transactionCode, String status, LocalDateTime createdAt, LocalDateTime paidAt) {
        this.paymentId = paymentId;
        this.userId = userId;
        this.packageId = packageId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.transactionCode = transactionCode;
        this.status = status;
        this.createdAt = createdAt;
        this.paidAt = paidAt;
    }

    
    
    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionCode() {
        return transactionCode;
    }

    public void setTransactionCode(String transactionCode) {
        this.transactionCode = transactionCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
    
    
    
}
