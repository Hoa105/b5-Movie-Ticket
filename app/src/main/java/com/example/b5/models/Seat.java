package com.example.b5.models;

/**
 * Model đại diện một ghế trong rạp chiếu phim
 */
public class Seat {
    private String seatId;   // VD: "A1", "B5", "H10"
    private String row;      // Hàng: A, B, C, D, E, F, G, H
    private int col;         // Cột: 1 - 10
    private boolean booked;  // true = đã có người đặt, không thể chọn
    private boolean selected; // true = đang được user hiện tại chọn

    public Seat(String seatId, String row, int col, boolean booked) {
        this.seatId = seatId;
        this.row = row;
        this.col = col;
        this.booked = booked;
        this.selected = false;
    }

    public String getSeatId() { return seatId; }
    public String getRow() { return row; }
    public int getCol() { return col; }
    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}
