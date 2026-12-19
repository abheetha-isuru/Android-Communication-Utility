package com.example.mobileappdevelopment;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;
import android.util.Log;

@Database(
        entities = {
                User.class,
                CallLog.class,
                SmsVerification.class,
                ActivityLog.class,
                UserSession.class,
                ChatMessage.class
        },
        version = 14,   // ← INCREMENTED
        exportSchema = false
)
public abstract class UserDatabase extends RoomDatabase {

    private static final String TAG = "UserDatabase";
    private static volatile UserDatabase instance;

    public abstract UserDao userDao();
    public abstract CallLogDao callLogDao();
    public abstract SmsVerificationDao smsVerificationDao();
    public abstract ActivityLogDao activityLogDao();
    public abstract UserSessionDao userSessionDao();
    public abstract ChatMessageDao chatMessageDao();

    public static synchronized UserDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (UserDatabase.class) {
                if (instance == null) {
                    try {
                        instance = Room.databaseBuilder(
                                        context.getApplicationContext(),
                                        UserDatabase.class,
                                        "user_database")
                                .fallbackToDestructiveMigration()
                                .build();
                        Log.d(TAG, "Database instance created successfully");
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to create database: " + e.getMessage());
                        throw new RuntimeException("Failed to create database: " + e.getMessage());
                    }
                }
            }
        }
        return instance;
    }
}