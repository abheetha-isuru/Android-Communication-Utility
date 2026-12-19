package com.example.mobileappdevelopment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public abstract class SmsVerificationDao {

    // ===== INSERT WITH VALIDATION =====
    @Insert
    abstract long insertSmsVerificationRaw(SmsVerification smsVerification);

    public long insertSmsVerification(SmsVerification smsVerification) {
        if (!DataValidator.isValidSmsVerification(smsVerification)) {
            throw new IllegalArgumentException("Invalid SMS verification data");
        }
        return insertSmsVerificationRaw(smsVerification);
    }

    // ===== UPDATE WITH VALIDATION =====
    @Update
    abstract void updateSmsVerificationRaw(SmsVerification smsVerification);

    public void updateSmsVerification(SmsVerification smsVerification) {
        if (!DataValidator.isValidSmsVerification(smsVerification)) {
            throw new IllegalArgumentException("Invalid SMS verification data for update");
        }
        updateSmsVerificationRaw(smsVerification);
    }

    // ===== READ OPERATIONS =====
    @Query("SELECT * FROM sms_verification WHERE userId = :userId ORDER BY id DESC LIMIT 1")
    public abstract SmsVerification getLatestVerificationByUser(int userId);

    @Query("SELECT * FROM sms_verification WHERE userId = :userId AND status = 'pending' ORDER BY id DESC LIMIT 1")
    public abstract SmsVerification getPendingVerificationByUser(int userId);

    @Query("SELECT * FROM sms_verification WHERE userId = :userId AND verificationCode = :code AND status = 'pending'")
    public abstract SmsVerification getVerificationByCode(int userId, String code);

    // ===== UPDATE OPERATIONS =====
    @Query("UPDATE sms_verification SET status = 'verified' WHERE userId = :userId AND verificationCode = :code")
    public abstract void markAsVerified(int userId, String code);

    @Query("UPDATE sms_verification SET status = 'expired' WHERE expiryTimestamp < :currentTime AND status = 'pending'")
    public abstract void expireOldVerifications(String currentTime);

    // ===== DELETE OPERATIONS =====
    @Query("DELETE FROM sms_verification WHERE status = 'expired'")
    public abstract void deleteExpiredVerifications();

    @Query("DELETE FROM sms_verification WHERE userId = :userId")
    public abstract void deleteVerificationsByUser(int userId);
}