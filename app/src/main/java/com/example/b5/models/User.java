package com.example.b5.models;

import com.google.firebase.Timestamp;

/**
 * Model User - ánh xạ document trong Firestore collection "users"
 * Document ID = uid của Firebase Auth
 */
public class User {
    private String uid;
    private String name;
    private String email;
    private String phone;
    private String photoUrl;
    private String fcmToken; // Token để gửi push notification
    private Timestamp createdAt;

    // Constructor rỗng bắt buộc cho Firestore deserialization
    public User() {}

    public User(String uid, String name, String email) {
        this.uid = uid;
        this.name = name;
        this.email = email;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
