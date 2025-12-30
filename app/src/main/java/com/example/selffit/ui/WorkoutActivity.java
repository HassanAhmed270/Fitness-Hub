package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;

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
        biceps = findViewById(R.id.biceps); // Correction later if biceps FrameLayout id exists
        chestShoulder = findViewById(R.id.chestShoulder); // Correction later if chest_shoulder FrameLayout id exists
        legs = findViewById(R.id.legs); // Correction later if legs FrameLayout id exists
        customPlan = findViewById(R.id.customPlan); // Correction later if personalised FrameLayout id exists

        // Bottom bar buttons
        btnHome = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnNutrient = findViewById(R.id.btnNutrient);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);

        // Set color filter for bottom bar icons (as in your old code)
        btnHome.setColorFilter(Color.GREEN);
        btnWorkoutIcon.setColorFilter(Color.GREEN);
        btnNutrient.setColorFilter(Color.GREEN);
        btnProgress.setColorFilter(Color.GREEN);
        btnProfile.setColorFilter(Color.GREEN);

        // --- CLICK LISTENERS FOR WORKOUT CARDS ---

        fullBody.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openExercises("Full Body Workout");
            }
        });

        biceps.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openExercises("Biceps Workout");
            }
        });

        chestShoulder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openExercises("Chest and Shoulder Workout");
            }
        });

        legs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openExercises("Leg Workout");
            }
        });

        customPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openExercises("Custom Plan");
            }
        });

        // Optional: Bottom bar clicks
        btnHome.setOnClickListener(v -> {
            // TODO: Home activity intent
        });
        btnWorkoutIcon.setOnClickListener(v -> {
            // Stay in this activity
        });
        btnNutrient.setOnClickListener(v -> {
            // TODO: Open nutrient activity
        });
        btnProgress.setOnClickListener(v -> {
            // TODO: Open progress activity
        });
        btnProfile.setOnClickListener(v -> {
            // TODO: Open profile activity
        });
    }

    // Helper function to start ExercisesActivity with intent.putExtra
    private void openExercises(String workoutName) {
        Intent intent = new Intent(WorkoutActivity.this, ExercisesActivity.class);
        intent.putExtra("WORKOUT_NAME", workoutName);
        startActivity(intent);
    }
}
