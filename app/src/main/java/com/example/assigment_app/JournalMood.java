package com.example.assigment_app;

public class JournalMood {

    public static final String HAPPY = "Happy";
    public static final String GOOD = "Good";
    public static final String NEUTRAL = "Neutral";
    public static final String LOW = "Low";

    public static final String[] ALL = {HAPPY, GOOD, NEUTRAL, LOW};

    public static String emojiFor(String mood) {
        if (HAPPY.equals(mood)) {
            return "😄";
        } else if (GOOD.equals(mood)) {
            return "🙂";
        } else if (LOW.equals(mood)) {
            return "😔";
        }
        return "😐";
    }
}
