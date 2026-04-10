package com.example.b5.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.b5.utils.NotificationHelper;

/**
 * BroadcastReceiver nhận alarm và hiển thị notification nhắc giờ chiếu
 */
public class ReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_TITLE   = "extra_title";
    public static final String EXTRA_MESSAGE = "extra_message";

    @Override
    public void onReceive(Context context, Intent intent) {
        String title   = intent.getStringExtra(EXTRA_TITLE);
        String message = intent.getStringExtra(EXTRA_MESSAGE);
        if (title == null)   title   = "Nhắc giờ chiếu";
        if (message == null) message = "Phim của bạn sắp bắt đầu!";
        NotificationHelper.showMovieReminder(context, title, message);
    }
}
