package com.example.mobileappdevelopment;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "support_messages")
public class SupportMessage {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String message;
    private boolean isFromUser;   // true = user sent, false = bot/support sent
    private String timestamp;
    private boolean isRead;

    public SupportMessage(int userId, String message, boolean isFromUser, String timestamp, boolean isRead) {
        this.userId = userId;
        this.message = message;
        this.isFromUser = isFromUser;
        this.timestamp = timestamp;
        this.isRead = isRead;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isFromUser() { return isFromUser; }
    public void setFromUser(boolean fromUser) { isFromUser = fromUser; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}