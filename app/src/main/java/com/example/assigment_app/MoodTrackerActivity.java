package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// This Activity shows the CalmU Mood Tracker screen: the 4 mood category
// cards (Vibrant, Settled, Agitated, Drained) and a "latest mood" card at
// the bottom.
// NOTE: This is only a prototype. There is no real saved mood history (no
// database) - the "latest mood" card just reads whatever was last saved
// through TodayPrototypeStore, and falls back to a friendly sample
// ("Excited") if nothing has been logged yet.
public class MoodTrackerActivity extends AppCompatActivity {

    private TodayPrototypeStore store;
    private TextView textLatestMoodEmoji;
    private TextView textLatestMoodLabel;
    private View viewLatestMoodAccent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_tracker);

        store = new TodayPrototypeStore(this);
        textLatestMoodEmoji = findViewById(R.id.text_latest_mood_emoji);
        textLatestMoodLabel = findViewById(R.id.text_latest_mood_label);
        viewLatestMoodAccent = findViewById(R.id.view_latest_mood_accent);

        // Tapping the back arrow closes this screen and returns to
        // TodayActivity, because that is the screen that opened this one.
        findViewById(R.id.text_back).setOnClickListener(v -> finish());

        // Tapping any mood category card opens MoodDetailActivity, and
        // tells it which category was tapped through an Intent extra.
        openMoodDetailOnClick(R.id.card_vibrant, MoodDetailActivity.CATEGORY_VIBRANT);
        openMoodDetailOnClick(R.id.card_settled, MoodDetailActivity.CATEGORY_SETTLED);
        openMoodDetailOnClick(R.id.card_agitated, MoodDetailActivity.CATEGORY_AGITATED);
        openMoodDetailOnClick(R.id.card_drained, MoodDetailActivity.CATEGORY_DRAINED);
    }

    // onResume runs again every time the user comes back from
    // MoodDetailActivity, so this is where we refresh the latest-mood
    // card to show whatever was just logged (if anything).
    @Override
    protected void onResume() {
        super.onResume();
        refreshLatestMood();
    }

    private void refreshLatestMood() {
        String category = store.getMoodCategory(MoodDetailActivity.CATEGORY_VIBRANT);

        String emoji = store.getMoodEmoji(getString(R.string.mood_sample_emoji));
        String label = store.getMoodLabel(getString(R.string.mood_sample_label));
        textLatestMoodEmoji.setText(emoji);
        textLatestMoodLabel.setText(label);

        // Match the accent bar + text color to whichever category the
        // mood belongs to, same colors used on the category cards above.
        int colorRes;
        int accentDrawableRes;
        switch (category) {
            case MoodDetailActivity.CATEGORY_SETTLED:
                colorRes = R.color.calmu_mood_settled;
                accentDrawableRes = R.drawable.bg_mood_settled;
                break;
            case MoodDetailActivity.CATEGORY_AGITATED:
                colorRes = R.color.calmu_mood_agitated;
                accentDrawableRes = R.drawable.bg_mood_agitated;
                break;
            case MoodDetailActivity.CATEGORY_DRAINED:
                colorRes = R.color.calmu_mood_drained;
                accentDrawableRes = R.drawable.bg_mood_drained;
                break;
            case MoodDetailActivity.CATEGORY_VIBRANT:
            default:
                colorRes = R.color.calmu_mood_vibrant;
                accentDrawableRes = R.drawable.bg_mood_vibrant;
                break;
        }
        textLatestMoodLabel.setTextColor(ContextCompat.getColor(this, colorRes));
        viewLatestMoodAccent.setBackgroundResource(accentDrawableRes);

        // Show today's date next to the mood, e.g. "7/11/2026".
        SimpleDateFormat dateFormat = new SimpleDateFormat("M/d/yyyy", Locale.getDefault());
        ((TextView) findViewById(R.id.text_latest_mood_date)).setText(dateFormat.format(new Date()));
    }

    private void openMoodDetailOnClick(int cardViewId, String category) {
        findViewById(cardViewId).setOnClickListener(v -> {
            Intent intent = new Intent(MoodTrackerActivity.this, MoodDetailActivity.class);
            intent.putExtra(MoodDetailActivity.EXTRA_MOOD_CATEGORY, category);
            startActivity(intent);
        });
    }
}
