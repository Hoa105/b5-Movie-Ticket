package com.example.b5.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.b5.R;
import com.example.b5.activities.MyTicketsActivity;

/**
 * Helper tạo và hiển thị local notification
 *
 * Cách gửi notification nhắc giờ chiếu tự động:
 * - Cần Firebase Cloud Functions hoặc Firebase Admin SDK ở phía server
 * - Server lấy startTimestamp từ showtime, trừ 30 phút
 * - Gọi FCM API để gửi đến fcmToken của user
 * - App client (class này) chỉ cần nhận và hiển thị
 *
 * Ví dụ payload FCM gửi từ server:
 * {
 *   "to": "<fcmToken>",
 *   "notification": {
 *     "title": "Movie Reminder",
 *     "body": "Phim Avatar sẽ bắt đầu lúc 19:30 tại CGV sau 30 phút"
 *   }
 * }
 */
public class NotificationHelper {

    /**
     * Tạo Notification Channel (bắt buộc cho Android 8+)
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    Constants.NOTIFICATION_CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(context.getString(R.string.notification_channel_desc));
            channel.enableVibration(true);

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * Hiển thị notification nhắc lịch chiếu
     *
     * @param title   tiêu đề notification
     * @param message nội dung notification
     */
    public static void showMovieReminder(Context context, String title, String message) {
        // Khi user tap notification, mở màn hình vé của tôi
        Intent intent = new Intent(context, MyTicketsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(Constants.NOTIFICATION_ID, builder.build());
        }
    }
}
