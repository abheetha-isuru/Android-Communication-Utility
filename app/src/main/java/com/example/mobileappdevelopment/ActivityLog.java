package com.example.mobileappdevelopment;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "activity_logs")
public class ActivityLog {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String activityType; // "login", "logout", "call", "sms", "register"
    private String activityTimestamp;
    private String details; // optional extra info

    public ActivityLog(int userId, String activityType, String activityTimestamp, String details) {
        this.userId = userId;
        this.activityType = activityType;
        this.activityTimestamp = activityTimestamp;
        this.details = details;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getActivityType() { return activityType; }
    public String getActivityTimestamp() { return activityTimestamp; }
    public String getDetails() { return details; }

    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setActivityType(String activityType) { this.activityType = activityType; }
    public void setActivityTimestamp(String activityTimestamp) { this.activityTimestamp = activityTimestamp; }
    public void setDetails(String details) { this.details = details; }
}
