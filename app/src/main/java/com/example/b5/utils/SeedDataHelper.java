package com.example.b5.utils;

import android.util.Log;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

/**
 * Helper thêm dữ liệu mẫu vào Firestore
 *
 * CÁCH DÙNG:
 * Gọi SeedDataHelper.seedAll() một lần duy nhất khi cần thêm dữ liệu mẫu.
 * Ví dụ gọi từ SplashActivity hoặc từ màn hình debug.
 *
 * SAU KHI SEED XONG: xóa hoặc comment lời gọi đi để tránh tạo trùng dữ liệu.
 *
 * DỮ LIỆU MẪU:
 * - 5 phim: Avengers, Batman, Spider-Man, Interstellar, Inception
 * - 3 rạp: CGV Vincom, Lotte Cinema, Galaxy Cinema
 * - 9 suất chiếu phân bổ theo phim + rạp
 */
public class SeedDataHelper {

    private static final String TAG = "SeedData";
    private static final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Thêm phim test + suất chiếu 12:07 ngày 10/04/2026 */
    public static void addTestMovie() {
        // Thêm phim
        Map<String, Object> movie = new HashMap<>();
        movie.put("id", "movie_test");
        movie.put("title", "Dune: Part Two");
        movie.put("description", "Paul Atreides hợp nhất với người Fremen để trả thù những kẻ đã phá hủy gia đình anh, đồng thời đối mặt với số phận trở thành người cứu thế.");
        movie.put("genre", "Khoa học viễn tưởng / Phiêu lưu");
        movie.put("duration", 166);
        movie.put("posterUrl", "https://upload.wikimedia.org/wikipedia/en/5/52/Dune_Part_Two_poster.jpg");
        movie.put("releaseDate", "01/03/2024");
        movie.put("rating", 8.5);
        movie.put("active", true);

        db.collection(Constants.COLLECTION_MOVIES).document("movie_test").set(movie)
                .addOnSuccessListener(unused -> Log.d(TAG, "Test movie added"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to add test movie", e));

        // Suất chiếu = 52 phút kể từ bây giờ → alarm fire sau 2 phút (52 - 50 = 2)
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MINUTE, 52);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        String showDate = String.format("%02d/%02d/%04d",
                cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR));
        String showTime = String.format("%02d:%02d",
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE));

        Map<String, Object> showtime = new HashMap<>();
        showtime.put("id", "st_test");
        showtime.put("movieId", "movie_test");
        showtime.put("theaterId", "theater_cgv");
        showtime.put("theaterName", "CGV Vincom Center");
        showtime.put("roomName", "Cinema 1");
        showtime.put("showDate", showDate);
        showtime.put("showTime", showTime);
        showtime.put("startTimestamp", new Timestamp(cal.getTime()));
        showtime.put("price", 90000.0);
        showtime.put("availableSeats", 50);

        db.collection(Constants.COLLECTION_SHOWTIMES).document("st_test").set(showtime)
                .addOnSuccessListener(unused -> Log.d(TAG, "Test showtime added"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to add test showtime", e));
    }

    /** Cập nhật suất chiếu st_9 để test notification (12:00 ngày 10/04/2026) */
    public static void updateShowtimeForTest() {
        Calendar cal = Calendar.getInstance();
        cal.set(2026, Calendar.APRIL, 10, 12, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);

        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("showDate", "10/04/2026");
        updates.put("showTime", "12:00");
        updates.put("startTimestamp", new com.google.firebase.Timestamp(cal.getTime()));

        db.collection(Constants.COLLECTION_SHOWTIMES).document("st_9")
                .update(updates)
                .addOnSuccessListener(unused -> Log.d(TAG, "st_9 updated for test"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to update st_9", e));
    }

    public static void updatePosterUrls() {
        Map<String, String> posterUrls = new HashMap<>();
        posterUrls.put("movie_avengers", "https://upload.wikimedia.org/wikipedia/en/0/0d/Avengers_Endgame_official_poster.jpg");
        posterUrls.put("movie_batman", "https://upload.wikimedia.org/wikipedia/en/6/6e/The_Batman_%28film%29_poster.jpg");
        posterUrls.put("movie_spiderman", "https://upload.wikimedia.org/wikipedia/en/0/00/Spider-Man_No_Way_Home_official_poster.jpg");
        posterUrls.put("movie_interstellar", "https://upload.wikimedia.org/wikipedia/en/b/bc/Interstellar_film_poster.jpg");
        posterUrls.put("movie_inception", "https://upload.wikimedia.org/wikipedia/en/2/2e/Inception_%282010%29_theatrical_poster.jpg");

        for (Map.Entry<String, String> entry : posterUrls.entrySet()) {
            db.collection(Constants.COLLECTION_MOVIES).document(entry.getKey())
                    .update("posterUrl", entry.getValue())
                    .addOnSuccessListener(unused -> Log.d(TAG, "posterUrl updated: " + entry.getKey()))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to update posterUrl: " + entry.getKey(), e));
        }
    }

    public static void seedAll() {
        seedMovies();
        seedTheaters();
        // Seed showtimes sau khi theaters đã tạo
        // (Trong thực tế nên dùng batch write hoặc transaction)
        seedShowtimes();
        Log.d(TAG, "Seed data started. Check Firestore console.");
    }

    private static void seedMovies() {
        String[][] movies = {
            // id, title, description, genre, duration, posterUrl, releaseDate, rating
            {
                "movie_avengers",
                "Avengers: Endgame",
                "Sau những sự kiện tàn khốc do Thanos gây ra, các siêu anh hùng Avengers quyết tâm thực hiện một nhiệm vụ cuối cùng để cứu vũ trụ và đưa những người thân yêu trở về.",
                "Hành động / Phiêu lưu",
                "181",
                "https://upload.wikimedia.org/wikipedia/en/0/0d/Avengers_Endgame_official_poster.jpg",
                "24/04/2019",
                "8.4"
            },
            {
                "movie_batman",
                "The Batman",
                "Batman bước vào năm thứ hai trong vai trò Người Dơi và phải đối mặt với tên tội phạm nguy hiểm Riddler đang gieo rắc kinh hoàng khắp Gotham City.",
                "Hành động / Tội phạm",
                "176",
                "https://upload.wikimedia.org/wikipedia/en/6/6e/The_Batman_%28film%29_poster.jpg",
                "04/03/2022",
                "7.8"
            },
            {
                "movie_spiderman",
                "Spider-Man: No Way Home",
                "Peter Parker nhờ Doctor Strange giúp xóa bỏ danh tính Spider-Man, nhưng phép thuật bị sai khiến mở ra đa vũ trụ với những kẻ thù nguy hiểm.",
                "Hành động / Khoa học viễn tưởng",
                "148",
                "https://upload.wikimedia.org/wikipedia/en/0/00/Spider-Man_No_Way_Home_official_poster.jpg",
                "17/12/2021",
                "8.2"
            },
            {
                "movie_interstellar",
                "Interstellar",
                "Một nhóm phi hành gia vượt qua lỗ sâu để tìm kiếm ngôi nhà mới cho nhân loại khi Trái Đất đang dần trở nên không thể sinh sống được.",
                "Khoa học viễn tưởng / Kịch tính",
                "169",
                "https://upload.wikimedia.org/wikipedia/en/b/bc/Interstellar_film_poster.jpg",
                "07/11/2014",
                "8.7"
            },
            {
                "movie_inception",
                "Inception",
                "Dom Cobb là một tên trộm tài ba có khả năng đánh cắp bí mật từ tiềm thức của người khác trong giấc mơ. Anh được giao nhiệm vụ cấy ghép ý tưởng vào tâm trí mục tiêu.",
                "Hành động / Khoa học viễn tưởng",
                "148",
                "https://upload.wikimedia.org/wikipedia/en/2/2e/Inception_%282010%29_theatrical_poster.jpg",
                "22/07/2010",
                "8.8"
            }
        };

        for (String[] m : movies) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", m[0]);
            data.put("title", m[1]);
            data.put("description", m[2]);
            data.put("genre", m[3]);
            data.put("duration", Integer.parseInt(m[4]));
            data.put("posterUrl", m[5]);
            data.put("releaseDate", m[6]);
            data.put("rating", Double.parseDouble(m[7]));
            data.put("active", true);

            db.collection(Constants.COLLECTION_MOVIES).document(m[0]).set(data)
                    .addOnSuccessListener(unused -> Log.d(TAG, "Movie added: " + m[1]))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to add movie: " + m[1], e));
        }
    }

    private static void seedTheaters() {
        Object[][] theaters = {
            {"theater_cgv", "CGV Vincom Center", "72 Lê Thánh Tôn, Bến Nghé, Quận 1", "TP.HCM", "1900 6017"},
            {"theater_lotte", "Lotte Cinema Cantavil", "Cantavil An Phú, Quận 2", "TP.HCM", "1900 6116"},
            {"theater_galaxy", "Galaxy Cinema Nguyễn Du", "116 Nguyễn Du, Quận 1", "TP.HCM", "1900 2224"}
        };

        for (Object[] t : theaters) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", t[0]);
            data.put("name", t[1]);
            data.put("address", t[2]);
            data.put("city", t[3]);
            data.put("phone", t[4]);

            db.collection(Constants.COLLECTION_THEATERS).document((String) t[0]).set(data)
                    .addOnSuccessListener(unused -> Log.d(TAG, "Theater added: " + t[1]))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to add theater", e));
        }
    }

    private static void seedShowtimes() {
        // Tạo timestamps cho các buổi chiếu trong tuần tới
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 1); // ngày mai

        // Format ngày
        String tomorrow = String.format("%02d/%02d/%04d",
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.YEAR));

        cal.add(Calendar.DAY_OF_YEAR, 1);
        String dayAfter = String.format("%02d/%02d/%04d",
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.YEAR));

        // 9 suất chiếu mẫu
        Object[][] showtimes = {
            // id, movieId, theaterId, theaterName, room, date, time, price, seats
            {"st_1", "movie_avengers", "theater_cgv", "CGV Vincom Center", "Cinema 1", tomorrow, "10:00", 90000, 50},
            {"st_2", "movie_avengers", "theater_lotte", "Lotte Cinema Cantavil", "Hall A", tomorrow, "14:30", 95000, 40},
            {"st_3", "movie_avengers", "theater_cgv", "CGV Vincom Center", "Cinema 2", dayAfter, "19:30", 100000, 60},
            {"st_4", "movie_batman", "theater_cgv", "CGV Vincom Center", "Cinema 3", tomorrow, "11:00", 85000, 45},
            {"st_5", "movie_batman", "theater_galaxy", "Galaxy Cinema Nguyễn Du", "Phòng 2", dayAfter, "16:00", 80000, 35},
            {"st_6", "movie_spiderman", "theater_lotte", "Lotte Cinema Cantavil", "Hall B", tomorrow, "09:00", 90000, 55},
            {"st_7", "movie_spiderman", "theater_galaxy", "Galaxy Cinema Nguyễn Du", "Phòng 1", dayAfter, "20:00", 95000, 30},
            {"st_8", "movie_interstellar", "theater_cgv", "CGV Vincom Center", "IMAX", tomorrow, "18:00", 120000, 80},
            {"st_9", "movie_inception", "theater_galaxy", "Galaxy Cinema Nguyễn Du", "Phòng 3", dayAfter, "13:00", 85000, 42}
        };

        for (Object[] s : showtimes) {
            // Tạo timestamp từ ngày + giờ
            Calendar showCal = Calendar.getInstance();
            String[] timeParts = ((String) s[6]).split(":");
            showCal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
            showCal.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
            showCal.set(Calendar.SECOND, 0);

            Map<String, Object> data = new HashMap<>();
            data.put("id", s[0]);
            data.put("movieId", s[1]);
            data.put("theaterId", s[2]);
            data.put("theaterName", s[3]);
            data.put("roomName", s[4]);
            data.put("showDate", s[5]);
            data.put("showTime", s[6]);
            data.put("startTimestamp", new Timestamp(showCal.getTime()));
            data.put("price", ((Number) s[7]).doubleValue());
            data.put("availableSeats", s[8]);

            db.collection(Constants.COLLECTION_SHOWTIMES).document((String) s[0]).set(data)
                    .addOnSuccessListener(unused -> Log.d(TAG, "Showtime added: " + s[0]))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to add showtime: " + s[0], e));
        }
    }
}
