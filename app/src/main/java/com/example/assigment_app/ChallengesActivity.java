package com.example.assigment_app;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// This Activity shows the CalmU Challenges screen.
// It is currently just an empty state, since there is no real challenge
// data yet (no database or Firebase).
public class ChallengesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenges);

        // Tapping the back arrow closes this screen and returns to
        // ProfileActivity, because that is the screen that opened this one.
        findViewById(R.id.text_back).setOnClickListener(v -> finish());

        // "Browse challenges" has nothing real to open yet (there is no
        // challenge list feature built), so it just shows a Toast message
        // to let the user know it is not ready yet.
        findViewById(R.id.button_browse_challenges).setOnClickListener(v -> {
            String message = getString(R.string.toast_coming_soon_format,
                    getString(R.string.action_browse_challenges));
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });
    }
}
