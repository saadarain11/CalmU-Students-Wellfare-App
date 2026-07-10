package com.example.assigment_app;

import android.content.Context;
import android.content.SharedPreferences;

// This is a tiny helper class that saves the Today page's prototype data
// using SharedPreferences (simple key/value storage built into Android).
// It is NOT a real database - it just remembers a few values on the
// device so the Today screen, Mood Tracker, Mood Detail, and Breathing
// screens can all read/write the same simple state and stay in sync.
public class TodayPrototypeStore {

    private static final String PREFS_NAME = "calmu_today_prototype";

    private static final String KEY_MOOD_EMOJI = "mood_emoji";
    private static final String KEY_MOOD_LABEL = "mood_label";
    private static final String KEY_MOOD_CATEGORY = "mood_category";

    private static final String KEY_SLEEP_SUMMARY = "sleep_summary";

    private static final String KEY_TASK_STATUS_PREFIX = "task_status_";

    // The 3 possible states a Today Focus task can be in.
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_SKIPPED = "skipped";
    public static final String STATUS_COMPLETED = "completed";

    private final SharedPreferences prefs;

    public TodayPrototypeStore(Context context) {
        // getApplicationContext() is used so this still works safely even
        // if it outlives the Activity that created it.
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ---- Mood ----

    public boolean hasLoggedMood() {
        return prefs.contains(KEY_MOOD_LABEL);
    }

    public String getMoodEmoji(String fallback) {
        return prefs.getString(KEY_MOOD_EMOJI, fallback);
    }

    public String getMoodLabel(String fallback) {
        return prefs.getString(KEY_MOOD_LABEL, fallback);
    }

    public String getMoodCategory(String fallback) {
        return prefs.getString(KEY_MOOD_CATEGORY, fallback);
    }

    public void saveMood(String emoji, String label, String category) {
        prefs.edit()
                .putString(KEY_MOOD_EMOJI, emoji)
                .putString(KEY_MOOD_LABEL, label)
                .putString(KEY_MOOD_CATEGORY, category)
                .apply();
    }

    // ---- Sleep ----

    public boolean hasLoggedSleep() {
        return prefs.contains(KEY_SLEEP_SUMMARY);
    }

    public String getSleepSummary(String fallback) {
        return prefs.getString(KEY_SLEEP_SUMMARY, fallback);
    }

    public void saveSleepSummary(String summary) {
        prefs.edit().putString(KEY_SLEEP_SUMMARY, summary).apply();
    }

    // ---- Today Focus tasks ----
    // Tasks are identified by their position (0, 1, 2) in TodayActivity's
    // task list. Each one defaults to "pending" until it is skipped or
    // completed.

    public String getTaskStatus(int taskIndex) {
        return prefs.getString(KEY_TASK_STATUS_PREFIX + taskIndex, STATUS_PENDING);
    }

    public void setTaskStatus(int taskIndex, String status) {
        prefs.edit().putString(KEY_TASK_STATUS_PREFIX + taskIndex, status).apply();
    }
}
