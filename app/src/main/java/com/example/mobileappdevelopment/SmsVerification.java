package com.example.mobileappdevelopment;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sms_verification")
public class SmsVerification {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String phoneNumber;
    private String verificationCode;
    private String expiryTimestamp;
    private String status; // "pending", "verified", "expired"
    private String requestTimestamp;

    public SmsVerification(int userId, String phoneNumber, String verificationCode,
                           String expiryTimestamp, String status, String requestTimestamp) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.verificationCode = verificationCode;
        this.expiryTimestamp = expiryTimestamp;
        this.status = status;
        this.requestTimestamp = requestTimestamp;
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getVerificationCode() { return verificationCode; }
    public String getExpiryTimestamp() { return expiryTimestamp; }
    public String getStatus() { return status; }
    public String getRequestTimestamp() { return requestTimestamp; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
    public void setExpiryTimestamp(String expiryTimestamp) { this.expiryTimestamp = expiryTimestamp; }
    public void setStatus(String status) { this.status = status; }
    public void setRequestTimestamp(String requestTimestamp) { this.requestTimestamp = requestTimestamp; }
}