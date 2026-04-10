package com.example.b5.utils;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Tiện ích format dữ liệu hiển thị
 */
public class FormatUtils {

    /**
     * Format tiền tệ VNĐ
     * Ví dụ: 85000 -> "85.000 đ"
     */
    public static String formatCurrency(double amount) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        return formatter.format((long) amount) + " đ";
    }

    /**
     * Format thời lượng phim
     * Ví dụ: 148 -> "2 giờ 28 phút"
     */
    public static String formatDuration(int minutes) {
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (hours > 0) {
            return hours + " giờ " + mins + " phút";
        }
        return mins + " phút";
    }

    /**
     * Format rating
     * Ví dụ: 8.5 -> "8.5/10"
     */
    public static String formatRating(double rating) {
        return String.format(Locale.US, "%.1f/10", rating);
    }
}
