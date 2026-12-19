package com.example.mobileappdevelopment;

import android.util.Base64;
import android.util.Log;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordHelper {

    private static final String TAG = "PasswordHelper";
    private static final int ITERATIONS = 10000;
    private static final int KEY_LENGTH = 256;

    public static String generateSalt() {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);
            String saltString = Base64.encodeToString(salt, Base64.NO_WRAP);
            Log.d(TAG, "Generated salt: " + saltString);
            return saltString;
        } catch (Exception e) {
            Log.e(TAG, "Failed to generate salt: " + e.getMessage());
            throw new RuntimeException("Failed to generate salt", e);
        }
    }

    public static String hashPassword(String password, String salt) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        if (salt == null || salt.isEmpty()) {
            throw new IllegalArgumentException("Salt cannot be null or empty");
        }

        try {
            byte[] saltBytes = Base64.decode(salt, Base64.NO_WRAP);
            KeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            String hashString = Base64.encodeToString(hash, Base64.NO_WRAP);
            Log.d(TAG, "Generated hash: " + hashString);
            return hashString;
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Algorithm not found: " + e.getMessage());
            throw new RuntimeException("Password hashing error - algorithm not found", e);
        } catch (InvalidKeySpecException e) {
            Log.e(TAG, "Invalid key spec: " + e.getMessage());
            throw new RuntimeException("Password hashing error - invalid key spec", e);
        } catch (Exception e) {
            Log.e(TAG, "Password hashing error: " + e.getMessage());
            throw new RuntimeException("Password hashing error", e);
        }
    }

    public static boolean verifyPassword(String enteredPassword, String storedHash, String salt) {
        if (enteredPassword == null || enteredPassword.isEmpty()) {
            Log.w(TAG, "Entered password is null or empty");
            return false;
        }
        if (storedHash == null || storedHash.isEmpty()) {
            Log.w(TAG, "Stored hash is null or empty");
            return false;
        }
        if (salt == null || salt.isEmpty()) {
            Log.w(TAG, "Salt is null or empty");
            return false;
        }

        try {
            String hashOfEntered = hashPassword(enteredPassword, salt);
            Log.d(TAG, "Stored hash: " + storedHash);
            Log.d(TAG, "Entered hash: " + hashOfEntered);
            boolean isValid = hashOfEntered.equals(storedHash);
            Log.d(TAG, "Password verification result: " + isValid);
            return isValid;
        } catch (Exception e) {
            Log.e(TAG, "Password verification error: " + e.getMessage());
            return false;
        }
    }
}