package com.example.mobileappdevelopment;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String username;
    private String fullName;
    private String dob;
    private String gender;
    private String countryCode;
    private String mobileNumber;
    private String email;
    private String address;
    private String zipCode;
    private String passwordHash;
    private String passwordSalt;
    private String profileImagePath;
    private byte[] profileImage;

    // NEW FIELDS FOR REQUIREMENT
    private String registrationTimestamp;
    private String verificationStatus; // "pending", "verified"

    public User(String username, String fullName, String dob, String gender,
                String countryCode, String mobileNumber, String email,
                String address, String zipCode, String passwordHash,
                String passwordSalt, String profileImagePath) {
        this.username = username;
        this.fullName = fullName;
        this.dob = dob;
        this.gender = gender;
        this.countryCode = countryCode;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.address = address;
        this.zipCode = zipCode;
        this.passwordHash = passwordHash;
        this.passwordSalt = passwordSalt;
        this.profileImagePath = profileImagePath;

        // Auto-generate registration timestamp
        this.registrationTimestamp = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", Locale.getDefault()
        ).format(new Date());

        // Default verification status
        this.verificationStatus = "pending";
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getDob() { return dob; }
    public String getGender() { return gender; }
    public String getCountryCode() { return countryCode; }
    public String getMobileNumber() { return mobileNumber; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getZipCode() { return zipCode; }
    public String getPasswordHash() { return passwordHash; }
    public String getPasswordSalt() { return passwordSalt; }
    public String getProfileImagePath() { return profileImagePath; }
    public byte[] getProfileImage() { return profileImage; }
    public String getRegistrationTimestamp() { return registrationTimestamp; }
    public String getVerificationStatus() { return verificationStatus; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setDob(String dob) { this.dob = dob; }
    public void setGender(String gender) { this.gender = gender; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }
    public void setProfileImagePath(String profileImagePath) { this.profileImagePath = profileImagePath; }
    public void setProfileImage(byte[] profileImage) { this.profileImage = profileImage; }
    public void setRegistrationTimestamp(String registrationTimestamp) {
        this.registrationTimestamp = registrationTimestamp;
    }
    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}