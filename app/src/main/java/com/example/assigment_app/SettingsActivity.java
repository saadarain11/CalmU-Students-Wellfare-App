package com.example.assigment_app;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// This Activity shows the CalmU Settings screen.
// It lists rows like Theme, Language, Notifications, Privacy, Help &
// Support, About, and Sign Out. None of these features are really built
// yet (no database, no real settings storage), so every row just shows a
// Toast message when tapped, to prove the screen is interactive without
// pretending to save anything real.
public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Tapping the back arrow closes this screen and returns to
        // ProfileActivity, because that is the screen that opened this one.
        findViewById(R.id.text_back).setOnClickListener(v -> finish());

        // All of these rows behave the same way for now: show a Toast with
        // the row's own label, using a small helper method below so we
        // don't have to repeat the same code for every row.
        showComingSoonOnClick(R.id.row_theme);
        showComingSoonOnClick(R.id.row_language);
        showComingSoonOnClick(R.id.row_notifications);
        showComingSoonOnClick(R.id.row_privacy);
        showComingSoonOnClick(R.id.row_help_support);
        showComingSoonOnClick(R.id.row_about);

        // Sign Out gets its own message instead of "coming soon", since
        // there is no LoginActivity to return to on this branch yet.
        findViewById(R.id.row_sign_out).setOnClickListener(v ->
                Toast.makeText(this, R.string.settings_toast_sign_out, Toast.LENGTH_SHORT).show());
    }

    // Small helper method: finds a row by its id, and makes it show a
    // Toast with that row's own text when tapped. This saves us from
    // writing the same click-listener code four or five times.
    private void showComingSoonOnClick(int viewId) {
        TextView row = findViewById(viewId);
        row.setOnClickListener(v -> {
            String label = ((TextView) v).getText().toString();
            String message = getString(R.string.toast_coming_soon_format, label);
            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }
}
