package com.example.assigment_app;

import java.util.Arrays;
import java.util.List;

public class Meditation {

    public static final String SLEEP = "Sleep";
    public static final String ANXIETY = "Anxiety";
    public static final String RELAX = "Relax";

    public static final String TODAYS_PICK_ID = "hundred_seconds_reset";

    public final String id;
    public final String title;
    public final String category;
    public final int durationSeconds;
    public final int audioResId;
    public final int cardBackgroundRes;

    public Meditation(String id, String title, String category, int durationSeconds,
                       int audioResId, int cardBackgroundRes) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.durationSeconds = durationSeconds;
        this.audioResId = audioResId;
        this.cardBackgroundRes = cardBackgroundRes;
    }

    public static List<Meditation> all() {
        return Arrays.asList(
                new Meditation("seashore_calm", "Seashore Calm", ANXIETY, 60,
                        R.raw.sound_sea_waves, R.drawable.bg_meditation_seashore),
                new Meditation(TODAYS_PICK_ID, "100 Seconds Reset", ANXIETY, 60,
                        0, R.drawable.bg_meditation_hundred_seconds),
                new Meditation("evening_meadow", "Evening Meadow", RELAX, 60,
                        0, R.drawable.bg_meditation_evening_meadow),
                new Meditation("micro_unwind", "Micro Unwind", RELAX, 60,
                        R.raw.sound_wind, R.drawable.bg_meditation_micro_unwind),
                new Meditation("night_garden", "Night Garden", SLEEP, 60,
                        R.raw.sound_night_garden, R.drawable.bg_meditation_night_garden),
                new Meditation("quick_sleep_drift", "Quick Sleep Drift", SLEEP, 60,
                        0, R.drawable.bg_meditation_quick_sleep)
        );
    }
}
