package com.example.b5.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.b5.R;
import com.example.b5.models.Movie;
import com.example.b5.repositories.MovieRepository;
import com.example.b5.utils.Constants;
import com.example.b5.utils.FormatUtils;

/**
 * MovieDetailActivity - màn hình chi tiết phim
 * Nhận movieId từ Intent, load từ Firestore rồi hiển thị
 */
public class MovieDetailActivity extends AppCompatActivity {

    private ImageView imgPoster;
    private TextView tvTitle, tvGenre, tvDuration, tvRating, tvReleaseDate, tvDescription;
    private Button btnViewShowtimes;
    private ProgressBar progressBar;

    private MovieRepository movieRepository;
    private String movieId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        movieRepository = new MovieRepository();
        movieId = getIntent().getStringExtra(Constants.EXTRA_MOVIE_ID);

        initViews();

        if (movieId != null && !movieId.isEmpty()) {
            loadMovieDetail();
        } else {
            Toast.makeText(this, "Không tìm thấy phim", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }

        imgPoster = findViewById(R.id.img_poster);
        tvTitle = findViewById(R.id.tv_title);
        tvGenre = findViewById(R.id.tv_genre);
        tvDuration = findViewById(R.id.tv_duration);
        tvRating = findViewById(R.id.tv_rating);
        tvReleaseDate = findViewById(R.id.tv_release_date);
        tvDescription = findViewById(R.id.tv_description);
        btnViewShowtimes = findViewById(R.id.btn_view_showtimes);
        progressBar = findViewById(R.id.progress_bar);

        btnViewShowtimes.setOnClickListener(v -> openShowtimes());
    }

    private void loadMovieDetail() {
        progressBar.setVisibility(View.VISIBLE);

        movieRepository.getMovieById(movieId, new MovieRepository.OnMovieListener() {
            @Override
            public void onSuccess(Movie movie) {
                progressBar.setVisibility(View.GONE);
                if (movie != null) {
                    displayMovie(movie);
                } else {
                    Toast.makeText(MovieDetailActivity.this, "Phim không tồn tại", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MovieDetailActivity.this,
                        "Lỗi tải thông tin phim: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayMovie(Movie movie) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(movie.getTitle());
        }

        tvTitle.setText(movie.getTitle());
        tvGenre.setText("Thể loại: " + movie.getGenre());
        tvDuration.setText("Thời lượng: " + FormatUtils.formatDuration(movie.getDuration()));
        tvRating.setText("Đánh giá: " + FormatUtils.formatRating(movie.getRating()));
        tvReleaseDate.setText("Ngày ra mắt: " + movie.getReleaseDate());
        tvDescription.setText(movie.getDescription());

        Glide.with(this)
                .load(movie.getPosterUrl())
                .placeholder(R.drawable.ic_movie_placeholder)
                .error(R.drawable.ic_movie_placeholder)
                .into(imgPoster);
    }

    private void openShowtimes() {
        Intent intent = new Intent(this, ShowtimeActivity.class);
        intent.putExtra(Constants.EXTRA_MOVIE_ID, movieId);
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
