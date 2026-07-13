package com.example.assigment_app;

public class BreathingTechnique {

    public static final String FOUR_SEVEN_EIGHT = "4_7_8";
    public static final String BOX = "box";
    public static final String DEEP_BELLY = "deep_belly";

    public final String id;
    public final String name;
    public final String description;
    public final String tip;
    public final int[] phaseSeconds;
    public final String[] phaseLabels;

    private BreathingTechnique(String id, String name, String description, String tip,
                                int[] phaseSeconds, String[] phaseLabels) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.tip = tip;
        this.phaseSeconds = phaseSeconds;
        this.phaseLabels = phaseLabels;
    }

    public static BreathingTechnique from(String id) {
        switch (id) {
            case BOX:
                return box();
            case DEEP_BELLY:
                return deepBelly();
            default:
                return fourSevenEight();
        }
    }

    private static BreathingTechnique fourSevenEight() {
        return new BreathingTechnique(
                FOUR_SEVEN_EIGHT,
                "4-7-8 Breathing",
                "A natural tranquilizer for the nervous system",
                "Exhale completely through your mouth, making a whoosh sound.",
                new int[]{4, 7, 8, 1},
                new String[]{"Inhale", "Hold", "Exhale", "Hold"}
        );
    }

    private static BreathingTechnique box() {
        return new BreathingTechnique(
                BOX,
                "Box Breathing",
                "Used by Navy SEALs to reduce stress and improve concentration",
                "Visualize tracing the edges of a square as you breathe.",
                new int[]{4, 4, 4, 4},
                new String[]{"Inhale", "Hold", "Exhale", "Hold"}
        );
    }

    private static BreathingTechnique deepBelly() {
        return new BreathingTechnique(
                DEEP_BELLY,
                "Deep Belly Breathing",
                "Activates the relaxation response in your body",
                "Place one hand on your chest and the other on your belly.",
                new int[]{5, 2, 5, 1},
                new String[]{"Inhale", "Hold", "Exhale", "Hold"}
        );
    }
}
