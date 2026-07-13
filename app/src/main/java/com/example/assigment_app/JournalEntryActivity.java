package com.example.assigment_app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

public class JournalEntryActivity extends AppCompatActivity {

    private static final String PROMPT_PREFS_NAME = "calmu_journal_prompts";
    private static final int SHUFFLES_PER_VISIT = 2;

    private final int[] moodChipIds = {R.id.mood_happy, R.id.mood_good, R.id.mood_neutral, R.id.mood_low};
    private final String[] moodValues = {JournalMood.HAPPY, JournalMood.GOOD, JournalMood.NEUTRAL, JournalMood.LOW};

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private String[] prompts;
    private int currentPromptIndex;
    private int shufflesRemaining = SHUFFLES_PER_VISIT;

    private String selectedMood;

    private TextView promptText;
    private TextView shufflesRemainingText;
    private TextView shuffleButton;
    private TextView wordCountText;
    private EditText contentInput;
    private MaterialButton saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal_entry);

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        promptText = findViewById(R.id.text_prompt);
        shufflesRemainingText = findViewById(R.id.text_shuffles_remaining);
        shuffleButton = findViewById(R.id.button_shuffle);
        wordCountText = findViewById(R.id.text_word_count);
        contentInput = findViewById(R.id.input_content);
        saveButton = findViewById(R.id.button_save);

        prompts = buildPrompts();
        currentPromptIndex = pickNextPromptIndex();
        updatePromptDisplay();

        findViewById(R.id.button_back).setOnClickListener(v -> finish());
        findViewById(R.id.button_info).setOnClickListener(v ->
                Toast.makeText(this, R.string.journal_entry_tip, Toast.LENGTH_SHORT).show());

        shuffleButton.setOnClickListener(v -> onShuffleClicked());

        for (int i = 0; i < moodChipIds.length; i++) {
            int index = i;
            findViewById(moodChipIds[i]).setOnClickListener(v -> onMoodSelected(moodValues[index]));
        }

        updateWordCount(0);
        contentInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String trimmed = s.toString().trim();
                int wordCount = TextUtils.isEmpty(trimmed) ? 0 : trimmed.split("\\s+").length;
                updateWordCount(wordCount);
                updateSaveButtonState();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        saveButton.setOnClickListener(v -> onSaveClicked());
    }

    private String[] buildPrompts() {
        DatabaseHelper.User user = databaseHelper.getUserByEmail(sessionManager.getEmail());
        String firstName = "there";
        if (user != null && !TextUtils.isEmpty(user.name)) {
            firstName = user.name.trim().split("\\s+")[0];
        }

        return new String[]{
                getString(R.string.journal_prompt_1, firstName),
                getString(R.string.journal_prompt_2, firstName),
                getString(R.string.journal_prompt_3, firstName),
                getString(R.string.journal_prompt_4, firstName),
                getString(R.string.journal_prompt_5, firstName)
        };
    }

    private int pickNextPromptIndex() {
        SharedPreferences prefs = getSharedPreferences(PROMPT_PREFS_NAME, MODE_PRIVATE);
        int lastIndex = prefs.getInt("last_prompt_index_" + sessionManager.getEmail(), -1);
        int nextIndex = (lastIndex + 1) % prompts.length;
        prefs.edit().putInt("last_prompt_index_" + sessionManager.getEmail(), nextIndex).apply();
        return nextIndex;
    }

    private void onShuffleClicked() {
        if (shufflesRemaining <= 0) {
            return;
        }
        currentPromptIndex = (currentPromptIndex + 1) % prompts.length;
        shufflesRemaining--;
        updatePromptDisplay();
    }

    private void updatePromptDisplay() {
        promptText.setText(prompts[currentPromptIndex]);
        shufflesRemainingText.setText(getString(R.string.journal_entry_shuffles_remaining_format, shufflesRemaining));
        shuffleButton.setEnabled(shufflesRemaining > 0);
        shuffleButton.setAlpha(shufflesRemaining > 0 ? 1f : 0.4f);
    }

    private void onMoodSelected(String mood) {
        selectedMood = mood;
        for (int i = 0; i < moodChipIds.length; i++) {
            TextView chip = findViewById(moodChipIds[i]);
            boolean isSelected = moodValues[i].equals(mood);
            chip.setBackgroundResource(isSelected
                    ? R.drawable.bg_duration_chip_selected
                    : R.drawable.bg_duration_chip_unselected);
            chip.setTextColor(ContextCompat.getColor(this, isSelected ? R.color.white : R.color.calmu_text_primary));
        }
        updateSaveButtonState();
    }

    private void updateWordCount(int wordCount) {
        wordCountText.setText(getString(R.string.journal_entry_word_count_format, wordCount));
    }

    private void updateSaveButtonState() {
        boolean hasContent = !TextUtils.isEmpty(contentInput.getText().toString().trim());
        boolean canSave = hasContent && selectedMood != null;
        saveButton.setEnabled(canSave);
        saveButton.setBackgroundTintList(ContextCompat.getColorStateList(this,
                canSave ? R.color.calmu_primary : R.color.calmu_disabled_button));
    }

    private void onSaveClicked() {
        String email = sessionManager.getEmail();
        if (databaseHelper.getJournalEntryCount(email) >= DatabaseHelper.FREE_JOURNAL_ENTRY_LIMIT) {
            Toast.makeText(this, R.string.journal_limit_reached_message, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String content = contentInput.getText().toString().trim();
        databaseHelper.insertJournalEntry(email, selectedMood, content);
        Toast.makeText(this, R.string.journal_entry_save_success, Toast.LENGTH_SHORT).show();
        finish();
    }
}
