package com.example.mobileappdevelopment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public abstract class CallLogDao {

    // ===== INSERT WITH VALIDATION =====
    @Insert
    abstract long insertCallLogRaw(CallLog callLog);

    public long insertCallLog(CallLog callLog) {
        if (!DataValidator.isValidCallLog(callLog)) {
            throw new IllegalArgumentException("Invalid call log data");
        }
        return insertCallLogRaw(callLog);
    }

    // ===== UPDATE WITH VALIDATION =====
    @Update
    abstract void updateCallLogRaw(CallLog callLog);

    public void updateCallLog(CallLog callLog) {
        if (!DataValidator.isValidCallLog(callLog)) {
            throw new IllegalArgumentException("Invalid call log data for update");
        }
        updateCallLogRaw(callLog);
    }

    // ===== READ OPERATIONS =====
    @Query("SELECT * FROM call_logs WHERE userId = :userId ORDER BY callTimestamp DESC")
    public abstract List<CallLog> getCallLogsByUser(int userId);

    @Query("SELECT * FROM call_logs WHERE userId = :userId AND callStatus = :status ORDER BY callTimestamp DESC")
    public abstract List<CallLog> getCallLogsByUserAndStatus(int userId, String status);

    // ===== DELETE OPERATIONS =====
    @Query("DELETE FROM call_logs WHERE userId = :userId")
    public abstract void deleteCallLogsByUser(int userId);

    @Query("DELETE FROM call_logs WHERE callTimestamp < :cutoffDate")
    public abstract void deleteOldCallLogs(String cutoffDate);

    @Query("SELECT COUNT(*) FROM call_logs WHERE userId = :userId")
    public abstract int getCallLogCount(int userId);
}