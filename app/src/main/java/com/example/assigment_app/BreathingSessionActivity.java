package com.example.assigment_app;

import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

public class BreathingSessionActivity extends AppCompatActivity {

    public static final String EXTRA_TECHNIQUE_ID = "technique_id";

    private static final String TIP_PREFS_NAME = "calmu_breathing_tips";
    private static final long TICK_INTERVAL_MS = 1000L;
    private static final float INHALE_SCALE = 1.18f;

    private final int[] chipIds = {R.id.chip_1, R.id.chip_2, R.id.chip_3, R.id.chip_5, R.id.chip_10};
    private final int[] chipMinutes = {1, 2, 3, 5, 10};

    private final Handler handler = new Handler(Looper.getMainLooper());

    private int selectedMinutes = 2;
    private BreathingTechnique technique;

    private View circleContainer;
    private TextView phaseLabelView;
    private TextView phaseCountView;
    private MaterialButton startButton;

    private boolean isRunning = false;
    private int phaseIndex;
    private int secondsIntoPhase;
    private int elapsedSeconds;
    private int totalDurationSeconds;

    private final Runnable tickRunnable = this::onTick;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breathing_session);

        String techniqueId = getIntent().getStringExtra(EXTRA_TECHNIQUE_ID);
        if (techniqueId == null) {
            techniqueId = BreathingTechnique.FOUR_SEVEN_EIGHT;
        }
        technique = BreathingTechnique.from(techniqueId);

        circleContainer = findViewById(R.id.breathing_circle_container);
        phaseLabelView = findViewById(R.id.text_phase_label);
        phaseCountView = findViewById(R.id.text_phase_count);
        startButton = findViewById(R.id.button_start);

        ((TextView) findViewById(R.id.text_technique_name)).setText(technique.name);
        ((TextView) findViewById(R.id.text_tagline)).setText(technique.description);

        findViewById(R.id.button_back).setOnClickListener(v -> finish());
        findViewById(R.id.button_info).setOnClickListener(v -> showTipDialog());

        for (int chipId : chipIds) {
            findViewById(chipId).setOnClickListener(this::onChipClicked);
        }
        updateChipSelection();
        resetPhaseDisplay();

        startButton.setOnClickListener(v -> {
            if (isRunning) {
                stopSession(false);
            } else {
                startSession();
            }
        });

        if (!isTipHidden(technique.id)) {
            showTipDialog();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRunning) {
            stopSession(false);
        }
    }

    private void onChipClicked(View view) {
        if (isRunning) {
            return;
        }
        for (int i = 0; i < chipIds.length; i++) {
            if (chipIds[i] == view.getId()) {
                selectedMinutes = chipMinutes[i];
                break;
            }
        }
        updateChipSelection();
    }

    private void updateChipSelection() {
        for (int i = 0; i < chipIds.length; i++) {
            TextView chip = findViewById(chipIds[i]);
            boolean isSelected = chipMinutes[i] == selectedMinutes;
            chip.setBackgroundResource(isSelected
                    ? R.drawable.bg_duration_chip_selected
                    : R.drawable.bg_duration_chip_unselected);
            chip.setTextColor(ContextCompat.getColor(this, isSelected ? R.color.white : R.color.calmu_text_primary));
            chip.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
            chip.setText(isSelected ? "✓ " + chipMinutes[i] + " min" : chipMinutes[i] + " min");
        }
    }

    private void startSession() {
        isRunning = true;
        phaseIndex = 0;
        secondsIntoPhase = 0;
        elapsedSeconds = 0;
        totalDurationSeconds = selectedMinutes * 60;

        circleContainer.animate().cancel();
        circleContainer.setScaleX(1f);
        circleContainer.setScaleY(1f);

        startButton.setText(R.string.breathing_stop_exercise);
        startButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.calmu_danger));

        animateForPhase();
        updatePhaseDisplay();
        handler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
    }

    private void onTick() {
        elapsedSeconds++;
        if (elapsedSeconds >= totalDurationSeconds) {
            stopSession(true);
            return;
        }

        secondsIntoPhase++;
        if (secondsIntoPhase >= technique.phaseSeconds[phaseIndex]) {
            phaseIndex = (phaseIndex + 1) % technique.phaseSeconds.length;
            secondsIntoPhase = 0;
            animateForPhase();
        }
        updatePhaseDisplay();

        handler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
    }

    private void stopSession(boolean completed) {
        isRunning = false;
        handler.removeCallbacks(tickRunnable);

        circleContainer.animate().cancel();
        circleContainer.animate().scaleX(1f).scaleY(1f).setDuration(300).start();

        startButton.setText(R.string.breathing_start_exercise);
        startButton.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.calmu_primary));

        resetPhaseDisplay();

        if (completed) {
            Toast.makeText(this, R.string.breathing_session_complete, Toast.LENGTH_SHORT).show();
        }
    }

    private void animateForPhase() {
        String label = technique.phaseLabels[phaseIndex];
        long durationMs = technique.phaseSeconds[phaseIndex] * TICK_INTERVAL_MS;

        if ("Inhale".equals(label)) {
            circleContainer.animate().scaleX(INHALE_SCALE).scaleY(INHALE_SCALE)
                    .setDuration(durationMs).start();
        } else if ("Exhale".equals(label)) {
            circleContainer.animate().scaleX(1f).scaleY(1f)
                    .setDuration(durationMs).start();
        }
    }

    private void updatePhaseDisplay() {
        phaseLabelView.setText(technique.phaseLabels[phaseIndex]);
        phaseCountView.setText(String.valueOf(secondsIntoPhase + 1));
    }

    private void resetPhaseDisplay() {
        phaseIndex = 0;
        secondsIntoPhase = 0;
        updatePhaseDisplay();
    }

    private void showTipDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_breathing_tip);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        ((TextView) dialog.findViewById(R.id.text_tip_title)).setText(technique.name);
        ((TextView) dialog.findViewById(R.id.text_tip_body)).setText(technique.tip);

        CheckBox dontShowAgain = dialog.findViewById(R.id.checkbox_dont_show_again);
        dialog.findViewById(R.id.button_got_it).setOnClickListener(v -> {
            if (dontShowAgain.isChecked()) {
                setTipHidden(technique.id);
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private boolean isTipHidden(String techniqueId) {
        SharedPreferences prefs = getSharedPreferences(TIP_PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean("hide_tip_" + techniqueId, false);
    }

    private void setTipHidden(String techniqueId) {
        SharedPreferences prefs = getSharedPreferences(TIP_PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean("hide_tip_" + techniqueId, true).apply();
    }
}
