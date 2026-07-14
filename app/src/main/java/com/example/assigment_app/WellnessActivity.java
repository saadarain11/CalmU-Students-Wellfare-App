package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WellnessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wellness);

        findViewById(R.id.card_breathing).setOnClickListener(v ->
                startActivity(new Intent(WellnessActivity.this, BreathingTechniquesActivity.class)));
        findViewById(R.id.card_journal).setOnClickListener(v ->
                startActivity(new Intent(WellnessActivity.this, JournalActivity.class)));
        findViewById(R.id.card_meditation).setOnClickListener(v ->
                startActivity(new Intent(WellnessActivity.this, MeditationActivity.class)));

        findViewById(R.id.nav_today).setOnClickListener(v ->
                startActivity(new Intent(WellnessActivity.this, TodayActivity.class)));        findViewById(R.id.nav_wellness).setOnClickListener(v -> {
            // Already on Wellness.
        });
        findViewById(R.id.nav_center).setOnClickListener(v ->
                startActivity(new Intent(WellnessActivity.this, ChatActivity.class)));
        findViewById(R.id.nav_patterns).setOnClickListener(v ->
                startActivity(new Intent(WellnessActivity.this, PatternsActivity.class)));
        findViewById(R.id.nav_profile).setOnClickListener(v ->
                startActivity(new Intent(WellnessActivity.this, ProfileActivity.class)));
    }

    private void showComingSoonOnClick(int viewId, String label) {
        findViewById(viewId).setOnClickListener(v -> {
            String message = getString(R.string.toast_coming_soon_format, label);
            Toast.makeText(WellnessActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }
}
