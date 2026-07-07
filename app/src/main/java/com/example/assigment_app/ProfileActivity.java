package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

// This Activity shows the CalmU Profile screen: the user's card (name,
// level, XP), an Achievements section, and an Active Challenges section.
// It also has links to the Settings, Achievements, and Challenges screens.
// NOTE: This is only a prototype. All the profile data on screen (name,
// level, XP, streak) is hard-coded in strings.xml, not loaded from a real
// user account, because there is no database or Firebase yet.
public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Tapping the gear icon opens the Settings screen.
        // We use an Intent because that is how Android moves between
        // Activities (screens).
        findViewById(R.id.button_settings).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        // Tapping "See achievements" opens the Achievements screen.
        findViewById(R.id.button_see_achievements).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, AchievementsActivity.class);
            startActivity(intent);
        });

        // Tapping "See all" (next to Active Challenges) opens Challenges.
        findViewById(R.id.text_see_all).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChallengesActivity.class);
            startActivity(intent);
        });

        // Tapping "Browse challenges" also opens the Challenges screen.
        findViewById(R.id.button_browse_challenges).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChallengesActivity.class);
            startActivity(intent);
        });

        // The bottom navigation row (Today / Wellness / Patterns / Profile)
        // is only a static placeholder for now, so it has no click
        // listeners yet - those screens don't exist in this app.
    }
}
