package com.example.b5.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.b5.R;
import com.example.b5.adapters.SeatAdapter;
import com.example.b5.models.Seat;
import com.example.b5.repositories.ShowtimeRepository;
import com.example.b5.utils.Constants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * SeatSelectionActivity - màn hình chọn ghế ngồi
 *
 * Nhận showtimeId từ Intent, load danh sách ghế đã đặt từ Firestore,
 * hiển thị grid ghế để user chọn, trả về danh sách ghế đã chọn.
 *
 * Quy tắc:
 * - Ghế xám đỏ = đã có người đặt, không thể chọn
 * - Ghế xanh = còn trống, có thể chọn
 * - Ghế vàng = đang được user chọn
 */
public class SeatSelectionActivity extends AppCompatActivity implements SeatAdapter.OnSeatClickListener {

    public static final String EXTRA_SELECTED_SEATS = "selected_seats";
    public static final String EXTRA_MAX_SEATS = "max_seats";
    private static final int ROWS = 8;      // Hàng A đến H
    private static final int COLS = 10;     // Cột 1 đến 10

    private RecyclerView recyclerSeats;
    private SeatAdapter seatAdapter;
    private List<Seat> seatList;
    private ProgressBar progressBar;
    private TextView tvSelected, tvLegend;
    private Button btnConfirm;

    private String showtimeId;
    private int maxSeats; // Số ghế tối đa user được chọn (= số lượng vé)
    private List<String> selectedSeatIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        showtimeId = getIntent().getStringExtra(Constants.EXTRA_SHOWTIME_ID);
        maxSeats = getIntent().getIntExtra(EXTRA_MAX_SEATS, 1);

        initViews();
        loadBookedSeats();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chọn ghế");
        }

        recyclerSeats = findViewById(R.id.recycler_seats);
        progressBar = findViewById(R.id.progress_bar);
        tvSelected = findViewById(R.id.tv_selected);
        btnConfirm = findViewById(R.id.btn_confirm_seats);

        // Grid 10 cột, mỗi cột là 1 ghế
        recyclerSeats.setLayoutManager(new GridLayoutManager(this, COLS));

        btnConfirm.setOnClickListener(v -> confirmSelection());
        updateConfirmButton();
    }

    /**
     * Load danh sách ghế đã được đặt từ Firestore
     */
    private void loadBookedSeats() {
        if (showtimeId == null) {
            buildSeatGrid(new ArrayList<>());
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_SHOWTIMES)
                .document(showtimeId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    progressBar.setVisibility(View.GONE);
                    List<String> bookedSeats = new ArrayList<>();
                    if (snapshot.exists()) {
                        List<String> fromDb = (List<String>) snapshot.get("bookedSeats");
                        if (fromDb != null) bookedSeats.addAll(fromDb);
                    }
                    buildSeatGrid(bookedSeats);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Lỗi tải thông tin ghế", Toast.LENGTH_SHORT).show();
                    buildSeatGrid(new ArrayList<>());
                });
    }

    /**
     * Xây dựng grid ghế từ A1 đến H10
     * @param bookedSeats danh sách ID ghế đã được đặt
     */
    private void buildSeatGrid(List<String> bookedSeats) {
        seatList = new ArrayList<>();
        String[] rowLabels = {"A", "B", "C", "D", "E", "F", "G", "H"};

        for (int r = 0; r < ROWS; r++) {
            for (int c = 1; c <= COLS; c++) {
                String seatId = rowLabels[r] + c;
                boolean isBooked = bookedSeats.contains(seatId);
                seatList.add(new Seat(seatId, rowLabels[r], c, isBooked));
            }
        }

        seatAdapter = new SeatAdapter(this, seatList, this);
        recyclerSeats.setAdapter(seatAdapter);
    }

    @Override
    public void onSeatClick(Seat seat) {
        if (seat.isBooked()) return; // Ghế đã đặt không thể click

        if (seat.isSelected()) {
            // Bỏ chọn ghế
            seat.setSelected(false);
            selectedSeatIds.remove(seat.getSeatId());
        } else {
            // Chọn ghế - kiểm tra chưa đủ số lượng
            if (selectedSeatIds.size() >= maxSeats) {
                Toast.makeText(this,
                        "Bạn chỉ được chọn tối đa " + maxSeats + " ghế",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            seat.setSelected(true);
            selectedSeatIds.add(seat.getSeatId());
        }

        seatAdapter.notifyDataSetChanged();
        updateConfirmButton();
    }

    private void updateConfirmButton() {
        int count = selectedSeatIds.size();
        tvSelected.setText("Đã chọn: " + count + "/" + maxSeats + " ghế  |  " +
                (count > 0 ? String.join(", ", selectedSeatIds) : "Chưa chọn ghế nào"));
        btnConfirm.setEnabled(count == maxSeats);
        btnConfirm.setText(count == maxSeats ? "Xác nhận ghế" : "Chọn đủ " + maxSeats + " ghế");
    }

    private void confirmSelection() {
        if (selectedSeatIds.size() != maxSeats) {
            Toast.makeText(this, "Vui lòng chọn đủ " + maxSeats + " ghế", Toast.LENGTH_SHORT).show();
            return;
        }

        // Trả kết quả về BookingActivity
        Intent result = new Intent();
        result.putStringArrayListExtra(EXTRA_SELECTED_SEATS, new ArrayList<>(selectedSeatIds));
        setResult(RESULT_OK, result);
        finish();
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
