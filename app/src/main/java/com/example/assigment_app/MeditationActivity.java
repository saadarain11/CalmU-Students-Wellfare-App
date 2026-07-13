package com.example.assigment_app;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MeditationActivity extends AppCompatActivity {

    private static final String FAVORITES_PREFS_NAME = "calmu_meditation_favorites";
    private static final long TICK_INTERVAL_MS = 1000L;

    private static class CardViewSet {
        final TextView durationView;
        final TextView playButton;

        CardViewSet(TextView durationView, TextView playButton) {
            this.durationView = durationView;
            this.playButton = playButton;
        }
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tickRunnable = this::onTick;

    private final Map<String, List<CardViewSet>> viewsByMeditationId = new HashMap<>();
    private final Map<String, TextView> favoriteButtonsById = new HashMap<>();
    private final Map<String, View> rowByCategory = new HashMap<>();

    private List<Meditation> allMeditations;
    private String selectedCategory = Meditation.SLEEP;
    private boolean isFavoritesTab = false;

    private String playingId;
    private MediaPlayer mediaPlayer;
    private int remainingSeconds;

    private LinearLayout gridContainer;
    private View favoritesEmptyState;
    private LinearLayout categoryChipRow;
    private TextView tabLibrary;
    private TextView tabFavorites;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meditation);

        allMeditations = Meditation.all();

        findViewById(R.id.button_back).setOnClickListener(v -> finish());
        bindGreeting();

        gridContainer = findViewById(R.id.grid_container);
        favoritesEmptyState = findViewById(R.id.favorites_empty_state);
        categoryChipRow = findViewById(R.id.category_chip_row);
        tabLibrary = findViewById(R.id.tab_library);
        tabFavorites = findViewById(R.id.tab_favorites);

        rowByCategory.put(Meditation.SLEEP, findViewById(R.id.row_sleep));
        rowByCategory.put(Meditation.ANXIETY, findViewById(R.id.row_anxiety));
        rowByCategory.put(Meditation.RELAX, findViewById(R.id.row_relax));

        bindTodaysPick();
        bindGridCards();

        tabLibrary.setOnClickListener(v -> switchTab(false));
        tabFavorites.setOnClickListener(v -> switchTab(true));

        findViewById(R.id.chip_sleep).setOnClickListener(v -> switchCategory(Meditation.SLEEP));
        findViewById(R.id.chip_anxiety).setOnClickListener(v -> switchCategory(Meditation.ANXIETY));
        findViewById(R.id.chip_relax).setOnClickListener(v -> switchCategory(Meditation.RELAX));

        render();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopPlayback(true);
    }

    private void bindGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int greetingRes;
        if (hour < 12) {
            greetingRes = R.string.meditation_greeting_morning;
        } else if (hour < 17) {
            greetingRes = R.string.meditation_greeting_afternoon;
        } else {
            greetingRes = R.string.meditation_greeting_evening;
        }
        ((TextView) findViewById(R.id.text_greeting)).setText(greetingRes);
    }

    private Meditation findMeditation(String id) {
        for (Meditation meditation : allMeditations) {
            if (meditation.id.equals(id)) {
                return meditation;
            }
        }
        throw new IllegalArgumentException("Unknown meditation id: " + id);
    }

    private void bindTodaysPick() {
        Meditation pick = findMeditation(Meditation.TODAYS_PICK_ID);

        TextView categoryTag = findViewById(R.id.text_pick_category_tag);
        TextView title = findViewById(R.id.text_pick_title);
        TextView duration = findViewById(R.id.text_pick_duration);
        TextView playButton = findViewById(R.id.button_pick_play);

        categoryTag.setText(pick.category);
        title.setText(pick.title);
        duration.setText(getString(R.string.meditation_idle_duration_format, pick.durationSeconds / 60));

        playButton.setOnClickListener(v -> togglePlay(pick));
        registerViewSet(pick.id, duration, playButton);
    }

    private void bindGridCards() {
        bindCard(R.id.card_night_garden, findMeditation("night_garden"));
        bindCard(R.id.card_quick_sleep_drift, findMeditation("quick_sleep_drift"));
        bindCard(R.id.card_seashore_calm, findMeditation("seashore_calm"));
        bindCard(R.id.card_hundred_seconds_reset, findMeditation(Meditation.TODAYS_PICK_ID));
        bindCard(R.id.card_evening_meadow, findMeditation("evening_meadow"));
        bindCard(R.id.card_micro_unwind, findMeditation("micro_unwind"));
    }

    private void bindCard(int cardRootId, Meditation meditation) {
        View card = findViewById(cardRootId);
        card.setBackgroundResource(meditation.cardBackgroundRes);

        ((TextView) card.findViewById(R.id.text_card_category)).setText(meditation.category);
        ((TextView) card.findViewById(R.id.text_card_title)).setText(meditation.title);

        TextView duration = card.findViewById(R.id.text_card_duration);
        duration.setText(getString(R.string.meditation_idle_duration_format, meditation.durationSeconds / 60));

        TextView playButton = card.findViewById(R.id.button_card_play);
        playButton.setOnClickListener(v -> togglePlay(meditation));

        TextView favoriteButton = card.findViewById(R.id.button_card_favorite);
        favoriteButton.setOnClickListener(v -> toggleFavorite(meditation.id));
        favoriteButtonsById.put(meditation.id, favoriteButton);
        updateFavoriteIcon(meditation.id);

        registerViewSet(meditation.id, duration, playButton);
    }

    private void registerViewSet(String meditationId, TextView duration, TextView playButton) {
        List<CardViewSet> sets = viewsByMeditationId.get(meditationId);
        if (sets == null) {
            sets = new ArrayList<>();
            viewsByMeditationId.put(meditationId, sets);
        }
        sets.add(new CardViewSet(duration, playButton));
    }

    private void switchTab(boolean favorites) {
        isFavoritesTab = favorites;
        tabLibrary.setTextColor(ContextCompat.getColor(this, favorites ? R.color.calmu_text_secondary : R.color.calmu_primary));
        tabLibrary.setTypeface(null, favorites ? android.graphics.Typeface.NORMAL : android.graphics.Typeface.BOLD);
        tabFavorites.setTextColor(ContextCompat.getColor(this, favorites ? R.color.calmu_primary : R.color.calmu_text_secondary));
        tabFavorites.setTypeface(null, favorites ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        render();
    }

    private void switchCategory(String category) {
        selectedCategory = category;
        render();
    }

    private void render() {
        if (isFavoritesTab) {
            categoryChipRow.setVisibility(View.GONE);
            renderFavorites();
        } else {
            categoryChipRow.setVisibility(View.VISIBLE);
            favoritesEmptyState.setVisibility(View.GONE);
            gridContainer.setVisibility(View.VISIBLE);
            updateChipSelection();
            renderLibrary();
        }
    }

    private void renderLibrary() {
        for (Map.Entry<String, View> entry : rowByCategory.entrySet()) {
            boolean isSelectedRow = entry.getKey().equals(selectedCategory);
            entry.getValue().setVisibility(isSelectedRow ? View.VISIBLE : View.GONE);
            setRowChildrenVisible(entry.getValue(), true);
        }
    }

    private void renderFavorites() {
        boolean anyFavorite = false;

        for (Meditation meditation : allMeditations) {
            View card = findCardViewFor(meditation.id);
            boolean isFavorite = isFavorite(meditation.id);
            card.setVisibility(isFavorite ? View.VISIBLE : View.GONE);
            anyFavorite = anyFavorite || isFavorite;
        }

        for (View row : rowByCategory.values()) {
            LinearLayout rowLayout = (LinearLayout) row;
            boolean rowHasVisibleChild = false;
            for (int i = 0; i < rowLayout.getChildCount(); i++) {
                if (rowLayout.getChildAt(i).getVisibility() == View.VISIBLE) {
                    rowHasVisibleChild = true;
                    break;
                }
            }
            row.setVisibility(rowHasVisibleChild ? View.VISIBLE : View.GONE);
        }

        gridContainer.setVisibility(anyFavorite ? View.VISIBLE : View.GONE);
        favoritesEmptyState.setVisibility(anyFavorite ? View.GONE : View.VISIBLE);
    }

    private void setRowChildrenVisible(View row, boolean visible) {
        LinearLayout rowLayout = (LinearLayout) row;
        for (int i = 0; i < rowLayout.getChildCount(); i++) {
            rowLayout.getChildAt(i).setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private View findCardViewFor(String meditationId) {
        switch (meditationId) {
            case "night_garden":
                return findViewById(R.id.card_night_garden);
            case "quick_sleep_drift":
                return findViewById(R.id.card_quick_sleep_drift);
            case "seashore_calm":
                return findViewById(R.id.card_seashore_calm);
            case "evening_meadow":
                return findViewById(R.id.card_evening_meadow);
            case "micro_unwind":
                return findViewById(R.id.card_micro_unwind);
            default:
                return findViewById(R.id.card_hundred_seconds_reset);
        }
    }

    private void updateChipSelection() {
        bindChip(R.id.chip_sleep, Meditation.SLEEP);
        bindChip(R.id.chip_anxiety, Meditation.ANXIETY);
        bindChip(R.id.chip_relax, Meditation.RELAX);
    }

    private void bindChip(int chipId, String category) {
        TextView chip = findViewById(chipId);
        boolean isSelected = category.equals(selectedCategory);
        chip.setBackgroundResource(isSelected ? R.drawable.bg_duration_chip_selected : R.drawable.bg_duration_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(this, isSelected ? R.color.white : R.color.calmu_text_primary));
        chip.setTypeface(null, isSelected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
    }

    private boolean isFavorite(String meditationId) {
        return getSharedPreferences(FAVORITES_PREFS_NAME, MODE_PRIVATE).getBoolean("fav_" + meditationId, false);
    }

    private void toggleFavorite(String meditationId) {
        boolean newValue = !isFavorite(meditationId);
        getSharedPreferences(FAVORITES_PREFS_NAME, MODE_PRIVATE).edit()
                .putBoolean("fav_" + meditationId, newValue)
                .apply();
        updateFavoriteIcon(meditationId);
        if (isFavoritesTab) {
            render();
        }
    }

    private void updateFavoriteIcon(String meditationId) {
        TextView button = favoriteButtonsById.get(meditationId);
        if (button == null) {
            return;
        }
        boolean isFavorite = isFavorite(meditationId);
        button.setText(isFavorite ? "♥" : "♡");
        button.setTextColor(ContextCompat.getColor(this, isFavorite ? R.color.calmu_danger : R.color.white));
    }

    private void togglePlay(Meditation meditation) {
        if (meditation.id.equals(playingId)) {
            stopPlayback(true);
            return;
        }

        stopPlayback(true);

        playingId = meditation.id;
        remainingSeconds = meditation.durationSeconds;

        if (meditation.audioResId != 0) {
            mediaPlayer = MediaPlayer.create(this, meditation.audioResId);
            if (mediaPlayer != null) {
                mediaPlayer.setLooping(true);
                mediaPlayer.start();
            }
        }

        updatePlayingViews();
        handler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
    }

    private void onTick() {
        remainingSeconds--;
        if (remainingSeconds <= 0) {
            stopPlayback(true);
            return;
        }
        updatePlayingViews();
        handler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
    }

    private void updatePlayingViews() {
        List<CardViewSet> sets = viewsByMeditationId.get(playingId);
        if (sets == null) {
            return;
        }
        String timeText = String.format(Locale.getDefault(), "%d:%02d", remainingSeconds / 60, remainingSeconds % 60);
        for (CardViewSet set : sets) {
            set.durationView.setText(timeText);
            set.playButton.setText("⏸");
        }
    }

    private void stopPlayback(boolean resetToIdle) {
        handler.removeCallbacks(tickRunnable);

        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (resetToIdle && playingId != null) {
            Meditation meditation = findMeditation(playingId);
            List<CardViewSet> sets = viewsByMeditationId.get(playingId);
            if (sets != null) {
                String idleText = getString(R.string.meditation_idle_duration_format, meditation.durationSeconds / 60);
                for (CardViewSet set : sets) {
                    set.durationView.setText(idleText);
                    set.playButton.setText("▶");
                }
            }
        }

        playingId = null;
    }
}
