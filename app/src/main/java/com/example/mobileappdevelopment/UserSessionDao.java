package com.example.mobileappdevelopment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public abstract class UserSessionDao {

    // ===== INSERT WITH VALIDATION =====
    @Insert
    abstract long insertSessionRaw(UserSession session);

    public long insertSession(UserSession session) {
        if (!DataValidator.isValidUserSession(session)) {
            throw new IllegalArgumentException("Invalid user session data");
        }
        return insertSessionRaw(session);
    }

    // ===== UPDATE WITH VALIDATION =====
    @Update
    abstract void updateSessionRaw(UserSession session);

    public void updateSession(UserSession session) {
        if (!DataValidator.isValidUserSession(session)) {
            throw new IllegalArgumentException("Invalid user session data for update");
        }
        updateSessionRaw(session);
    }

    // ===== READ OPERATIONS =====
    @Query("SELECT * FROM user_sessions WHERE userId = :userId ORDER BY loginTimestamp DESC")
    public abstract List<UserSession> getSessionsByUser(int userId);

    @Query("SELECT * FROM user_sessions WHERE userId = :userId AND isActive = 1 ORDER BY loginTimestamp DESC LIMIT 1")
    public abstract UserSession getActiveSession(int userId);

    // ===== UPDATE OPERATIONS =====
    @Query("UPDATE user_sessions SET isActive = 0, logoutTimestamp = :logoutTime WHERE userId = :userId AND isActive = 1")
    public abstract void endActiveSession(int userId, String logoutTime);

    // ===== DELETE OPERATIONS =====
    @Query("DELETE FROM user_sessions WHERE userId = :userId")
    public abstract void deleteSessionsByUser(int userId);
}