package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

public class WorkoutActivity extends AppCompatActivity {

    // Workout card FrameLayouts
    FrameLayout fullBody, biceps, chestShoulder, legs, customPlan;

    // Bottom bar buttons
    ImageButton btnHome, btnWorkoutIcon, btnNutrient, btnProgress, btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.workout_listing);

        // Workout cards
        fullBody = findViewById(R.id.fullBody);
        biceps = findViewById(R.id.biceps);
        chestShoulder = findViewById(R.id.chestShoulder);
        legs = findViewById(R.id.legs);
        customPlan = findViewById(R.id.customPlan);

        // Bottom bar buttons
        btnHome = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnNutrient = findViewById(R.id.btnNutrient);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);

        // Set color filter for bottom bar icons
        btnHome.setColorFilter(Color.GREEN);
        btnWorkoutIcon.setColorFilter(Color.GREEN);
        btnNutrient.setColorFilter(Color.GREEN);
        btnProgress.setColorFilter(Color.GREEN);
        btnProfile.setColorFilter(Color.GREEN);

        // --- CLICK LISTENERS FOR WORKOUT CARDS ---
        fullBody.setOnClickListener(v -> openExercises("Full Body"));
        biceps.setOnClickListener(v -> openExercises("Biceps"));
        chestShoulder.setOnClickListener(v -> openExercises("Chest and Shoulder"));
        legs.setOnClickListener(v -> openExercises("Legs"));
        customPlan.setOnClickListener(v -> openExercises("Custom Plan"));

        // Optional: Bottom bar clicks
        btnHome.setOnClickListener(v -> { /* TODO: Home activity intent */ });
        btnWorkoutIcon.setOnClickListener(v -> { /* Stay in this activity */ });
        btnNutrient.setOnClickListener(v -> { /* TODO: Open nutrient activity */ });
        btnProgress.setOnClickListener(v -> { /* TODO: Open progress activity */ });
        btnProfile.setOnClickListener(v -> { /* TODO: Open profile activity */ });
    }

    // Helper function to start GenericListActivity with plan name for DB fetching
    private void openExercises(String planName) {
        Intent i = new Intent(this, GenericListActivity.class);
        i.putExtra("TYPE", "EXERCISE");
        i.putExtra("PLAN_NAME", planName); // Pass plan name for dynamic DB fetch
        startActivity(i);
    }
}
