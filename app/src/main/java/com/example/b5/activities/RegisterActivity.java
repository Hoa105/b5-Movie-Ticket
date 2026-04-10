package com.example.b5.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.b5.R;
import com.example.b5.models.User;
import com.example.b5.repositories.AuthRepository;
import com.example.b5.repositories.UserRepository;
import com.example.b5.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;

/**
 * RegisterActivity - màn hình đăng ký tài khoản mới
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvGoLogin;
    private ProgressBar progressBar;

    private AuthRepository authRepository;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authRepository = new AuthRepository();
        userRepository = new UserRepository();

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        tvGoLogin = findViewById(R.id.tv_go_login);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());

        tvGoLogin.setOnClickListener(v -> finish()); // Quay lại LoginActivity
    }

    private void attemptRegister() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        // Validate input
        if (!ValidationUtils.isNotEmpty(name)) {
            etName.setError(getString(R.string.error_empty_name));
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.setError(getString(R.string.error_password_length));
            return;
        }
        if (!ValidationUtils.isPasswordMatch(password, confirmPassword)) {
            etConfirmPassword.setError(getString(R.string.error_password_mismatch));
            return;
        }

        setLoading(true);

        // Bước 1: Tạo tài khoản Firebase Auth
        final String finalName = name;
        final String finalEmail = email;

        authRepository.register(email, password, new AuthRepository.OnAuthListener() {
            @Override
            public void onSuccess(FirebaseUser user) {
                // Bước 2: Tạo document user trong Firestore
                User newUser = new User(user.getUid(), finalName, finalEmail);
                userRepository.createUser(newUser, new UserRepository.OnUserListener() {
                    @Override
                    public void onSuccess() {
                        // Bước 3: Lưu FCM token
                        saveFcmTokenAndGoToMain(user.getUid());
                    }

                    @Override
                    public void onFailure(Exception e) {
                        // Tài khoản đã tạo nhưng lưu Firestore thất bại
                        // Vẫn cho đăng nhập, có thể retry sau
                        setLoading(false);
                        Toast.makeText(RegisterActivity.this,
                                "Đăng ký thành công nhưng lưu thông tin thất bại", Toast.LENGTH_SHORT).show();
                        goToMain();
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this,
                        "Đăng ký thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveFcmTokenAndGoToMain(String uid) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                userRepository.updateFcmToken(uid, task.getResult());
            }
            setLoading(false);
            goToMain();
        });
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!isLoading);
    }
}
