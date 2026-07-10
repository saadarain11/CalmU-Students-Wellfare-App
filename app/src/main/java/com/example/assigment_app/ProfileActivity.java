package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        bindProfileData();

        findViewById(R.id.button_settings).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.button_see_achievements).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, AchievementsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.text_see_all).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChallengesActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.button_browse_challenges).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChallengesActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.nav_today).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, TodayActivity.class);
            startActivity(intent);
        });
        showComingSoonOnClick(R.id.nav_wellness, getString(R.string.nav_wellness));
        showComingSoonOnClick(R.id.nav_today, getString(R.string.nav_today));
        findViewById(R.id.nav_wellness).setOnClickListener(v ->
                startActivity(new Intent(ProfileActivity.this, WellnessActivity.class)));
        findViewById(R.id.nav_center).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ChatActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.nav_patterns).setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, PatternsActivity.class);
            startActivity(intent);
        });
        findViewById(R.id.nav_profile).setOnClickListener(v -> {
            // Already on Profile.
        });
    }

    private void bindProfileData() {
        DatabaseHelper.User user = databaseHelper.getUserByEmail(sessionManager.getEmail());
        if (user == null) {
            return;
        }

        ((TextView) findViewById(R.id.text_profile_name)).setText(user.name);
        ((TextView) findViewById(R.id.text_profile_initials)).setText(createInitials(user.name));
        ((TextView) findViewById(R.id.text_profile_level)).setText(user.email);
        ((TextView) findViewById(R.id.text_profile_xp)).setText("0 XP earned");
        ((TextView) findViewById(R.id.text_profile_next_level)).setText("Account ready • Level 1");
    }

    private String createInitials(String name) {
        if (TextUtils.isEmpty(name)) {
            return "CU";
        }

        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }

    private void showComingSoonOnClick(int viewId, String label) {
        findViewById(viewId).setOnClickListener(v -> {
            String message = getString(R.string.toast_coming_soon_format, label);
            Toast.makeText(ProfileActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }
}
