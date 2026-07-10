package com.example.assigment_app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

// This Activity shows a simple Breathing Exercise ("Box Breathing")
// screen. It is opened from TodayActivity when the user taps "Start now"
// on the Morning Reset Breathing task.
//
// NOTE: This is only a prototype timer. It uses a Handler to tick once a
// second and cycle through Inhale/Hold/Exhale, instead of anything fancy
// or connected to a real database.
public class BreathingExerciseActivity extends AppCompatActivity {

    // Tells TodayActivity which task in its list this session belongs to,
    // so we know which one to mark completed when the session ends.
    public static final String EXTRA_TASK_INDEX = "extra_task_index";

    // How long each breathing phase (Inhale / Hold / Exhale) lasts.
    private static final int PHASE_SECONDS = 4;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final String[] phaseNames = new String[3];

    private TextView textSessionProgress;
    private TextView textPhaseName;
    private TextView textPhaseCountdown;
    private MaterialButton buttonStartStop;
    private TextView[] chips;

    private int taskIndex;
    private int selectedDurationMinutes = 5;
    private boolean isRunning = false;
    private int sessionSecondsRemaining;
    private int phaseIndex;
    private int phaseSecondsRemaining;

    // This Runnable is what actually "ticks" the timer every second.
    private final Runnable tickRunnable = this::tick;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breathing_exercise);

        taskIndex = getIntent().getIntExtra(EXTRA_TASK_INDEX, 0);

        phaseNames[0] = getString(R.string.breathing_phase_inhale);
        phaseNames[1] = getString(R.string.breathing_phase_hold);
        phaseNames[2] = getString(R.string.breathing_phase_exhale);

        textSessionProgress = findViewById(R.id.text_session_progress);
        textPhaseName = findViewById(R.id.text_phase_name);
        textPhaseCountdown = findViewById(R.id.text_phase_countdown);
        buttonStartStop = findViewById(R.id.button_start_stop);

        chips = new TextView[]{
                findViewById(R.id.chip_1min),
                findViewById(R.id.chip_2min),
                findViewById(R.id.chip_3min),
                findViewById(R.id.chip_5min)
        };
        int[] chipMinutes = {1, 2, 3, 5};
        for (int i = 0; i < chips.length; i++) {
            int minutes = chipMinutes[i];
            chips[i].setOnClickListener(v -> selectDuration(minutes));
        }

        // Show an idle preview (full session length, first phase) before
        // the user taps Start.
        sessionSecondsRemaining = selectedDurationMinutes * 60;
        phaseIndex = 0;
        phaseSecondsRemaining = PHASE_SECONDS;
        updateBreathingDisplay();

        findViewById(R.id.text_back).setOnClickListener(v -> finish());

        buttonStartStop.setOnClickListener(v -> {
            if (isRunning) {
                finishSession();
            } else {
                startSession();
            }
        });
    }

    // Lets the user pick 1/2/3/5 minutes before starting. Ignored while a
    // session is already running, to avoid confusing mid-session changes.
    private void selectDuration(int minutes) {
        if (isRunning) {
            return;
        }
        selectedDurationMinutes = minutes;
        sessionSecondsRemaining = minutes * 60;
        updateBreathingDisplay();

        int[] chipMinutes = {1, 2, 3, 5};
        for (int i = 0; i < chips.length; i++) {
            boolean selected = chipMinutes[i] == minutes;
            chips[i].setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
            chips[i].setTextColor(ContextCompat.getColor(this, selected ? R.color.white : R.color.calmu_primary));
        }
    }

    private void startSession() {
        isRunning = true;
        sessionSecondsRemaining = selectedDurationMinutes * 60;
        phaseIndex = 0;
        phaseSecondsRemaining = PHASE_SECONDS;
        buttonStartStop.setText(R.string.breathing_stop);
        buttonStartStop.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.calmu_danger));
        updateBreathingDisplay();
        handler.postDelayed(tickRunnable, 1000);
    }

    // Called once a second while the timer is running.
    private void tick() {
        sessionSecondsRemaining--;
        phaseSecondsRemaining--;

        if (phaseSecondsRemaining <= 0) {
            phaseIndex = (phaseIndex + 1) % phaseNames.length;
            phaseSecondsRemaining = PHASE_SECONDS;
        }

        updateBreathingDisplay();

        if (sessionSecondsRemaining <= 0) {
            // The session finished on its own - treat this the same as
            // the user tapping Stop.
            finishSession();
            return;
        }

        handler.postDelayed(tickRunnable, 1000);
    }

    // Stops the timer, marks the breathing task as completed on Today,
    // and closes this screen. Called both when the user taps Stop and
    // when the session simply runs out.
    private void finishSession() {
        isRunning = false;
        handler.removeCallbacks(tickRunnable);

        TodayPrototypeStore store = new TodayPrototypeStore(this);
        store.setTaskStatus(taskIndex, TodayPrototypeStore.STATUS_COMPLETED);

        finish();
    }

    private void updateBreathingDisplay() {
        textSessionProgress.setText(formatMinutesSeconds(sessionSecondsRemaining));
        textPhaseName.setText(phaseNames[phaseIndex]);
        textPhaseCountdown.setText(String.valueOf(phaseSecondsRemaining));
    }

    private String formatMinutesSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop any pending ticks so they don't try to update views after
        // this screen has been closed.
        handler.removeCallbacksAndMessages(null);
    }
}
