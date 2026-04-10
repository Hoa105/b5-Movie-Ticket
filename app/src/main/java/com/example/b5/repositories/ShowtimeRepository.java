package com.example.b5.repositories;

import com.example.b5.models.Showtime;
import com.example.b5.utils.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository lấy dữ liệu suất chiếu từ Firestore
 */
public class ShowtimeRepository {
    private final FirebaseFirestore db;

    public ShowtimeRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Lấy danh sách suất chiếu theo movieId
     */
    public void getShowtimesByMovie(String movieId, OnShowtimesListener listener) {
        db.collection(Constants.COLLECTION_SHOWTIMES)
                .whereEqualTo("movieId", movieId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Showtime> showtimes = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Showtime showtime = doc.toObject(Showtime.class);
                        showtime.setId(doc.getId());
                        showtimes.add(showtime);
                    }
                    listener.onSuccess(showtimes);
                })
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Lấy thông tin một suất chiếu theo ID
     */
    public void getShowtimeById(String showtimeId, OnShowtimeListener listener) {
        db.collection(Constants.COLLECTION_SHOWTIMES)
                .document(showtimeId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Showtime showtime = snapshot.toObject(Showtime.class);
                        if (showtime != null) showtime.setId(snapshot.getId());
                        listener.onSuccess(showtime);
                    } else {
                        listener.onSuccess(null);
                    }
                })
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Giảm số ghế trống sau khi đặt vé thành công
     */
    public void decreaseAvailableSeats(String showtimeId, int quantity) {
        db.collection(Constants.COLLECTION_SHOWTIMES)
                .document(showtimeId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Long current = snapshot.getLong("availableSeats");
                        if (current != null && current >= quantity) {
                            db.collection(Constants.COLLECTION_SHOWTIMES)
                                    .document(showtimeId)
                                    .update("availableSeats", current - quantity);
                        }
                    }
                });
    }

    /**
     * Thêm các ghế đã đặt vào danh sách bookedSeats của showtime
     * Dùng FieldValue.arrayUnion để tránh ghi đè dữ liệu cũ
     */
    public void addBookedSeats(String showtimeId, List<String> seats) {
        if (showtimeId == null || seats == null || seats.isEmpty()) return;
        db.collection(Constants.COLLECTION_SHOWTIMES)
                .document(showtimeId)
                .update("bookedSeats", com.google.firebase.firestore.FieldValue.arrayUnion(seats.toArray()))
                .addOnFailureListener(e ->
                        android.util.Log.w("ShowtimeRepo", "Failed to update bookedSeats", e));
    }

    public interface OnShowtimesListener {
        void onSuccess(List<Showtime> showtimes);
        void onFailure(Exception e);
    }

    public interface OnShowtimeListener {
        void onSuccess(Showtime showtime);
        void onFailure(Exception e);
    }
}
