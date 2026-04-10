package com.example.b5.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.b5.R;
import com.example.b5.models.Seat;

import java.util.List;

/**
 * Adapter hiển thị grid ghế ngồi trong rạp
 *
 * Trạng thái ghế:
 * - Đã đặt (booked): nền đỏ, không thể click
 * - Đang chọn (selected): nền vàng
 * - Còn trống (available): nền xanh lá
 */
public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private final Context context;
    private final List<Seat> seats;
    private final OnSeatClickListener listener;

    public interface OnSeatClickListener {
        void onSeatClick(Seat seat);
    }

    public SeatAdapter(Context context, List<Seat> seats, OnSeatClickListener listener) {
        this.context = context;
        this.seats = seats;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        Seat seat = seats.get(position);
        holder.bind(seat);
    }

    @Override
    public int getItemCount() {
        return seats.size();
    }

    class SeatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeatLabel;
        View seatView;

        SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeatLabel = itemView.findViewById(R.id.tv_seat_label);
            seatView = itemView.findViewById(R.id.view_seat);
        }

        void bind(Seat seat) {
            // Chỉ hiển thị số cột, không hiển thị tên hàng để gọn
            tvSeatLabel.setText(seat.getSeatId());

            if (seat.isBooked()) {
                // Ghế đã đặt - đỏ, không click được
                seatView.setBackgroundResource(R.drawable.bg_seat_booked);
                tvSeatLabel.setTextColor(context.getColor(android.R.color.white));
                itemView.setOnClickListener(null);
                itemView.setAlpha(0.6f);
            } else if (seat.isSelected()) {
                // Ghế đang chọn - vàng
                seatView.setBackgroundResource(R.drawable.bg_seat_selected);
                tvSeatLabel.setTextColor(context.getColor(android.R.color.black));
                itemView.setAlpha(1.0f);
                itemView.setOnClickListener(v -> {
                    if (listener != null) listener.onSeatClick(seat);
                });
            } else {
                // Ghế còn trống - xanh
                seatView.setBackgroundResource(R.drawable.bg_seat_available);
                tvSeatLabel.setTextColor(context.getColor(android.R.color.white));
                itemView.setAlpha(1.0f);
                itemView.setOnClickListener(v -> {
                    if (listener != null) listener.onSeatClick(seat);
                });
            }
        }
    }
}
