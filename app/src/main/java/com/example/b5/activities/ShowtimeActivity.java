package com.example.b5.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.b5.R;
import com.example.b5.adapters.ShowtimeAdapter;
import com.example.b5.models.Showtime;
import com.example.b5.repositories.ShowtimeRepository;
import com.example.b5.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * ShowtimeActivity - màn hình xem và chọn suất chiếu
 * Nhận movieId từ Intent, load danh sách suất chiếu từ Firestore
 */
public class ShowtimeActivity extends AppCompatActivity implements ShowtimeAdapter.OnShowtimeClickListener {

    private RecyclerView recyclerView;
    private ShowtimeAdapter adapter;
    private List<Showtime> showtimeList;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private ShowtimeRepository showtimeRepository;
    private String movieId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_showtime);

        showtimeRepository = new ShowtimeRepository();
        movieId = getIntent().getStringExtra(Constants.EXTRA_MOVIE_ID);

        initViews();

        if (movieId != null && !movieId.isEmpty()) {
            loadShowtimes();
        } else {
            Toast.makeText(this, "Lỗi: Không có thông tin phim", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chọn suất chiếu");
        }

        recyclerView = findViewById(R.id.recycler_showtimes);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);

        showtimeList = new ArrayList<>();
        adapter = new ShowtimeAdapter(this, showtimeList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadShowtimes() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        showtimeRepository.getShowtimesByMovie(movieId, new ShowtimeRepository.OnShowtimesListener() {
            @Override
            public void onSuccess(List<Showtime> showtimes) {
                progressBar.setVisibility(View.GONE);
                showtimeList.clear();
                showtimeList.addAll(showtimes);
                adapter.notifyDataSetChanged();

                if (showtimes.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ShowtimeActivity.this,
                        "Lỗi tải lịch chiếu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onShowtimeClick(Showtime showtime) {
        // Kiểm tra còn ghế không
        if (showtime.getAvailableSeats() <= 0) {
            Toast.makeText(this, getString(R.string.error_no_seats), Toast.LENGTH_SHORT).show();
            return;
        }

        // Chuyển sang màn hình đặt vé, truyền showtimeId
        Intent intent = new Intent(this, BookingActivity.class);
        intent.putExtra(Constants.EXTRA_MOVIE_ID, movieId);
        intent.putExtra(Constants.EXTRA_SHOWTIME_ID, showtime.getId());
        startActivity(intent);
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
