package com.example.assigment_app;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class JournalActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private LinearLayout historyContainer;
    private int entriesLeft;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);
        historyContainer = findViewById(R.id.history_container);

        findViewById(R.id.button_back).setOnClickListener(v -> finish());
        showComingSoonOnClick(R.id.button_info, "Journal info");
        showComingSoonOnClick(R.id.button_upgrade, getString(R.string.journal_upgrade_button));
        showComingSoonOnClick(R.id.text_view_all, getString(R.string.action_see_all));

        findViewById(R.id.button_start_journaling).setOnClickListener(v -> {
            if (entriesLeft <= 0) {
                Toast.makeText(this, R.string.journal_limit_reached_message, Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(JournalActivity.this, JournalEntryActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindJournalData();
    }

    private void bindJournalData() {
        String email = sessionManager.getEmail();
        int totalEntries = databaseHelper.getJournalEntryCount(email);
        entriesLeft = Math.max(0, DatabaseHelper.FREE_JOURNAL_ENTRY_LIMIT - totalEntries);

        ((TextView) findViewById(R.id.text_entries_left_count)).setText(String.valueOf(entriesLeft));
        ((TextView) findViewById(R.id.text_total_entries)).setText(String.valueOf(totalEntries));
        ((CircularProgressView) findViewById(R.id.ring_entries_left))
                .setProgress(entriesLeft / (float) DatabaseHelper.FREE_JOURNAL_ENTRY_LIMIT);

        String averageMood = databaseHelper.getAverageMood(email);
        String moodLabel = averageMood != null ? averageMood : JournalMood.GOOD;
        ((TextView) findViewById(R.id.text_average_mood)).setText(
                JournalMood.emojiFor(moodLabel) + "  " + moodLabel);

        List<DatabaseHelper.JournalEntry> entries = databaseHelper.getRecentJournalEntries(email, 5);
        renderHistory(entries);
    }

    private void renderHistory(List<DatabaseHelper.JournalEntry> entries) {
        historyContainer.removeAllViews();

        if (entries.isEmpty()) {
            historyContainer.addView(buildEmptyState());
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault());
        for (DatabaseHelper.JournalEntry entry : entries) {
            historyContainer.addView(buildEntryCard(entry, dateFormat));
        }
    }

    private LinearLayout buildEmptyState() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setBackgroundResource(R.drawable.bg_soft_card);
        card.setPadding(dp(18), dp(28), dp(18), dp(28));

        TextView icon = new TextView(this);
        icon.setText("🔖");
        icon.setTextSize(30);
        card.addView(icon);

        TextView title = new TextView(this);
        title.setText(R.string.journal_history_empty_title);
        title.setTextColor(0xFF123333);
        title.setTextSize(15);
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = wrapWrap();
        titleParams.topMargin = dp(12);
        card.addView(title, titleParams);

        TextView body = new TextView(this);
        body.setText(R.string.journal_history_empty_body);
        body.setTextColor(0xFF5B7575);
        body.setTextSize(13);
        body.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bodyParams = wrapWrap();
        bodyParams.topMargin = dp(4);
        card.addView(body, bodyParams);

        return card;
    }

    private LinearLayout buildEntryCard(DatabaseHelper.JournalEntry entry, SimpleDateFormat dateFormat) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_soft_card);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.bottomMargin = dp(10);
        card.setLayoutParams(cardParams);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(row);

        TextView mood = new TextView(this);
        mood.setText(JournalMood.emojiFor(entry.mood) + " " + entry.mood);
        mood.setTextColor(0xFF123333);
        mood.setTextSize(13);
        mood.setTypeface(mood.getTypeface(), Typeface.BOLD);
        LinearLayout.LayoutParams moodParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        row.addView(mood, moodParams);

        TextView date = new TextView(this);
        date.setText(dateFormat.format(entry.createdAt));
        date.setTextColor(0xFF5B7575);
        date.setTextSize(12);
        row.addView(date);

        TextView snippet = new TextView(this);
        snippet.setText(entry.content);
        snippet.setTextColor(0xFF5B7575);
        snippet.setTextSize(13);
        snippet.setMaxLines(2);
        snippet.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams snippetParams = wrapWrap();
        snippetParams.width = LinearLayout.LayoutParams.MATCH_PARENT;
        snippetParams.topMargin = dp(6);
        card.addView(snippet, snippetParams);

        return card;
    }

    private void showComingSoonOnClick(int viewId, String label) {
        findViewById(viewId).setOnClickListener(v -> {
            String message = getString(R.string.toast_coming_soon_format, label);
            Toast.makeText(JournalActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }

    private LinearLayout.LayoutParams wrapWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
