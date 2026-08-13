package com.page.aweryes.albummaker.config;

public enum TimeRange {
    MORNING,    // 06:00 - 11:59
    AFTERNOON,  // 12:00 - 17:59
    EVENING,    // 18:00 - 21:59
    NIGHT;      // 22:00 - 05:59

    public static TimeRange forHour(int hour24) {
        if (hour24 >= 6 && hour24 < 12) return MORNING;
        if (hour24 >= 12 && hour24 < 18) return AFTERNOON;
        if (hour24 >= 18 && hour24 < 22) return EVENING;
        return NIGHT; // 22, 23, 0, 1, 2, 3, 4, 5
    }
}
