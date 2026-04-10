package com.example.b5.models;

import com.google.firebase.Timestamp;

/**
 * Model Showtime - ánh xạ document trong Firestore collection "showtimes"
 */
public class Showtime {
    private String id;
    private String movieId;
    private String theaterId;
    private String theaterName;  // lưu thêm để hiển thị nhanh
    private String roomName;
    private String showDate;     // format: "DD/MM/YYYY"
    private String showTime;     // format: "HH:mm"
    private Timestamp startTimestamp; // dùng để schedule notification
    private double price;        // giá vé
    private int availableSeats;  // ghế còn trống

    // Constructor rỗng bắt buộc cho Firestore
    public Showtime() {}

    public Showtime(String id, String movieId, String theaterId, String theaterName,
                    String roomName, String showDate, String showTime,
                    Timestamp startTimestamp, double price, int availableSeats) {
        this.id = id;
        this.movieId = movieId;
        this.theaterId = theaterId;
        this.theaterName = theaterName;
        this.roomName = roomName;
        this.showDate = showDate;
        this.showTime = showTime;
        this.startTimestamp = startTimestamp;
        this.price = price;
        this.availableSeats = availableSeats;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }

    public String getTheaterId() { return theaterId; }
    public void setTheaterId(String theaterId) { this.theaterId = theaterId; }

    public String getTheaterName() { return theaterName; }
    public void setTheaterName(String theaterName) { this.theaterName = theaterName; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getShowDate() { return showDate; }
    public void setShowDate(String showDate) { this.showDate = showDate; }

    public String getShowTime() { return showTime; }
    public void setShowTime(String showTime) { this.showTime = showTime; }

    public Timestamp getStartTimestamp() { return startTimestamp; }
    public void setStartTimestamp(Timestamp startTimestamp) { this.startTimestamp = startTimestamp; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
}
