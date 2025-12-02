package com.alisha.pocketvault;

public class UserProfile {
    private String username;
    private String email;
    private String phone;
    private String gender;
    private String profilePictureUri;

    // Default constructor
    public UserProfile() {
        // Empty constructor needed for Firebase
    }

    // Constructor with parameters
    public UserProfile(String username, String email, String phone, String gender, String profilePictureUri) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.profilePictureUri = profilePictureUri != null ? profilePictureUri : "";
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getProfilePictureUri() {
        return profilePictureUri;
    }

    public void setProfilePictureUri(String profilePictureUri) {
        this.profilePictureUri = profilePictureUri;
    }
}
