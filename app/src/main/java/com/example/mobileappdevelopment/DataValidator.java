package com.example.mobileappdevelopment;

import android.text.TextUtils;
import android.util.Patterns;

public class DataValidator {

    // ===== USER VALIDATION =====
    public static boolean isValidUser(User user) {
        if (user == null) return false;

        // Full Name: letters and spaces only, min 3 chars
        String fullName = user.getFullName();
        if (TextUtils.isEmpty(fullName) || fullName.length() < 3) return false;
        if (!fullName.matches("[a-zA-Z\\s]+")) return false;

        // Username: min 3 chars
        String username = user.getUsername();
        if (TextUtils.isEmpty(username) || username.length() < 3) return false;

        // Email: valid format
        String email = user.getEmail();
        if (TextUtils.isEmpty(email)) return false;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false;

        // Mobile Number: min 7 digits
        String mobile = user.getMobileNumber();
        if (TextUtils.isEmpty(mobile) || mobile.length() < 7) return false;

        // Password Hash: not empty
        String passwordHash = user.getPasswordHash();
        if (TextUtils.isEmpty(passwordHash)) return false;

        // Password Salt: not empty
        String passwordSalt = user.getPasswordSalt();
        if (TextUtils.isEmpty(passwordSalt)) return false;

        return true;
    }

    // ===== CALL LOG VALIDATION =====
    public static boolean isValidCallLog(CallLog callLog) {
        if (callLog == null) return false;

        // User ID: must be > 0
        if (callLog.getUserId() <= 0) return false;

        // Recipient Number: not empty
        String number = callLog.getRecipientNumber();
        if (TextUtils.isEmpty(number)) return false;

        // Call Timestamp: not empty
        String timestamp = callLog.getCallTimestamp();
        if (TextUtils.isEmpty(timestamp)) return false;

        // Call Status: must be valid
        String status = callLog.getCallStatus();
        if (!status.equals("incoming") && !status.equals("outgoing") && !status.equals("missed")) {
            return false;
        }

        return true;
    }

    // ===== SMS VERIFICATION VALIDATION =====
    public static boolean isValidSmsVerification(SmsVerification smsVerification) {
        if (smsVerification == null) return false;

        // User ID: must be > 0
        if (smsVerification.getUserId() <= 0) return false;

        // Phone Number: not empty
        if (TextUtils.isEmpty(smsVerification.getPhoneNumber())) return false;

        // Verification Code: exactly 4 digits
        String code = smsVerification.getVerificationCode();
        if (TextUtils.isEmpty(code) || code.length() != 4) return false;
        if (!code.matches("\\d{4}")) return false;

        // Status: must be valid
        String status = smsVerification.getStatus();
        if (!status.equals("pending") && !status.equals("verified") && !status.equals("expired")) {
            return false;
        }

        return true;
    }

    // ===== CHAT MESSAGE VALIDATION =====
    public static boolean isValidChatMessage(ChatMessage chatMessage) {
        if (chatMessage == null) return false;

        // User ID: must be > 0
        if (chatMessage.getUserId() <= 0) return false;

        // Message: not empty
        if (TextUtils.isEmpty(chatMessage.getMessage())) return false;

        // Timestamp: not empty
        if (TextUtils.isEmpty(chatMessage.getTimestamp())) return false;

        return true;
    }

    // ===== ACTIVITY LOG VALIDATION =====
    public static boolean isValidActivityLog(ActivityLog activityLog) {
        if (activityLog == null) return false;

        // User ID: must be > 0
        if (activityLog.getUserId() <= 0) return false;

        // Activity Type: not empty
        if (TextUtils.isEmpty(activityLog.getActivityType())) return false;

        // Timestamp: not empty
        if (TextUtils.isEmpty(activityLog.getActivityTimestamp())) return false;

        return true;
    }

    // ===== USER SESSION VALIDATION =====
    public static boolean isValidUserSession(UserSession userSession) {
        if (userSession == null) return false;

        // User ID: must be > 0
        if (userSession.getUserId() <= 0) return false;

        // Session Token: not empty
        if (TextUtils.isEmpty(userSession.getSessionToken())) return false;

        // Login Timestamp: not empty
        if (TextUtils.isEmpty(userSession.getLoginTimestamp())) return false;

        return true;
    }
}
