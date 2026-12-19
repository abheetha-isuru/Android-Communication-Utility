package com.example.mobileappdevelopment;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_sessions")
public class UserSession {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;
    private String sessionToken;
    private String loginTimestamp;
    private String logoutTimestamp;
    private String deviceInfo;
    private boolean isActive;

    public UserSession(int userId, String sessionToken, String loginTimestamp,
                       String deviceInfo, boolean isActive) {
        this.userId = userId;
        this.sessionToken = sessionToken;
        this.loginTimestamp = loginTimestamp;
        this.deviceInfo = deviceInfo;
        this.isActive = isActive;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }

    public String getLoginTimestamp() { return loginTimestamp; }
    public void setLoginTimestamp(String loginTimestamp) { this.loginTimestamp = loginTimestamp; }

    public String getLogoutTimestamp() { return logoutTimestamp; }
    public void setLogoutTimestamp(String logoutTimestamp) { this.logoutTimestamp = logoutTimestamp; }

    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) { this.deviceInfo = deviceInfo; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}