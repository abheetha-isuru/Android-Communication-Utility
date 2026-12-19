package com.example.mobileappdevelopment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public abstract class ActivityLogDao {

    // ===== INSERT WITH VALIDATION =====
    @Insert
    abstract long insertActivityLogRaw(ActivityLog log);

    public long insertActivityLog(ActivityLog log) {
        if (!DataValidator.isValidActivityLog(log)) {
            throw new IllegalArgumentException("Invalid activity log data");
        }
        return insertActivityLogRaw(log);
    }

    // ===== READ OPERATIONS =====
    @Query("SELECT * FROM activity_logs WHERE userId = :userId ORDER BY activityTimestamp DESC")
    public abstract List<ActivityLog> getLogsByUser(int userId);

    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND activityType = :type ORDER BY activityTimestamp DESC")
    public abstract List<ActivityLog> getLogsByUserAndType(int userId, String type);

    // ===== DELETE OPERATIONS =====
    @Query("DELETE FROM activity_logs WHERE userId = :userId")
    public abstract void deleteLogsByUser(int userId);

    @Query("DELETE FROM activity_logs WHERE activityTimestamp < :cutoffDate")
    public abstract void deleteOldLogs(String cutoffDate);
}