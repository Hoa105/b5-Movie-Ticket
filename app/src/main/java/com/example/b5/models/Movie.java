package com.example.b5.models;

/**
 * Model Movie - ánh xạ document trong Firestore collection "movies"
 */
public class Movie {
    private String id;
    private String title;
    private String description;
    private String genre;
    private int duration;       // phút
    private String posterUrl;
    private String releaseDate; // format: "DD/MM/YYYY"
    private double rating;      // 0.0 - 10.0
    private boolean active;     // true = đang chiếu

    // Constructor rỗng bắt buộc cho Firestore
    public Movie() {}

    public Movie(String id, String title, String description, String genre,
                 int duration, String posterUrl, String releaseDate,
                 double rating, boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.genre = genre;
        this.duration = duration;
        this.posterUrl = posterUrl;
        this.releaseDate = releaseDate;
        this.rating = rating;
        this.active = active;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
