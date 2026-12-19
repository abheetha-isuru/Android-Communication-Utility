package com.example.mobileappdevelopment;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "chat_messages")
public class ChatMessage {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String message;
    private boolean isFromUser;
    private String timestamp;
    private boolean isRead;
    private String chatType;

    public ChatMessage(int userId, String message, boolean isFromUser, String timestamp, boolean isRead, String chatType) {
        this.userId = userId;
        this.message = message;
        this.isFromUser = isFromUser;
        this.timestamp = timestamp;
        this.isRead = isRead;
        this.chatType = chatType;
    }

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

    public String getChatType() { return chatType; }
    public void setChatType(String chatType) { this.chatType = chatType; }
}