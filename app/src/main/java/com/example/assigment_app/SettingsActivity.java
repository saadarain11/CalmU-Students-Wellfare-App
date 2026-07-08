package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sessionManager = new SessionManager(this);
        databaseHelper = new DatabaseHelper(this);
        bindAccountData();

        findViewById(R.id.text_back).setOnClickListener(v -> finish());

        showComingSoonOnClick(R.id.row_theme);
        showComingSoonOnClick(R.id.row_language);
        showComingSoonOnClick(R.id.row_notifications);
        showComingSoonOnClick(R.id.row_privacy);
        showComingSoonOnClick(R.id.row_help_support);
        showComingSoonOnClick(R.id.row_about);

        findViewById(R.id.row_sign_out).setOnClickListener(v -> {
            sessionManager.clear();
            Toast.makeText(this, R.string.settings_toast_sign_out, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void bindAccountData() {
        DatabaseHelper.User user = databaseHelper.getUserByEmail(sessionManager.getEmail());
        if (user == null) {
            return;
        }
        ((TextView) findViewById(R.id.text_account_email)).setText(user.email);
        ((TextView) findViewById(R.id.text_account_type_value)).setText("Free Account");
        ((TextView) findViewById(R.id.text_account_badge)).setText("CalmU Basic");
    }

    private void showComingSoonOnClick(int viewId) {
        TextView row = findViewById(viewId);
        row.setOnClickListener(v -> {
            String label = ((TextView) v).getText().toString();
            String message = getString(R.string.toast_coming_soon_format, label);
            Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }
}
