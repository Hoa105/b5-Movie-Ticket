package com.example.b5.repositories;

import com.example.b5.models.Movie;
import com.example.b5.utils.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository lấy dữ liệu phim từ Firestore
 */
public class MovieRepository {
    private final FirebaseFirestore db;

    public MovieRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Lấy danh sách phim đang chiếu (active = true)
     */
    public void getActiveMovies(OnMoviesListener listener) {
        db.collection(Constants.COLLECTION_MOVIES)
                .whereEqualTo("active", true)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Movie> movies = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Movie movie = doc.toObject(Movie.class);
                        movie.setId(doc.getId());
                        movies.add(movie);
                    }
                    listener.onSuccess(movies);
                })
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Lấy chi tiết một phim theo ID
     */
    public void getMovieById(String movieId, OnMovieListener listener) {
        db.collection(Constants.COLLECTION_MOVIES)
                .document(movieId)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Movie movie = snapshot.toObject(Movie.class);
                        if (movie != null) movie.setId(snapshot.getId());
                        listener.onSuccess(movie);
                    } else {
                        listener.onSuccess(null);
                    }
                })
                .addOnFailureListener(listener::onFailure);
    }

    public interface OnMoviesListener {
        void onSuccess(List<Movie> movies);
        void onFailure(Exception e);
    }

    public interface OnMovieListener {
        void onSuccess(Movie movie);
        void onFailure(Exception e);
    }
}
