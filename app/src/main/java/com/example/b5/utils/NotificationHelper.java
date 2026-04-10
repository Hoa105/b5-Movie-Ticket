package com.example.b5.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.b5.R;
import com.example.b5.activities.MyTicketsActivity;
import com.example.b5.receivers.ReminderReceiver;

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

    /**
     * Đặt alarm nhắc giờ chiếu trước 1 tiếng
     *
     * @param context         context
     * @param requestCode     mã định danh alarm (dùng ticketId.hashCode())
     * @param showTimeMillis  thời điểm bắt đầu chiếu (milliseconds)
     * @param movieTitle      tên phim
     * @param theaterName     tên rạp
     * @param showTime        giờ chiếu (vd "19:30")
     */
    public static void scheduleReminder(Context context, int requestCode,
                                        long showTimeMillis, String movieTitle,
                                        String theaterName, String showTime) {
        long reminderMillis = showTimeMillis - 50 * 60 * 1000; // nhắc trước 50 phút
        if (reminderMillis <= System.currentTimeMillis()) return; // đã qua giờ

        String title   = "Nhắc giờ chiếu: " + movieTitle;
        String message = "Phim bắt đầu lúc " + showTime + " tại " + theaterName
                + ". Còn khoảng 1 tiếng nữa!";

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(ReminderReceiver.EXTRA_TITLE, title);
        intent.putExtra(ReminderReceiver.EXTRA_MESSAGE, message);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            // setAlarmClock không cần quyền SCHEDULE_EXACT_ALARM,
            // luôn fire đúng giờ kể cả khi thiết bị ở Doze mode
            AlarmManager.AlarmClockInfo clockInfo =
                    new AlarmManager.AlarmClockInfo(reminderMillis, pendingIntent);
            alarmManager.setAlarmClock(clockInfo, pendingIntent);
        }
    }
}
