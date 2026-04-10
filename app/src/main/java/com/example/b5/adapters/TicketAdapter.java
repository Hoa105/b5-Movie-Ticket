package com.example.b5.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.b5.R;
import com.example.b5.models.Ticket;
import com.example.b5.utils.Constants;
import com.example.b5.utils.FormatUtils;

import java.util.List;

/**
 * Adapter hiển thị danh sách vé đã đặt trong RecyclerView
 */
public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.TicketViewHolder> {

    private final Context context;
    private final List<Ticket> tickets;

    public TicketAdapter(Context context, List<Ticket> tickets) {
        this.context = context;
        this.tickets = tickets;
    }

    @NonNull
    @Override
    public TicketViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ticket, parent, false);
        return new TicketViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TicketViewHolder holder, int position) {
        Ticket ticket = tickets.get(position);
        holder.bind(ticket);
    }

    @Override
    public int getItemCount() {
        return tickets.size();
    }

    class TicketViewHolder extends RecyclerView.ViewHolder {
        TextView tvMovieTitle, tvTheaterName, tvDateTime, tvQuantity, tvTotalPrice, tvStatus;

        TicketViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMovieTitle = itemView.findViewById(R.id.tv_movie_title);
            tvTheaterName = itemView.findViewById(R.id.tv_theater_name);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvQuantity = itemView.findViewById(R.id.tv_quantity);
            tvTotalPrice = itemView.findViewById(R.id.tv_total_price);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }

        void bind(Ticket ticket) {
            tvMovieTitle.setText(ticket.getMovieTitle());
            tvTheaterName.setText(ticket.getTheaterName());
            tvDateTime.setText(ticket.getShowDate() + " | " + ticket.getShowTime());
            tvQuantity.setText(ticket.getQuantity() + " vé");
            tvTotalPrice.setText(FormatUtils.formatCurrency(ticket.getTotalPrice()));

            // Hiển thị trạng thái vé với màu sắc phù hợp
            String status = ticket.getStatus();
            tvStatus.setText(getStatusLabel(status));
            tvStatus.setTextColor(getStatusColor(status));
        }

        private String getStatusLabel(String status) {
            if (status == null) return "Không rõ";
            switch (status) {
                case Constants.STATUS_BOOKED: return "Đã đặt";
                case Constants.STATUS_CANCELLED: return "Đã hủy";
                case Constants.STATUS_USED: return "Đã dùng";
                default: return status;
            }
        }

        private int getStatusColor(String status) {
            if (status == null) return Color.GRAY;
            switch (status) {
                case Constants.STATUS_BOOKED: return context.getColor(R.color.colorStatusBooked);
                case Constants.STATUS_CANCELLED: return context.getColor(R.color.colorStatusCancelled);
                default: return Color.GRAY;
            }
        }
    }
}
