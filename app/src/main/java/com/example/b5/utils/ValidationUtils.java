package com.example.b5.utils;

import android.util.Patterns;

/**
 * Tiện ích validate input của người dùng
 */
public class ValidationUtils {

    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty()
                && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isPasswordMatch(String password, String confirm) {
        return password != null && password.equals(confirm);
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
