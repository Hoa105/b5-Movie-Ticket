package com.example.b5.repositories;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Repository xử lý Firebase Authentication
 */
public class AuthRepository {
    private final FirebaseAuth firebaseAuth;

    public AuthRepository() {
        this.firebaseAuth = FirebaseAuth.getInstance();
    }

    /** Lấy user đang đăng nhập, null nếu chưa login */
    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    /** Kiểm tra đã login chưa */
    public boolean isLoggedIn() {
        return firebaseAuth.getCurrentUser() != null;
    }

    /**
     * Đăng nhập bằng email/password
     *
     * @param email    email người dùng
     * @param password mật khẩu
     * @param listener callback kết quả
     */
    public void login(String email, String password, OnAuthListener listener) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> listener.onSuccess(authResult.getUser()))
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Đăng ký tài khoản mới
     *
     * @param email    email người dùng
     * @param password mật khẩu
     * @param listener callback kết quả
     */
    public void register(String email, String password, OnAuthListener listener) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> listener.onSuccess(authResult.getUser()))
                .addOnFailureListener(listener::onFailure);
    }

    /** Đăng xuất */
    public void logout() {
        firebaseAuth.signOut();
    }

    /** Interface callback cho kết quả auth */
    public interface OnAuthListener {
        void onSuccess(FirebaseUser user);
        void onFailure(Exception e);
    }
}
