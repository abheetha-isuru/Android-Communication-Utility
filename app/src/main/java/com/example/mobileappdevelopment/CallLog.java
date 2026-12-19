package com.example.mobileappdevelopment;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "call_logs")
public class CallLog {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String recipientNumber;
    private String countryCode;
    private String callTimestamp;
    private int callDuration;
    private String callStatus;

    public CallLog(int userId, String recipientNumber, String countryCode,
                   String callTimestamp, int callDuration, String callStatus) {
        this.userId = userId;
        this.recipientNumber = recipientNumber;
        this.countryCode = countryCode;
        this.callTimestamp = callTimestamp;
        this.callDuration = callDuration;
        this.callStatus = callStatus;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getRecipientNumber() { return recipientNumber; }
    public String getCountryCode() { return countryCode; }
    public String getCallTimestamp() { return callTimestamp; }
    public int getCallDuration() { return callDuration; }
    public String getCallStatus() { return callStatus; }

    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setRecipientNumber(String recipientNumber) { this.recipientNumber = recipientNumber; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public void setCallTimestamp(String callTimestamp) { this.callTimestamp = callTimestamp; }
    public void setCallDuration(int callDuration) { this.callDuration = callDuration; }
    public void setCallStatus(String callStatus) { this.callStatus = callStatus; }
}