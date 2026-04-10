package com.example.b5.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.b5.R;
import com.example.b5.adapters.SeatAdapter;
import com.example.b5.models.Movie;
import com.example.b5.models.Seat;
import com.example.b5.models.Showtime;
import com.example.b5.models.Ticket;
import com.example.b5.repositories.AuthRepository;
import com.example.b5.repositories.MovieRepository;
import com.example.b5.repositories.ShowtimeRepository;
import com.example.b5.repositories.TicketRepository;
import com.example.b5.utils.Constants;
import com.example.b5.utils.FormatUtils;
import com.example.b5.utils.NotificationHelper;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * BookingActivity - màn hình đặt vé tích hợp chọn ghế trực tiếp
 *
 * Luồng:
 * 1. Load thông tin phim + suất chiếu
 * 2. Load danh sách ghế đã đặt từ Firestore
 * 3. Hiển thị grid ghế ngay trên màn hình
 * 4. User bấm chọn ghế (vàng), ghế đỏ = đã đặt, xanh = còn trống
 * 5. Tổng tiền tự cập nhật theo số ghế chọn
 * 6. Bấm "Đặt vé" → xác nhận → lưu Firestore
 */
public class BookingActivity extends AppCompatActivity implements SeatAdapter.OnSeatClickListener {

    private static final int COLS = 10; // 10 ghế mỗi hàng

    // Info views
    private TextView tvMovieTitle, tvTheaterName, tvRoom, tvDate, tvTime, tvPrice;
    // Seat & summary views
    private RecyclerView recyclerSeats;
    private SeatAdapter seatAdapter;
    private List<Seat> seatList = new ArrayList<>();
    private TextView tvSeatSummary, tvTotalPrice;
    private Button btnConfirm;
    private ProgressBar progressBar;

    // Repositories
    private MovieRepository movieRepository;
    private ShowtimeRepository showtimeRepository;
    private TicketRepository ticketRepository;
    private AuthRepository authRepository;

    // Data
    private String movieId, showtimeId;
    private Movie currentMovie;
    private Showtime currentShowtime;
    private List<String> selectedSeats = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        movieRepository    = new MovieRepository();
        showtimeRepository = new ShowtimeRepository();
        ticketRepository   = new TicketRepository();
        authRepository     = new AuthRepository();

        movieId    = getIntent().getStringExtra(Constants.EXTRA_MOVIE_ID);
        showtimeId = getIntent().getStringExtra(Constants.EXTRA_SHOWTIME_ID);

        initViews();
        loadData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.booking));
        }

        tvMovieTitle  = findViewById(R.id.tv_movie_title);
        tvTheaterName = findViewById(R.id.tv_theater_name);
        tvRoom        = findViewById(R.id.tv_room);
        tvDate        = findViewById(R.id.tv_date);
        tvTime        = findViewById(R.id.tv_time);
        tvPrice       = findViewById(R.id.tv_price);
        tvSeatSummary = findViewById(R.id.tv_seat_summary);
        tvTotalPrice  = findViewById(R.id.tv_total_price);
        btnConfirm    = findViewById(R.id.btn_confirm);
        progressBar   = findViewById(R.id.progress_bar);
        recyclerSeats = findViewById(R.id.recycler_seats);

        // Grid 10 cột, mỗi ô là 1 ghế
        recyclerSeats.setLayoutManager(new GridLayoutManager(this, COLS));
        // Tắt scroll của RecyclerView vì nằm trong ScrollView
        recyclerSeats.setNestedScrollingEnabled(false);

        btnConfirm.setOnClickListener(v -> showConfirmDialog());
        updateSummary();
    }

    private void loadData() {
        if (movieId == null || showtimeId == null) {
            Toast.makeText(this, "Thiếu thông tin đặt vé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnConfirm.setEnabled(false);

        // Load movie info
        movieRepository.getMovieById(movieId, new MovieRepository.OnMovieListener() {
            @Override
            public void onSuccess(Movie movie) {
                currentMovie = movie;
                checkAllLoaded();
            }
            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(BookingActivity.this,
                        "Lỗi tải thông tin phim", Toast.LENGTH_SHORT).show();
            }
        });

        // Load showtime info
        showtimeRepository.getShowtimeById(showtimeId, new ShowtimeRepository.OnShowtimeListener() {
            @Override
            public void onSuccess(Showtime showtime) {
                currentShowtime = showtime;
                checkAllLoaded();
            }
            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(BookingActivity.this,
                        "Lỗi tải suất chiếu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Chờ cả movie lẫn showtime load xong thì load danh sách ghế */
    private void checkAllLoaded() {
        if (currentMovie == null || currentShowtime == null) return;

        // Load bookedSeats từ Firestore rồi build grid
        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_SHOWTIMES)
                .document(showtimeId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    progressBar.setVisibility(View.GONE);
                    List<String> booked = new ArrayList<>();
                    if (snapshot.exists()) {
                        List<String> fromDb = (List<String>) snapshot.get("bookedSeats");
                        if (fromDb != null) booked.addAll(fromDb);
                    }
                    displayInfo();
                    buildSeatGrid(booked);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    displayInfo();
                    buildSeatGrid(new ArrayList<>()); // Hiển thị grid dù không load được
                });
    }

    private void displayInfo() {
        tvMovieTitle.setText(currentMovie.getTitle());
        tvTheaterName.setText(currentShowtime.getTheaterName());
        tvRoom.setText("Phòng: " + currentShowtime.getRoomName());
        tvDate.setText("Ngày: " + currentShowtime.getShowDate());
        tvTime.setText("Giờ: " + currentShowtime.getShowTime());
        tvPrice.setText("Giá/ghế: " + FormatUtils.formatCurrency(currentShowtime.getPrice()));
    }

    /**
     * Tạo grid 80 ghế: hàng A-H, cột 1-10
     * @param bookedSeats danh sách ghế ID đã có người đặt
     */
    private void buildSeatGrid(List<String> bookedSeats) {
        seatList.clear();
        String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H"};
        for (String row : rows) {
            for (int col = 1; col <= COLS; col++) {
                String id = row + col;
                seatList.add(new Seat(id, row, col, bookedSeats.contains(id)));
            }
        }
        seatAdapter = new SeatAdapter(this, seatList, this);
        recyclerSeats.setAdapter(seatAdapter);
    }

    /** Callback từ SeatAdapter khi user bấm vào 1 ghế */
    @Override
    public void onSeatClick(Seat seat) {
        if (seat.isBooked()) return;

        if (seat.isSelected()) {
            seat.setSelected(false);
            selectedSeats.remove(seat.getSeatId());
        } else {
            seat.setSelected(true);
            selectedSeats.add(seat.getSeatId());
        }

        seatAdapter.notifyDataSetChanged();
        updateSummary();
    }

    /** Cập nhật dòng tóm tắt ghế đã chọn và tổng tiền */
    private void updateSummary() {
        int count = selectedSeats.size();
        if (count == 0) {
            tvSeatSummary.setText("Chưa chọn ghế nào");
            tvTotalPrice.setText("Tổng tiền: 0 đ");
            btnConfirm.setEnabled(false);
        } else {
            tvSeatSummary.setText(count + " ghế: " + String.join(", ", selectedSeats));
            if (currentShowtime != null) {
                double total = count * currentShowtime.getPrice();
                tvTotalPrice.setText("Tổng tiền: " + FormatUtils.formatCurrency(total));
            }
            btnConfirm.setEnabled(true);
        }
    }

    private void showConfirmDialog() {
        if (currentMovie == null || currentShowtime == null || selectedSeats.isEmpty()) return;

        double total = selectedSeats.size() * currentShowtime.getPrice();
        String msg = "Phim: " + currentMovie.getTitle() + "\n"
                + "Rạp: " + currentShowtime.getTheaterName() + "\n"
                + "Ngày giờ: " + currentShowtime.getShowDate()
                + " " + currentShowtime.getShowTime() + "\n"
                + "Ghế: " + String.join(", ", selectedSeats) + "\n"
                + "Số vé: " + selectedSeats.size() + "\n"
                + "Tổng tiền: " + FormatUtils.formatCurrency(total);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.booking_confirm_msg))
                .setMessage(msg)
                .setPositiveButton(getString(R.string.confirm), (d, w) -> confirmBooking())
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void confirmBooking() {
        if (!authRepository.isLoggedIn()) {
            Toast.makeText(this, "Vui lòng đăng nhập để đặt vé", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentShowtime.getAvailableSeats() < selectedSeats.size()) {
            Toast.makeText(this, getString(R.string.error_no_seats), Toast.LENGTH_SHORT).show();
            return;
        }

        String userId  = authRepository.getCurrentUser().getUid();
        int quantity   = selectedSeats.size();
        double total   = quantity * currentShowtime.getPrice();

        Ticket ticket = new Ticket(
                userId,
                currentMovie.getId(), currentMovie.getTitle(),
                currentShowtime.getTheaterId(), currentShowtime.getTheaterName(),
                currentShowtime.getId(),
                currentShowtime.getShowDate(), currentShowtime.getShowTime(),
                quantity, total, Constants.STATUS_BOOKED, Timestamp.now()
        );
        ticket.setSelectedSeats(new ArrayList<>(selectedSeats));

        progressBar.setVisibility(View.VISIBLE);
        btnConfirm.setEnabled(false);

        ticketRepository.bookTicket(ticket, new TicketRepository.OnTicketListener() {
            @Override
            public void onSuccess(Ticket saved) {
                // Cập nhật Firestore: giảm ghế trống + đánh dấu ghế đã đặt
                showtimeRepository.decreaseAvailableSeats(showtimeId, quantity);
                showtimeRepository.addBookedSeats(showtimeId, selectedSeats);

                // Hiện thông báo nhắc giờ chiếu ngay sau khi đặt vé thành công
                try {
                    String title = "Nhắc giờ chiếu: " + currentMovie.getTitle();
                    String message = "Phim bắt đầu lúc " + currentShowtime.getShowTime()
                            + " tại " + currentShowtime.getTheaterName()
                            + ". Nhớ đến đúng giờ nhé!";
                    NotificationHelper.showMovieReminder(BookingActivity.this, title, message);
                } catch (Exception ex) {
                    android.util.Log.e("BookingActivity", "Lỗi hiện notification: " + ex.getMessage(), ex);
                }

                progressBar.setVisibility(View.GONE);
                Toast.makeText(BookingActivity.this,
                        getString(R.string.booking_success), Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(BookingActivity.this, MyTicketsActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                btnConfirm.setEnabled(true);
                Toast.makeText(BookingActivity.this,
                        "Đặt vé thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
