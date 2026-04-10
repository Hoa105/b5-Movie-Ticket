package com.example.b5;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.b5.activities.SplashActivity;

/**
 * Entry point redirect - chuyển về SplashActivity
 * Class này giữ nguyên để không phá vỡ manifest launcher config
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Redirect sang SplashActivity là điểm khởi đầu thật
        startActivity(new Intent(this, SplashActivity.class));
        finish();
    }
}
