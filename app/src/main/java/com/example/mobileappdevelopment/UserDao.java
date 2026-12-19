package com.example.mobileappdevelopment;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public abstract class UserDao {

    // ===== INSERT WITH VALIDATION =====
    @Insert
    abstract long insertUserRaw(User user);

    public long insertUser(User user) {
        // Validate before inserting
        if (!DataValidator.isValidUser(user)) {
            throw new IllegalArgumentException("Invalid user data: " + user);
        }
        return insertUserRaw(user);
    }

    // ===== UPDATE WITH VALIDATION =====
    @Update
    abstract void updateUserRaw(User user);

    public void updateUser(User user) {
        // Validate before updating
        if (!DataValidator.isValidUser(user)) {
            throw new IllegalArgumentException("Invalid user data for update: " + user);
        }
        updateUserRaw(user);
    }

    // ===== READ OPERATIONS =====
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    public abstract User getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE mobileNumber = :phoneNumber LIMIT 1")
    public abstract User getUserByPhone(String phoneNumber);

    @Query("SELECT * FROM users")
    public abstract List<User> getAllUsers();

    // ===== DELETE OPERATIONS =====
    @Query("DELETE FROM users WHERE id = :userId")
    public abstract void deleteUser(int userId);

    @Query("DELETE FROM users")
    public abstract void deleteAllUsers();
}