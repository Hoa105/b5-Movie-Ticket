package com.example.b5.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.b5.R;
import com.example.b5.models.User;
import com.example.b5.repositories.AuthRepository;
import com.example.b5.repositories.UserRepository;

/**
 * ProfileActivity - màn hình thông tin tài khoản và đăng xuất
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail;
    private Button btnLogout;
    private ProgressBar progressBar;

    private AuthRepository authRepository;
    private UserRepository userRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        authRepository = new AuthRepository();
        userRepository = new UserRepository();

        initViews();
        loadUserInfo();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.profile));
        }

        tvName = findViewById(R.id.tv_name);
        tvEmail = findViewById(R.id.tv_email);
        btnLogout = findViewById(R.id.btn_logout);
        progressBar = findViewById(R.id.progress_bar);

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadUserInfo() {
        if (!authRepository.isLoggedIn()) {
            finish();
            return;
        }

        String uid = authRepository.getCurrentUser().getUid();
        // Hiển thị email từ Firebase Auth ngay
        tvEmail.setText(authRepository.getCurrentUser().getEmail());

        progressBar.setVisibility(View.VISIBLE);

        // Load thêm name từ Firestore
        userRepository.getUser(uid, new UserRepository.OnGetUserListener() {
            @Override
            public void onSuccess(User user) {
                progressBar.setVisibility(View.GONE);
                if (user != null && user.getName() != null) {
                    tvName.setText(user.getName());
                } else {
                    tvName.setText("Người dùng");
                }
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                tvName.setText("Người dùng");
            }
        });
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất không?")
                .setPositiveButton(getString(R.string.confirm), (dialog, which) -> {
                    authRepository.logout();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
