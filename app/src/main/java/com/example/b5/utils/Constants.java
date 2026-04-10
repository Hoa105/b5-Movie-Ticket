package com.example.b5.utils;

/**
 * Hằng số dùng chung trong toàn app
 */
public class Constants {
    // Firestore collection names
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_MOVIES = "movies";
    public static final String COLLECTION_THEATERS = "theaters";
    public static final String COLLECTION_SHOWTIMES = "showtimes";
    public static final String COLLECTION_TICKETS = "tickets";

    // Intent extra keys
    public static final String EXTRA_MOVIE_ID = "movie_id";
    public static final String EXTRA_SHOWTIME_ID = "showtime_id";
    public static final String EXTRA_THEATER_ID = "theater_id";

    // Ticket status
    public static final String STATUS_BOOKED = "booked";
    public static final String STATUS_CANCELLED = "cancelled";
    public static final String STATUS_USED = "used";

    // Notification
    public static final String NOTIFICATION_CHANNEL_ID = "movie_reminder_channel";
    public static final int NOTIFICATION_ID = 1001;

    // SharedPreferences
    public static final String PREF_NAME = "MovieTicketPrefs";
}
