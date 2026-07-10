package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PatternsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patterns);

        openPatternOnClick(R.id.card_sleep, "sleep");
        openPatternOnClick(R.id.card_emotional, "emotional");
        openPatternOnClick(R.id.card_mood, "mood");
        openPatternOnClick(R.id.card_journal, "journal");
        openPatternOnClick(R.id.card_practice, "practice");
        openPatternOnClick(R.id.card_consistency, "consistency");
        openPatternOnClick(R.id.card_goal, "goal");

        findViewById(R.id.nav_today).setOnClickListener(v ->
                startActivity(new Intent(PatternsActivity.this, TodayActivity.class)));
        showComingSoonOnClick(R.id.nav_wellness, getString(R.string.nav_wellness));
        showComingSoonOnClick(R.id.nav_today, getString(R.string.nav_today));
        findViewById(R.id.nav_wellness).setOnClickListener(v ->
                startActivity(new Intent(PatternsActivity.this, WellnessActivity.class)));
        findViewById(R.id.nav_center).setOnClickListener(v ->
                startActivity(new Intent(PatternsActivity.this, ChatActivity.class)));
        findViewById(R.id.nav_patterns).setOnClickListener(v -> {
            // Already on Patterns.
        });
        findViewById(R.id.nav_profile).setOnClickListener(v ->
                startActivity(new Intent(PatternsActivity.this, ProfileActivity.class)));
    }

    private void openPatternOnClick(int viewId, String pattern) {
        findViewById(viewId).setOnClickListener(v -> {
            Intent intent = new Intent(PatternsActivity.this, PatternDetailActivity.class);
            intent.putExtra(PatternDetailActivity.EXTRA_PATTERN, pattern);
            startActivity(intent);
        });
    }

    private void showComingSoonOnClick(int viewId, String label) {
        findViewById(viewId).setOnClickListener(v -> {
            String message = getString(R.string.toast_coming_soon_format, label);
            Toast.makeText(PatternsActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }
}
