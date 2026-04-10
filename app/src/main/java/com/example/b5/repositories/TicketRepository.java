package com.example.b5.repositories;

import com.example.b5.models.Ticket;
import com.example.b5.utils.Constants;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository xử lý dữ liệu vé trên Firestore
 */
public class TicketRepository {
    private final FirebaseFirestore db;

    public TicketRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Lưu vé mới vào Firestore
     */
    public void bookTicket(Ticket ticket, OnTicketListener listener) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", ticket.getUserId());
        data.put("movieId", ticket.getMovieId());
        data.put("movieTitle", ticket.getMovieTitle());
        data.put("theaterId", ticket.getTheaterId());
        data.put("theaterName", ticket.getTheaterName());
        data.put("showtimeId", ticket.getShowtimeId());
        data.put("showDate", ticket.getShowDate());
        data.put("showTime", ticket.getShowTime());
        data.put("quantity", ticket.getQuantity());
        data.put("totalPrice", ticket.getTotalPrice());
        data.put("status", Constants.STATUS_BOOKED);
        data.put("bookingTime", Timestamp.now());
        // Lưu danh sách ghế đã chọn
        if (ticket.getSelectedSeats() != null) {
            data.put("selectedSeats", ticket.getSelectedSeats());
        }

        // Firestore tự tạo document ID
        db.collection(Constants.COLLECTION_TICKETS)
                .add(data)
                .addOnSuccessListener(docRef -> {
                    ticket.setId(docRef.getId());
                    listener.onSuccess(ticket);
                })
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Lấy danh sách vé của user hiện tại, sắp xếp mới nhất trước
     */
    public void getMyTickets(String userId, OnTicketsListener listener) {
        db.collection(Constants.COLLECTION_TICKETS)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Ticket> tickets = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Ticket ticket = doc.toObject(Ticket.class);
                        ticket.setId(doc.getId());
                        tickets.add(ticket);
                    }
                    // Sắp xếp mới nhất trước trong bộ nhớ (tránh cần composite index)
                    tickets.sort((a, b) -> {
                        if (a.getBookingTime() == null || b.getBookingTime() == null) return 0;
                        return b.getBookingTime().compareTo(a.getBookingTime());
                    });
                    listener.onSuccess(tickets);
                })
                .addOnFailureListener(listener::onFailure);
    }

    public interface OnTicketListener {
        void onSuccess(Ticket ticket);
        void onFailure(Exception e);
    }

    public interface OnTicketsListener {
        void onSuccess(List<Ticket> tickets);
        void onFailure(Exception e);
    }
}
