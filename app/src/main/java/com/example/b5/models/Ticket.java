package com.example.b5.models;

import com.google.firebase.Timestamp;

import java.util.List;

/**
 * Model Ticket - ánh xạ document trong Firestore collection "tickets"
 * Lưu thêm movieTitle, theaterName, showDate, showTime để tránh query lồng nhiều lần
 */
public class Ticket {
    private String id;
    private List<String> selectedSeats; // Danh sách ghế đã chọn, VD: ["A1", "B3"]
    private String userId;
    private String movieId;
    private String movieTitle;   // denormalized để hiển thị nhanh
    private String theaterId;
    private String theaterName;  // denormalized để hiển thị nhanh
    private String showtimeId;
    private String showDate;
    private String showTime;
    private int quantity;
    private double totalPrice;
    private String status;       // "booked", "cancelled", "used"
    private Timestamp bookingTime;

    // Constructor rỗng bắt buộc cho Firestore
    public Ticket() {}

    public Ticket(String userId, String movieId, String movieTitle,
                  String theaterId, String theaterName, String showtimeId,
                  String showDate, String showTime, int quantity,
                  double totalPrice, String status, Timestamp bookingTime) {
        this.userId = userId;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.theaterId = theaterId;
        this.theaterName = theaterName;
        this.showtimeId = showtimeId;
        this.showDate = showDate;
        this.showTime = showTime;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.bookingTime = bookingTime;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }

    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

    public String getTheaterId() { return theaterId; }
    public void setTheaterId(String theaterId) { this.theaterId = theaterId; }

    public String getTheaterName() { return theaterName; }
    public void setTheaterName(String theaterName) { this.theaterName = theaterName; }

    public String getShowtimeId() { return showtimeId; }
    public void setShowtimeId(String showtimeId) { this.showtimeId = showtimeId; }

    public String getShowDate() { return showDate; }
    public void setShowDate(String showDate) { this.showDate = showDate; }

    public String getShowTime() { return showTime; }
    public void setShowTime(String showTime) { this.showTime = showTime; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getBookingTime() { return bookingTime; }
    public void setBookingTime(Timestamp bookingTime) { this.bookingTime = bookingTime; }

    public List<String> getSelectedSeats() { return selectedSeats; }
    public void setSelectedSeats(List<String> selectedSeats) { this.selectedSeats = selectedSeats; }
}
