package com.example.assigment_app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

// This Activity shows the CalmU Achievements screen.
// It is currently just an empty state, since there is no real achievement
// data yet (no database or Firebase).
public class AchievementsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        // Tapping the back arrow closes this screen and returns to
        // ProfileActivity, because that is the screen that opened this one.
        findViewById(R.id.text_back).setOnClickListener(v -> finish());
    }
}
