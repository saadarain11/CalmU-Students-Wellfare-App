package com.example.assigment_app;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

// This Activity shows the full-screen "choose an emotion" popup for one
// mood category (Vibrant, Settled, Agitated, or Drained). It is opened
// from MoodTrackerActivity, which tells it which category to show through
// an Intent extra (EXTRA_MOOD_CATEGORY).
//
// NOTE: This is only a prototype. There is no database or Firebase, so
// "logging" a mood just shows a success message and closes the screen -
// nothing is actually saved anywhere.
public class MoodDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MOOD_CATEGORY = "extra_mood_category";
    public static final String CATEGORY_VIBRANT = "vibrant";
    public static final String CATEGORY_SETTLED = "settled";
    public static final String CATEGORY_AGITATED = "agitated";
    public static final String CATEGORY_DRAINED = "drained";

    // The 5 emotion cards for whichever category is showing, and which
    // one (if any) the user has tapped so far.
    private final View[] emotionCards = new View[5];
    private int selectedIndex = -1;

    // The emoji/labels for the category currently on screen, so we know
    // exactly what to save once the user picks one and taps "Log it".
    private String[] currentEmojis;
    private String[] currentLabels;
    private String currentCategory;

    private MaterialButton buttonLog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mood_detail);

        String category = getIntent().getStringExtra(EXTRA_MOOD_CATEGORY);
        if (category == null) {
            category = CATEGORY_VIBRANT;
        }

        setUpCardIds();
        applyCategory(category);

        findViewById(R.id.button_close).setOnClickListener(v -> finish());

        // Tapping "Log it" only works once a feeling has been picked -
        // the button is disabled/renamed until selectedIndex changes.
        buttonLog = findViewById(R.id.button_log);
        buttonLog.setOnClickListener(v -> {
            if (selectedIndex != -1) {
                // Save the picked emotion so MoodTrackerActivity (and the
                // Today page's Mood card) can show it as the latest mood.
                TodayPrototypeStore store = new TodayPrototypeStore(this);
                store.saveMood(currentEmojis[selectedIndex], currentLabels[selectedIndex], currentCategory);
            }
            Toast.makeText(this, R.string.mood_log_success_message, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    // Finds the 5 emotion card containers so we can loop over them later
    // instead of repeating the same code 5 times.
    private void setUpCardIds() {
        emotionCards[0] = findViewById(R.id.emotion_card_1);
        emotionCards[1] = findViewById(R.id.emotion_card_2);
        emotionCards[2] = findViewById(R.id.emotion_card_3);
        emotionCards[3] = findViewById(R.id.emotion_card_4);
        emotionCards[4] = findViewById(R.id.emotion_card_5);

        for (int i = 0; i < emotionCards.length; i++) {
            int index = i;
            emotionCards[i].setOnClickListener(v -> selectEmotion(index));
        }
    }

    // Sets up the whole screen (background color, title, badge, and the
    // 5 emotion emoji/labels) for whichever mood category was passed in.
    private void applyCategory(String category) {
        int backgroundColorRes;
        int titleRes;
        int labelRes;
        String[] emojis;
        String[] labels;

        switch (category) {
            case CATEGORY_SETTLED:
                backgroundColorRes = R.color.calmu_mood_settled;
                titleRes = R.string.mood_detail_title_settled;
                labelRes = R.string.mood_label_settled;
                emojis = new String[]{"😌", "🙏", "🎯", "🕊️", "😌"};
                labels = new String[]{"Relaxed", "Grateful", "Focused", "Peaceful", "Satisfied"};
                break;
            case CATEGORY_AGITATED:
                backgroundColorRes = R.color.calmu_mood_agitated;
                titleRes = R.string.mood_detail_title_agitated;
                labelRes = R.string.mood_label_agitated;
                emojis = new String[]{"😰", "😟", "🤯", "🏃", "😫"};
                labels = new String[]{"Stressed", "Anxious", "Overwhelmed", "Frantic", "Restless"};
                break;
            case CATEGORY_DRAINED:
                backgroundColorRes = R.color.calmu_mood_drained;
                titleRes = R.string.mood_detail_title_drained;
                labelRes = R.string.mood_label_drained;
                emojis = new String[]{"😴", "😢", "😔", "😐", "😞"};
                labels = new String[]{"Tired", "Sad", "Lonely", "Bored", "Hopeless"};
                break;
            case CATEGORY_VIBRANT:
            default:
                backgroundColorRes = R.color.calmu_mood_vibrant;
                titleRes = R.string.mood_detail_title_vibrant;
                labelRes = R.string.mood_label_vibrant;
                emojis = new String[]{"😍", "😁", "😊", "🚀", "😄"};
                labels = new String[]{"Excited", "Happy", "Proud", "Motivated", "Joyful"};
                break;
        }

        // Remember these so buttonLog's click listener knows exactly what
        // to save once the user picks one and taps "Log it".
        currentEmojis = emojis;
        currentLabels = labels;
        currentCategory = category;

        findViewById(R.id.mood_detail_root).setBackgroundColor(ContextCompat.getColor(this, backgroundColorRes));
        ((TextView) findViewById(R.id.text_title)).setText(titleRes);
        ((TextView) findViewById(R.id.text_mood_label)).setText(labelRes);

        String moodName = getMoodCategoryName(category);
        ((TextView) findViewById(R.id.text_all_feelings))
                .setText(getString(R.string.mood_detail_all_feelings_format, moodName));

        int[] emojiIds = {R.id.emotion_emoji_1, R.id.emotion_emoji_2, R.id.emotion_emoji_3,
                R.id.emotion_emoji_4, R.id.emotion_emoji_5};
        int[] labelIds = {R.id.emotion_label_1, R.id.emotion_label_2, R.id.emotion_label_3,
                R.id.emotion_label_4, R.id.emotion_label_5};

        for (int i = 0; i < 5; i++) {
            ((TextView) findViewById(emojiIds[i])).setText(emojis[i]);
            ((TextView) findViewById(labelIds[i])).setText(labels[i]);
        }
    }

    private String getMoodCategoryName(String category) {
        switch (category) {
            case CATEGORY_SETTLED:
                return getString(R.string.mood_name_settled);
            case CATEGORY_AGITATED:
                return getString(R.string.mood_name_agitated);
            case CATEGORY_DRAINED:
                return getString(R.string.mood_name_drained);
            case CATEGORY_VIBRANT:
            default:
                return getString(R.string.mood_name_vibrant);
        }
    }

    // Called when the user taps one of the 5 emotion cards. It marks that
    // card as selected (white border) and un-marks the others, then turns
    // the Log button on.
    private void selectEmotion(int index) {
        selectedIndex = index;
        for (int i = 0; i < emotionCards.length; i++) {
            emotionCards[i].setBackgroundResource(i == index
                    ? R.drawable.bg_emotion_card_selected
                    : R.drawable.bg_emotion_card);
        }
        updateLogButton();
    }

    // Before a feeling is picked, the Log button is disabled and says
    // "Choose a feeling". Once one is picked, it turns into an active
    // "Log it" button.
    private void updateLogButton() {
        boolean hasSelection = selectedIndex != -1;
        buttonLog.setEnabled(hasSelection);
        buttonLog.setAlpha(hasSelection ? 1f : 0.6f);
        buttonLog.setText(hasSelection ? R.string.mood_log_button_active : R.string.mood_log_button_default);
    }
}
