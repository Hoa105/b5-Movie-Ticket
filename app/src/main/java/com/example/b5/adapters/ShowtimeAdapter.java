package com.example.b5.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.b5.R;
import com.example.b5.models.Showtime;
import com.example.b5.utils.FormatUtils;

import java.util.List;

/**
 * Adapter hiển thị danh sách suất chiếu trong RecyclerView
 */
public class ShowtimeAdapter extends RecyclerView.Adapter<ShowtimeAdapter.ShowtimeViewHolder> {

    private final Context context;
    private final List<Showtime> showtimes;
    private final OnShowtimeClickListener listener;

    public interface OnShowtimeClickListener {
        void onShowtimeClick(Showtime showtime);
    }

    public ShowtimeAdapter(Context context, List<Showtime> showtimes, OnShowtimeClickListener listener) {
        this.context = context;
        this.showtimes = showtimes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ShowtimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_showtime, parent, false);
        return new ShowtimeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShowtimeViewHolder holder, int position) {
        Showtime showtime = showtimes.get(position);
        holder.bind(showtime);
    }

    @Override
    public int getItemCount() {
        return showtimes.size();
    }

    class ShowtimeViewHolder extends RecyclerView.ViewHolder {
        TextView tvTheaterName, tvRoom, tvDate, tvTime, tvPrice, tvSeats;
        Button btnBook;

        ShowtimeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTheaterName = itemView.findViewById(R.id.tv_theater_name);
            tvRoom = itemView.findViewById(R.id.tv_room);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvSeats = itemView.findViewById(R.id.tv_seats);
            btnBook = itemView.findViewById(R.id.btn_book);
        }

        void bind(Showtime showtime) {
            tvTheaterName.setText(showtime.getTheaterName());
            tvRoom.setText("Phòng: " + showtime.getRoomName());
            tvDate.setText(showtime.getShowDate());
            tvTime.setText(showtime.getShowTime());
            tvPrice.setText(FormatUtils.formatCurrency(showtime.getPrice()));
            tvSeats.setText("Còn " + showtime.getAvailableSeats() + " ghế");

            // Vô hiệu hóa nút đặt nếu hết ghế
            boolean hasSeats = showtime.getAvailableSeats() > 0;
            btnBook.setEnabled(hasSeats);
            btnBook.setText(hasSeats ? "Đặt vé" : "Hết ghế");

            btnBook.setOnClickListener(v -> {
                if (listener != null) listener.onShowtimeClick(showtime);
            });
        }
    }
}
