package com.example.assigment_app;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class BreathingTechniquesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breathing_techniques);

        findViewById(R.id.button_back).setOnClickListener(v -> finish());

        openTechniqueOnClick(R.id.card_technique_478, BreathingTechnique.FOUR_SEVEN_EIGHT);
        openTechniqueOnClick(R.id.card_technique_box, BreathingTechnique.BOX);
        openTechniqueOnClick(R.id.card_technique_deep_belly, BreathingTechnique.DEEP_BELLY);
    }

    private void openTechniqueOnClick(int viewId, String techniqueId) {
        findViewById(viewId).setOnClickListener(v -> {
            Intent intent = new Intent(BreathingTechniquesActivity.this, BreathingSessionActivity.class);
            intent.putExtra(BreathingSessionActivity.EXTRA_TECHNIQUE_ID, techniqueId);
            startActivity(intent);
        });
    }
}
