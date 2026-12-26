package com.donkeymonkey.haki;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    private final SharedPreferences preferences;

    public Prefs(Context context) {
        preferences = context.getSharedPreferences("haki", Context.MODE_PRIVATE);
    }

    public int scale() { return preferences.getInt("scale", 1); }
    public void scale(int value) { preferences.edit().putInt("scale", value).apply(); }
    public float rate() { return preferences.getFloat("rate", 0.85f); }
    public void rate(float value) { preferences.edit().putFloat("rate", value).apply(); }
    public int pauseAfter() { return preferences.getInt("pause", 5); }
    public void pauseAfter(int value) { preferences.edit().putInt("pause", value).apply(); }
    public boolean autoUpdate() { return preferences.getBoolean("auto", true); }
    public void autoUpdate(boolean value) { preferences.edit().putBoolean("auto", value).apply(); }
    public boolean wifiOnly() { return preferences.getBoolean("wifi", true); }
    public void wifiOnly(boolean value) { preferences.edit().putBoolean("wifi", value).apply(); }
    public boolean welcomed() { return preferences.getBoolean("welcomed", false); }
    public void welcomed(boolean value) { preferences.edit().putBoolean("welcomed", value).apply(); }
    public long lastCheck() { return preferences.getLong("check", 0L); }
    public void lastCheck(long value) { preferences.edit().putLong("check", value).apply(); }
    public String etag() { return preferences.getString("etag", ""); }
    public void etag(String value) { preferences.edit().putString("etag", value).apply(); }
    public String note() { return preferences.getString("note", "الحصة محفوظة على الجهاز. النت بس للتحديث."); }
    public void note(String value) { preferences.edit().putString("note", value).apply(); }
    public int reviewed() { return preferences.getInt("reviewed", 0); }
    public int streak() { return preferences.getInt("streak", 0); }

    public void touchStreak() {
        String today = Db.today();
        String last = preferences.getString("day", "");
        int streak = preferences.getInt("streak", 0);
        if (!today.equals(last)) {
            CalendarBridge yesterday = new CalendarBridge();
            streak = last.equals(yesterday.yesterday()) ? streak + 1 : 1;
        }
        preferences.edit().putString("day", today).putInt("streak", streak).putInt("reviewed", preferences.getInt("reviewed", 0) + 1).apply();
    }

    public void resetProgress() {
        preferences.edit().putInt("reviewed", 0).putInt("streak", 0).putString("day", "").apply();
    }

    public static final class CalendarBridge {
        public String yesterday() {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -1);
            return calendar.get(java.util.Calendar.YEAR) + "-" + (calendar.get(java.util.Calendar.MONTH) + 1) + "-" + calendar.get(java.util.Calendar.DAY_OF_MONTH);
        }
    }
}
