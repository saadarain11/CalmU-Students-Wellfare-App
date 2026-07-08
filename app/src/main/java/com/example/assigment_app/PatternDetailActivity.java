package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PatternDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PATTERN = "pattern";

    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pattern_detail);

        String pattern = getIntent().getStringExtra(EXTRA_PATTERN);
        if (pattern == null) {
            pattern = "consistency";
        }

        PatternContent content = PatternContent.from(pattern);
        ((TextView) findViewById(R.id.text_detail_title)).setText(content.title);
        View backButton = findViewById(R.id.button_back);
        backButton.setOnClickListener(v -> returnToPatterns());
        findViewById(R.id.button_refresh).setOnClickListener(v ->
                Toast.makeText(this, "Refreshed sample insights.", Toast.LENGTH_SHORT).show());

        container = findViewById(R.id.detail_container);
        addSnapshot(content);
        for (DetailSection section : content.sections) {
            addSection(section);
        }
        addHelpfulButtons();
    }

    private void returnToPatterns() {
        if (isTaskRoot()) {
            Intent intent = new Intent(this, PatternsActivity.class);
            startActivity(intent);
        }
        finish();
    }

    private void addSnapshot(PatternContent content) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(22), dp(20), dp(20));
        card.setBackgroundResource(content.coolTone
                ? R.drawable.bg_detail_snapshot_cool
                : R.drawable.bg_detail_snapshot_warm);

        LinearLayout.LayoutParams cardParams = matchWrap();
        cardParams.setMargins(0, dp(20), 0, dp(18));
        container.addView(card, cardParams);

        TextView eyebrow = text(content.snapshotLabel, 16, 0xFFFFFFFF, true);
        card.addView(eyebrow);

        TextView headline = text(content.headline, 34, 0xFFFFFFFF, true);
        LinearLayout.LayoutParams headlineParams = wrapWrap();
        headlineParams.setMargins(0, dp(24), 0, 0);
        card.addView(headline, headlineParams);

        TextView subline = text(content.subline, 15, 0xFFFFFFFF, false);
        LinearLayout.LayoutParams sublineParams = wrapWrap();
        sublineParams.setMargins(0, dp(8), 0, 0);
        card.addView(subline, sublineParams);

        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams metricsParams = matchWrap();
        metricsParams.setMargins(0, dp(18), 0, 0);
        card.addView(metrics, metricsParams);

        for (int i = 0; i < content.metrics.length; i++) {
            LinearLayout metric = metricBox(content.metrics[i][0], content.metrics[i][1]);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(62), 1);
            if (i > 0) {
                params.setMargins(dp(10), 0, 0, 0);
            }
            metrics.addView(metric, params);
        }
    }

    private LinearLayout metricBox(String value, String label) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(10), 0, dp(8), 0);
        box.setBackgroundResource(R.drawable.bg_detail_metric);

        box.addView(text(value, 20, 0xFFFFFFFF, true));
        box.addView(text(label, 13, 0xFFEFEFEF, false));
        return box;
    }

    private void addSection(DetailSection section) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(18), dp(16), dp(18));
        card.setBackgroundResource(R.drawable.bg_detail_card);

        LinearLayout.LayoutParams params = matchWrap();
        params.setMargins(0, 0, 0, dp(16));
        container.addView(card, params);

        card.addView(text(section.title, 17, 0xFF073F43, true));

        TextView body = text(section.body, 14, 0xFF6E7B7D, false);
        LinearLayout.LayoutParams bodyParams = wrapWrap();
        bodyParams.setMargins(0, dp(4), 0, 0);
        card.addView(body, bodyParams);

        if (section.metrics != null) {
            LinearLayout metrics = new LinearLayout(this);
            metrics.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams metricRowParams = matchWrap();
            metricRowParams.setMargins(0, dp(16), 0, 0);
            card.addView(metrics, metricRowParams);

            for (int i = 0; i < section.metrics.length; i++) {
                LinearLayout box = metricBoxLight(section.metrics[i][0], section.metrics[i][1]);
                LinearLayout.LayoutParams metricParams = new LinearLayout.LayoutParams(0, dp(58), 1);
                if (i > 0) {
                    metricParams.setMargins(dp(10), 0, 0, 0);
                }
                metrics.addView(box, metricParams);
            }
        }

        if (section.chips != null) {
            for (String chip : section.chips) {
                TextView chipView = text(chip, 14, 0xFF007780, true);
                chipView.setBackgroundResource(R.drawable.bg_detail_chip);
                chipView.setPadding(dp(12), dp(8), dp(12), dp(8));
                LinearLayout.LayoutParams chipParams = wrapWrap();
                chipParams.setMargins(0, dp(10), 0, 0);
                card.addView(chipView, chipParams);
            }
        } else {
            TextView empty = text(section.emptyTitle, 14, 0xFF0B5054, true);
            LinearLayout.LayoutParams emptyParams = wrapWrap();
            emptyParams.setMargins(dp(16), dp(20), 0, 0);
            card.addView(empty, emptyParams);

            TextView emptyBody = text(section.emptyBody, 14, 0xFF6F7D7E, false);
            LinearLayout.LayoutParams emptyBodyParams = wrapWrap();
            emptyBodyParams.setMargins(dp(16), dp(2), 0, 0);
            card.addView(emptyBody, emptyBodyParams);
        }
    }

    private LinearLayout metricBoxLight(String value, String label) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(10), 0, dp(8), 0);
        box.setBackgroundColor(0x33FFFFFF);
        box.addView(text(value, 19, 0xFF0B5054, true));
        box.addView(text(label, 13, 0xFF7A8586, false));
        return box;
    }

    private void addHelpfulButtons() {
        TextView prompt = text("Was this section helpful?", 15, 0xFF0B5054, true);
        LinearLayout.LayoutParams promptParams = wrapWrap();
        promptParams.setMargins(dp(8), dp(8), 0, dp(10));
        container.addView(prompt, promptParams);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        container.addView(row, matchWrap());

        TextView helpful = helpfulButton("Helpful");
        TextView notHelpful = helpfulButton("Not Helpful");
        LinearLayout.LayoutParams first = new LinearLayout.LayoutParams(0, dp(44), 1);
        first.setMargins(dp(8), 0, dp(5), 0);
        LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(0, dp(44), 1);
        second.setMargins(dp(5), 0, dp(8), 0);
        row.addView(helpful, first);
        row.addView(notHelpful, second);
    }

    private TextView helpfulButton(String label) {
        TextView view = text(label, 14, 0xFF007780, true);
        view.setGravity(Gravity.CENTER);
        view.setBackgroundResource(R.drawable.bg_helpful_button);
        view.setOnClickListener(v ->
                Toast.makeText(this, "Thanks for the feedback.", Toast.LENGTH_SHORT).show());
        return view;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        }
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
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

    private static class DetailSection {
        final String title;
        final String body;
        final String emptyTitle;
        final String emptyBody;
        final String[][] metrics;
        final String[] chips;

        DetailSection(String title, String body, String emptyTitle, String emptyBody) {
            this(title, body, emptyTitle, emptyBody, null, null);
        }

        DetailSection(String title, String body, String emptyTitle, String emptyBody,
                      String[][] metrics, String[] chips) {
            this.title = title;
            this.body = body;
            this.emptyTitle = emptyTitle;
            this.emptyBody = emptyBody;
            this.metrics = metrics;
            this.chips = chips;
        }
    }

    private static class PatternContent {
        final String title;
        final String snapshotLabel;
        final String headline;
        final String subline;
        final String[][] metrics;
        final DetailSection[] sections;
        final boolean coolTone;

        PatternContent(String title, String snapshotLabel, String headline, String subline,
                       String[][] metrics, DetailSection[] sections, boolean coolTone) {
            this.title = title;
            this.snapshotLabel = snapshotLabel;
            this.headline = headline;
            this.subline = subline;
            this.metrics = metrics;
            this.sections = sections;
            this.coolTone = coolTone;
        }

        static PatternContent from(String pattern) {
            switch (pattern) {
                case "emotional":
                    return emotional();
                case "mood":
                    return mood();
                case "journal":
                    return journal();
                case "practice":
                    return practice();
                case "consistency":
                    return consistency("Consistency");
                case "goal":
                    return goalMomentum("Goal Momentum");
                default:
                    return sleep();
            }
        }

        private static PatternContent sleep() {
            return new PatternContent(
                    "Sleep Rhythm",
                    "Sleep Snapshot",
                    "No rhythm yet",
                    "Log sleep for a few nights to reveal bedtime drift and recovery windows.",
                    new String[][]{{"0", "Nights"}, {"--", "Avg sleep"}, {"--", "Bedtime"}},
                    new DetailSection[]{
                            new DetailSection("Sleep Window",
                                    "Tracks when you usually fall asleep and wake up.",
                                    "No pattern yet",
                                    "Add sleep entries to discover your natural rhythm."),
                            new DetailSection("Recovery Signals",
                                    "Compares sleep notes with mood and energy the next day.",
                                    "No pattern yet",
                                    "No recovery signal available yet."),
                            new DetailSection("Gentle Next Steps",
                                    "Small experiments that can make sleep easier to repeat.",
                                    "",
                                    "",
                                    null,
                                    new String[]{"Set a 20 minute wind-down reminder", "Keep phone away for one night", "Write tomorrow's first task before bed"})
                    },
                    true
            );
        }

        private static PatternContent emotional() {
            return new PatternContent(
                    "Emotional Landscape",
                    "Emotion Snapshot",
                    "0 logged emotions",
                    "Track moods to map what repeats, softens, or spikes across your week.",
                    new String[][]{{"0", "Calm"}, {"0", "Heavy"}, {"0", "Spikes"}},
                    new DetailSection[]{
                            new DetailSection("Recurring Feelings",
                                    "Finds emotions that appear often enough to become a pattern.",
                                    "No pattern yet",
                                    "Log a few check-ins to reveal recurring emotions."),
                            new DetailSection("Emotion Triggers",
                                    "Connects feelings with notes, habits, and time of day.",
                                    "No triggers yet",
                                    "Triggers appear after repeated entries."),
                            new DetailSection("Support Ideas",
                                    "Suggested actions based on the emotional pattern.",
                                    "",
                                    "",
                                    null,
                                    new String[]{"Name the feeling once a day", "Use a 60 second grounding check", "Write one sentence about what changed"})
                    },
                    true
            );
        }

        private static PatternContent mood() {
            return new PatternContent(
                    "Mood Transitions",
                    "Transition Snapshot",
                    "0 transitions mapped",
                    "Mood transitions show what tends to follow what over time.",
                    new String[][]{{"0", "Rises"}, {"0", "Drops"}, {"0", "Stable"}},
                    new DetailSection[]{
                            new DetailSection("Before and After",
                                    "Shows what moods usually come before a shift.",
                                    "No transition yet",
                                    "More mood logs are needed before transitions appear."),
                            new DetailSection("Recovery Paths",
                                    "Highlights what seems to help after a difficult mood.",
                                    "No recovery path yet",
                                    "Try logging what you did after each check-in."),
                            new DetailSection("Mood Experiments",
                                    "Small experiments for learning what helps your mood move.",
                                    "",
                                    "",
                                    null,
                                    new String[]{"Take a two minute walk after stress", "Message one safe person", "Track mood before and after journaling"})
                    },
                    true
            );
        }

        private static PatternContent journal() {
            return new PatternContent(
                    "Journal Patterns",
                    "Journal Snapshot",
                    "0 entries analyzed",
                    "Cadence, tags, and sentiment will appear after journaling.",
                    new String[][]{{"0", "Entries"}, {"0", "Tags"}, {"--", "Tone"}},
                    new DetailSection[]{
                            new DetailSection("Writing Cadence",
                                    "Tracks when journaling is becoming part of your rhythm.",
                                    "No pattern yet",
                                    "No journal entries recorded yet."),
                            new DetailSection("Common Themes",
                                    "Finds repeated themes from your notes.",
                                    "No themes yet",
                                    "Themes unlock after a few entries."),
                            new DetailSection("Prompt Ideas",
                                    "Prompts that help create useful pattern data.",
                                    "",
                                    "",
                                    null,
                                    new String[]{"What felt heavy today?", "What gave you a little energy?", "What do you want tomorrow-you to remember?"})
                    },
                    false
            );
        }

        private static PatternContent practice() {
            return new PatternContent(
                    "Practice Patterns",
                    "Practice Snapshot",
                    "0 mindful minutes",
                    "Breathing, meditation, and grounding practices will build this pattern.",
                    new String[][]{{"0", "Sessions"}, {"0", "Minutes"}, {"0", "Streak"}},
                    new DetailSection[]{
                            new DetailSection("Practice Mix",
                                    "Shows which practices you return to most often.",
                                    "No practice yet",
                                    "Complete a breathing or mindfulness session to start."),
                            new DetailSection("Best Time",
                                    "Finds when practice feels easiest to repeat.",
                                    "No timing pattern yet",
                                    "Practice at different times to reveal this."),
                            new DetailSection("Starter Practices",
                                    "Low-friction options to try this week.",
                                    "",
                                    "",
                                    null,
                                    new String[]{"Box breathing for 1 minute", "Body scan before sleep", "Mindful walk after class"})
                    },
                    false
            );
        }

        private static PatternContent consistency(String title) {
            return new PatternContent(
                    title,
                    "Consistency Snapshot",
                    "Level 1 • 0 XP",
                    "No streaks yet • 0 active challenges\n100 XP to reach level 2",
                    new String[][]{{"0", "7-day XP"}, {"0", "Streaks"}, {"0", "Completed"}},
                    new DetailSection[]{
                            new DetailSection("Habit Streaks",
                                    "Current and longest runs by habit so you know where consistency is strongest.",
                                    "No pattern yet",
                                    "No streaks tracked yet. Complete activities for a few days to unlock this section."),
                            new DetailSection("XP Momentum",
                                    "XP earned in the last 7 days to reveal your pace and active days.",
                                    "No pattern yet",
                                    "No XP earned in the last 7 days."),
                            new DetailSection("Challenge Progress",
                                    "Track what is active, what is next, and what is already completed.",
                                    "No pattern yet",
                                    "No challenges available yet.",
                                    new String[][]{{"0", "Active"}, {"0", "Available"}, {"0", "Completed"}},
                                    null),
                            new DetailSection("Achievements",
                                    "Milestones already unlocked and total XP earned from achievements.",
                                    "No pattern yet",
                                    "No achievements unlocked yet."),
                            new DetailSection("Today's Activity Mix",
                                    "Signals already logged today across habits.",
                                    "No activity logged yet today.",
                                    "")
                    },
                    false
            );
        }

        private static PatternContent goalMomentum(String title) {
            return new PatternContent(
                    title,
                    title + " Snapshot",
                    "0% avg completion",
                    "0 active • 0 completed • 0 at risk\n0% of active goals currently on track",
                    new String[][]{{"0", "Active"}, {"0", "At risk"}, {"0%", "On track"}},
                    new DetailSection[]{
                            new DetailSection("Momentum Board",
                                    "Current pace, projected finish, and status for each active goal.",
                                    "No active goals",
                                    "No active goals yet."),
                            new DetailSection("At-Risk Goals",
                                    "Goals that need attention due to deadlines or pace drift.",
                                    "No active goals",
                                    "No at-risk goals right now. Keep this momentum."),
                            new DetailSection("Time Horizon",
                                    "Where your goals stand in upcoming windows.",
                                    "No active goals right now.",
                                    "",
                                    new String[][]{{"0", "Due in 7 days"}, {"0", "No due date"}, {"0", "Completed"}},
                                    null),
                            new DetailSection("Next Goal Ideas",
                                    "Available templates you are not currently tracking.",
                                    "",
                                    "",
                                    null,
                                    new String[]{"Chat with Aura 5 times this week", "Journal 3 times this week",
                                            "Journal daily for 7 days", "Practice mindfulness 3 times this week",
                                            "Track mood daily for 7 days"})
                    },
                    true
            );
        }
    }
}
