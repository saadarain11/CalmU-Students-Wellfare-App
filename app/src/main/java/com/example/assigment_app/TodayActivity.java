package com.example.assigment_app;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// This Activity shows the CalmU Today screen: a greeting, a Mood card, a
// Sleep card, a "Today Focus" card, and a Sequence list.
// NOTE: This is still a prototype - there is no database or Firebase.
// Instead, everything that needs to be remembered (latest mood, sleep
// summary, and the status of each Today Focus task) is saved through
// TodayPrototypeStore, a small helper class around SharedPreferences.
public class TodayActivity extends AppCompatActivity {

    // A tiny holder for one Today Focus task's display info. Kept as
    // plain Java data here (like the emotion lists in MoodDetailActivity)
    // since it's just fixed prototype content, not something a user types.
    private static class Task {
        final String title;
        final String meta;
        final String description;
        final String icon;
        final String sequenceLabel;

        Task(String title, String meta, String description, String icon, String sequenceLabel) {
            this.title = title;
            this.meta = meta;
            this.description = description;
            this.icon = icon;
            this.sequenceLabel = sequenceLabel;
        }
    }

    private final Task[] tasks = new Task[]{
            new Task(
                    "Morning Reset Breathing",
                    "8:00 AM • 5 min • Breathwork",
                    "Kick off your day with a structured breathing session to start calm and focused.",
                    "🌬",
                    "Breathing"),
            new Task(
                    "Midday Check-In Journal",
                    "2:00 PM • Reflection",
                    "Pause and put your thoughts into words. Noticing patterns in how you feel can help you understand your day.",
                    "📝",
                    "Journal"),
            new Task(
                    "Evening Reflection Chat",
                    "7:00 PM • Aura Support",
                    "Wrap up your day with a caring conversation, and gently ease your mind before rest.",
                    "💬",
                    "Chat")
    };

    private TodayPrototypeStore store;

    // Mood / Sleep card views
    private TextView textMoodStatus;
    private TextView textSleepStatus;

    // Today Focus views
    private TextView textFocusProgress;
    private View layoutFocusCard;
    private View layoutFocusComplete;
    private TextView textFocusIcon;
    private TextView textFocusTitle;
    private TextView textFocusMeta;
    private TextView textFocusDescription;

    // Sequence row views (3 slots, only 2 or 3 are shown at a time)
    private View[] rowContainers;
    private View[] rowDots;
    private TextView[] rowTitles;
    private TextView[] rowSubtexts;
    private TextView[] rowStatuses;
    private View dividerAfterRow2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_today);

        store = new TodayPrototypeStore(this);
        findAllViews();

        // Show today's date in the top-right corner, e.g. "Jul 11, 2026".
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        ((TextView) findViewById(R.id.text_today_date)).setText(dateFormat.format(new Date()));

        // Tapping the Mood card opens the Mood Tracker flow.
        findViewById(R.id.card_mood).setOnClickListener(v ->
                startActivity(new Intent(TodayActivity.this, MoodTrackerActivity.class)));

        // Tapping the Sleep card opens the "log last night's sleep" dialog.
        findViewById(R.id.card_sleep).setOnClickListener(v -> showSleepDialog());

        findViewById(R.id.button_start_now).setOnClickListener(v -> onStartNowClicked());
        findViewById(R.id.button_skip).setOnClickListener(v -> onSkipClicked());

        // Bottom navigation: same pattern used on Profile/Patterns/Chat.
        // We are already on Today, so that tab does nothing when tapped.
        findViewById(R.id.nav_today).setOnClickListener(v -> {
            // Already on Today.
        });
        findViewById(R.id.nav_wellness).setOnClickListener(v ->

                        startActivity(new Intent(TodayActivity.this, WellnessActivity.class)));
        findViewById(R.id.nav_center).setOnClickListener(v ->
                startActivity(new Intent(TodayActivity.this, ChatActivity.class)));
        findViewById(R.id.nav_patterns).setOnClickListener(v ->
                startActivity(new Intent(TodayActivity.this, PatternsActivity.class)));
        findViewById(R.id.nav_profile).setOnClickListener(v ->
                startActivity(new Intent(TodayActivity.this, ProfileActivity.class)));
    }

    // onResume runs both the first time this screen opens AND every time
    // the user comes back to it (e.g. from Mood Tracker or the Breathing
    // screen), so this is where we re-read the saved state and refresh
    // what's on screen.
    @Override
    protected void onResume() {
        super.onResume();
        refreshMoodCard();
        refreshSleepCard();
        refreshTodayFocus();
    }

    private void findAllViews() {
        textMoodStatus = findViewById(R.id.text_mood_status);
        textSleepStatus = findViewById(R.id.text_sleep_status);

        textFocusProgress = findViewById(R.id.text_focus_progress);
        layoutFocusCard = findViewById(R.id.layout_focus_card);
        layoutFocusComplete = findViewById(R.id.layout_focus_complete);
        textFocusIcon = findViewById(R.id.text_focus_icon);
        textFocusTitle = findViewById(R.id.text_focus_title);
        textFocusMeta = findViewById(R.id.text_focus_meta);
        textFocusDescription = findViewById(R.id.text_focus_description);

        rowContainers = new View[]{
                findViewById(R.id.row_task_1), findViewById(R.id.row_task_2), findViewById(R.id.row_task_3)};
        rowDots = new View[]{
                findViewById(R.id.dot_task_1), findViewById(R.id.dot_task_2), findViewById(R.id.dot_task_3)};
        rowTitles = new TextView[]{
                findViewById(R.id.text_task_1_title), findViewById(R.id.text_task_2_title),
                findViewById(R.id.text_task_3_title)};
        rowSubtexts = new TextView[]{
                findViewById(R.id.text_task_1_subtext), findViewById(R.id.text_task_2_subtext),
                findViewById(R.id.text_task_3_subtext)};
        rowStatuses = new TextView[]{
                findViewById(R.id.text_task_1_status), findViewById(R.id.text_task_2_status),
                findViewById(R.id.text_task_3_status)};
        dividerAfterRow2 = findViewById(R.id.divider_task_2);
    }

    // ---- Mood card ----

    private void refreshMoodCard() {
        if (store.hasLoggedMood()) {
            String label = store.getMoodLabel("");
            textMoodStatus.setText(getString(R.string.today_mood_status_logged_format, label));
        } else {
            textMoodStatus.setText(R.string.today_mood_status);
        }
    }

    // ---- Sleep card + dialog ----

    private void refreshSleepCard() {
        if (store.hasLoggedSleep()) {
            textSleepStatus.setText(store.getSleepSummary(""));
        } else {
            textSleepStatus.setText(R.string.today_sleep_status);
        }
    }

    private void showSleepDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_log_sleep, null);
        TimePicker bedtimePicker = dialogView.findViewById(R.id.picker_bedtime);
        TimePicker wakeTimePicker = dialogView.findViewById(R.id.picker_wake_time);

        // Start the wheels on reasonable defaults instead of midnight.
        bedtimePicker.setHour(23);
        bedtimePicker.setMinute(0);
        wakeTimePicker.setHour(7);
        wakeTimePicker.setMinute(0);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        dialogView.findViewById(R.id.button_cancel_sleep).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.button_save_sleep).setOnClickListener(v -> {
            saveSleepFromPickers(bedtimePicker, wakeTimePicker);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void saveSleepFromPickers(TimePicker bedtimePicker, TimePicker wakeTimePicker) {
        int bedMinutes = bedtimePicker.getHour() * 60 + bedtimePicker.getMinute();
        int wakeMinutes = wakeTimePicker.getHour() * 60 + wakeTimePicker.getMinute();

        // Bedtime is usually at night and wake time the next morning, so
        // if the wake time is "earlier" on the clock than bedtime, that
        // really means it happened the next day - add a full day of
        // minutes to make the subtraction come out positive.
        int totalMinutes = wakeMinutes - bedMinutes;
        if (totalMinutes <= 0) {
            totalMinutes += 24 * 60;
        }

        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        String summary = minutes == 0
                ? getString(R.string.today_sleep_status_hours_format, hours)
                : getString(R.string.today_sleep_status_hours_minutes_format, hours, minutes);

        store.saveSleepSummary(summary);
        refreshSleepCard();
    }

    // ---- Today Focus + Sequence ----

    // Finds the first task that is still "pending" - that is the task
    // shown in the Focus card right now. If every task has been skipped
    // or completed, this returns tasks.length (a value past the end of
    // the list), which we treat as "all done".
    private int findCurrentTaskIndex() {
        for (int i = 0; i < tasks.length; i++) {
            if (TodayPrototypeStore.STATUS_PENDING.equals(store.getTaskStatus(i))) {
                return i;
            }
        }
        return tasks.length;
    }

    private void refreshTodayFocus() {
        int currentIndex = findCurrentTaskIndex();

        int completedCount = 0;
        for (int i = 0; i < tasks.length; i++) {
            if (TodayPrototypeStore.STATUS_COMPLETED.equals(store.getTaskStatus(i))) {
                completedCount++;
            }
        }
        textFocusProgress.setText(getString(R.string.today_focus_progress_format, completedCount, tasks.length));

        if (currentIndex >= tasks.length) {
            layoutFocusCard.setVisibility(View.GONE);
            layoutFocusComplete.setVisibility(View.VISIBLE);
        } else {
            layoutFocusCard.setVisibility(View.VISIBLE);
            layoutFocusComplete.setVisibility(View.GONE);

            Task current = tasks[currentIndex];
            textFocusIcon.setText(current.icon);
            textFocusTitle.setText(current.title);
            textFocusMeta.setText(current.meta);
            textFocusDescription.setText(current.description);
        }

        refreshSequenceRows(currentIndex);
    }

    // Fills the Sequence rows with every task that is NOT the current
    // Focus task, in their original order, each labeled with its real
    // status (Next / Skipped / Completed).
    private void refreshSequenceRows(int currentIndex) {
        List<Integer> rowTaskIndices = new ArrayList<>();
        for (int i = 0; i < tasks.length; i++) {
            if (i != currentIndex) {
                rowTaskIndices.add(i);
            }
        }

        for (int slot = 0; slot < rowContainers.length; slot++) {
            if (slot < rowTaskIndices.size()) {
                int taskIndex = rowTaskIndices.get(slot);
                Task task = tasks[taskIndex];
                String status = store.getTaskStatus(taskIndex);

                rowContainers[slot].setVisibility(View.VISIBLE);
                rowTitles[slot].setText(task.title);
                rowSubtexts[slot].setText(task.sequenceLabel);
                applyStatusStyle(rowStatuses[slot], rowDots[slot], status);
            } else {
                rowContainers[slot].setVisibility(View.GONE);
            }
        }

        // The divider between row 2 and row 3 should only show up when
        // row 3 is actually being used (i.e. all 3 tasks are listed).
        dividerAfterRow2.setVisibility(rowTaskIndices.size() > 2 ? View.VISIBLE : View.GONE);
    }

    private void applyStatusStyle(TextView statusText, View dot, String status) {
        int colorRes;
        String label;

        if (TodayPrototypeStore.STATUS_SKIPPED.equals(status)) {
            colorRes = R.color.calmu_mood_agitated;
            label = getString(R.string.today_status_skipped);
        } else if (TodayPrototypeStore.STATUS_COMPLETED.equals(status)) {
            colorRes = R.color.calmu_mood_vibrant;
            label = getString(R.string.today_status_completed);
        } else {
            colorRes = R.color.calmu_text_secondary;
            label = getString(R.string.today_sequence_next_label);
        }

        int color = ContextCompat.getColor(this, colorRes);
        statusText.setText(label);
        statusText.setTextColor(color);
        dot.setBackgroundResource(R.drawable.bg_status_dot);
        dot.getBackground().mutate().setTint(color);
    }

    private void onStartNowClicked() {
        int currentIndex = findCurrentTaskIndex();
        if (currentIndex >= tasks.length) {
            return;
        }

        if (currentIndex == 0) {
            // Morning Reset Breathing has a real screen to open.
            Intent intent = new Intent(TodayActivity.this, BreathingExerciseActivity.class);
            intent.putExtra(BreathingExerciseActivity.EXTRA_TASK_INDEX, currentIndex);
            startActivity(intent);
        } else if (currentIndex == 2) {
            // Evening Reflection Chat opens the real Chat screen. We don't
            // mark it completed automatically here, since there's no way
            // for Chat to tell us the reflection is finished - the user
            // can tap Skip once they're done if they want to move on.
            startActivity(new Intent(TodayActivity.this, ChatActivity.class));
        } else {
            // Midday Check-In Journal has no real journal screen yet.
            showComingSoonOnClick(tasks[currentIndex].title);
        }
    }

    private void onSkipClicked() {
        int currentIndex = findCurrentTaskIndex();
        if (currentIndex >= tasks.length) {
            return;
        }
        store.setTaskStatus(currentIndex, TodayPrototypeStore.STATUS_SKIPPED);
        refreshTodayFocus();
    }

    // Small helper so we don't repeat the same Toast code for every
    // not-yet-built button on this screen.
    private void showComingSoonOnClick(String label) {
        String message = getString(R.string.toast_coming_soon_format, label);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
