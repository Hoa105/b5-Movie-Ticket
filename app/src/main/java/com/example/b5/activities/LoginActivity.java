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
import com.example.b5.repositories.AuthRepository;
import com.example.b5.repositories.UserRepository;
import com.example.b5.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;

/**
 * LoginActivity - màn hình đăng nhập
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoRegister;
    private ProgressBar progressBar;

    private AuthRepository authRepository;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authRepository = new AuthRepository();
        userRepository = new UserRepository();

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvGoRegister = findViewById(R.id.tv_go_register);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        tvGoRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        // Validate input
        if (!ValidationUtils.isNotEmpty(email)) {
            etEmail.setError(getString(R.string.error_empty_email));
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (!ValidationUtils.isNotEmpty(password)) {
            etPassword.setError(getString(R.string.error_empty_password));
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.setError(getString(R.string.error_password_length));
            return;
        }

        setLoading(true);

        authRepository.login(email, password, new AuthRepository.OnAuthListener() {
            @Override
            public void onSuccess(FirebaseUser user) {
                // Sau login: lưu FCM token vào Firestore để nhận notification
                saveFcmTokenAfterLogin(user.getUid());
            }

            @Override
            public void onFailure(Exception e) {
                setLoading(false);
                Toast.makeText(LoginActivity.this,
                        "Đăng nhập thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Lấy FCM token hiện tại và lưu vào Firestore
     */
    private void saveFcmTokenAfterLogin(String uid) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                userRepository.updateFcmToken(uid, task.getResult());
            }
            // Dù có lưu được token hay không, vẫn chuyển sang MainActivity
            goToMain();
        });
    }

    private void goToMain() {
        setLoading(false);
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!isLoading);
    }
}
