package com.example.b5.repositories;

import com.example.b5.models.User;
import com.example.b5.utils.Constants;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Repository xử lý dữ liệu user trên Firestore
 */
public class UserRepository {
    private final FirebaseFirestore db;

    public UserRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Tạo document user mới trong Firestore sau khi đăng ký
     */
    public void createUser(User user, OnUserListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("uid", user.getUid());
        data.put("name", user.getName());
        data.put("email", user.getEmail());
        data.put("phone", "");
        data.put("photoUrl", "");
        data.put("fcmToken", "");
        data.put("createdAt", Timestamp.now());

        db.collection(Constants.COLLECTION_USERS)
                .document(user.getUid())
                .set(data)
                .addOnSuccessListener(unused -> listener.onSuccess())
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Lấy thông tin user từ Firestore
     */
    public void getUser(String uid, OnGetUserListener listener) {
        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        User user = snapshot.toObject(User.class);
                        listener.onSuccess(user);
                    } else {
                        listener.onSuccess(null);
                    }
                })
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Cập nhật FCM token khi user login hoặc token refresh
     * Token này dùng để server gửi push notification đến user
     */
    public void updateFcmToken(String uid, String token) {
        if (uid == null || uid.isEmpty()) return;
        Map<String, Object> data = new HashMap<>();
        data.put("fcmToken", token);
        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .update(data)
                .addOnFailureListener(e -> {
                    // Log lỗi nhưng không crash - token update thất bại không nghiêm trọng
                    android.util.Log.w("UserRepository", "Failed to update FCM token", e);
                });
    }

    public interface OnUserListener {
        void onSuccess();
        void onFailure(Exception e);
    }

    public interface OnGetUserListener {
        void onSuccess(User user);
        void onFailure(Exception e);
    }
}
