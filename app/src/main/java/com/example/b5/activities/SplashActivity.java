package com.example.b5.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.b5.R;
import com.example.b5.repositories.AuthRepository;
import com.example.b5.utils.Constants;
import com.example.b5.utils.NotificationHelper;
import com.example.b5.utils.SeedDataHelper;

/**
 * SplashActivity - màn hình khởi động
 * Kiểm tra trạng thái đăng nhập và điều hướng phù hợp
 */
public class SplashActivity extends AppCompatActivity {

    private static final String PREF_SEEDED = "data_seeded";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Tạo notification channel ngay khi app khởi động
        NotificationHelper.createNotificationChannel(this);

        // Seed dữ liệu mẫu lần đầu tiên chạy app
        seedDataIfFirstTime();

        // Delay 2 giây để hiển thị splash screen rồi kiểm tra login
        new Handler(Looper.getMainLooper()).postDelayed(this::checkLoginState, 2000);
    }

    /**
     * Chỉ seed dữ liệu một lần duy nhất khi app cài lần đầu
     * Dùng SharedPreferences để lưu trạng thái đã seed chưa
     */
    private void seedDataIfFirstTime() {
        SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE);
        boolean alreadySeeded = prefs.getBoolean(PREF_SEEDED, false);

        if (!alreadySeeded) {
            // Thêm phim, rạp, suất chiếu mẫu vào Firestore
            SeedDataHelper.seedAll();
            // Đánh dấu đã seed xong
            prefs.edit().putBoolean(PREF_SEEDED, true).apply();
        }
        // Cập nhật posterUrl cho các phim đã seed trước đó
        SeedDataHelper.updatePosterUrls();
    }

    private void checkLoginState() {
        AuthRepository authRepo = new AuthRepository();
        Intent intent;

        if (authRepo.isLoggedIn()) {
            // Đã đăng nhập -> vào màn hình chính
            intent = new Intent(this, MainActivity.class);
        } else {
            // Chưa đăng nhập -> vào màn hình login
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // Đóng splash để user không quay lại được
    }
}
