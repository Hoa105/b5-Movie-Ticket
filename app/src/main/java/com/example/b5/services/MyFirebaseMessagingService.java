package com.example.b5.services;

import android.util.Log;

import com.example.b5.utils.NotificationHelper;
import com.example.b5.repositories.UserRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

/**
 * Service xử lý Firebase Cloud Messaging (FCM)
 *
 * =====================================================================
 * CÁCH GỬI THÔNG BÁO NHẮC LỊCH CHIẾU TỰ ĐỘNG (PHÍA SERVER):
 * =====================================================================
 *
 * App client không nên tự gửi push notification đến user khác.
 * Để gửi nhắc lịch chiếu tự động, cần dùng:
 *
 * 1. Firebase Cloud Functions:
 *    - Tạo function scheduled hoặc trigger theo Firestore document
 *    - Lấy startTimestamp từ showtime, tính thời điểm = startTimestamp - 30 phút
 *    - Lấy fcmToken từ document users/{userId}
 *    - Gọi Firebase Admin SDK để gửi FCM message
 *
 * 2. Ví dụ Cloud Function (Node.js):
 *    exports.sendMovieReminder = functions.pubsub
 *      .schedule('every 5 minutes').onRun(async (context) => {
 *        // Query showtimes bắt đầu trong 30 phút tới
 *        // Lấy tickets liên quan để lấy userId
 *        // Gửi notification đến fcmToken của mỗi user
 *      });
 *
 * 3. Payload gửi từ server:
 *    {
 *      "token": "<fcmToken của user>",
 *      "notification": {
 *        "title": "Movie Reminder",
 *        "body": "Phim Avatar sẽ bắt đầu lúc 19:30 tại CGV Vincom sau 30 phút"
 *      },
 *      "data": {
 *        "ticketId": "xxx",
 *        "showtimeId": "yyy"
 *      }
 *    }
 * =====================================================================
 */
public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "FCMService";

    /**
     * Được gọi khi FCM token mới được tạo (lần đầu cài app hoặc token refresh)
     * Lưu token vào Firestore để server biết địa chỉ gửi notification
     */
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "New FCM token: " + token);

        // Lưu token vào Firestore nếu user đã đăng nhập
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            UserRepository userRepo = new UserRepository();
            userRepo.updateFcmToken(currentUser.getUid(), token);
            Log.d(TAG, "FCM token saved to Firestore for user: " + currentUser.getUid());
        }
    }

    /**
     * Được gọi khi nhận được FCM message trong khi app đang chạy foreground
     * Khi app ở background, Firebase SDK tự hiển thị notification mà không cần code
     */
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "Message received from: " + remoteMessage.getFrom());

        String title = "Movie Ticket";
        String body = "";

        // Lấy nội dung từ notification payload
        if (remoteMessage.getNotification() != null) {
            if (remoteMessage.getNotification().getTitle() != null) {
                title = remoteMessage.getNotification().getTitle();
            }
            if (remoteMessage.getNotification().getBody() != null) {
                body = remoteMessage.getNotification().getBody();
            }
        }

        // Lấy nội dung từ data payload (ưu tiên hơn notification payload)
        if (remoteMessage.getData().size() > 0) {
            if (remoteMessage.getData().containsKey("title")) {
                title = remoteMessage.getData().get("title");
            }
            if (remoteMessage.getData().containsKey("body")) {
                body = remoteMessage.getData().get("body");
            }
            Log.d(TAG, "Data payload: " + remoteMessage.getData());
        }

        // Hiển thị local notification
        if (!body.isEmpty()) {
            NotificationHelper.showMovieReminder(this, title, body);
        }
    }
}
