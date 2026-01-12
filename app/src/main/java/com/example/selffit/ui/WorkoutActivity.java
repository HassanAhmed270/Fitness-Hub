package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

import java.util.Calendar;

public class WorkoutActivity extends AppCompatActivity {
    Calendar calendar = Calendar.getInstance();
    int day = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
     // ensures day is 1,2,...7

    // Workout card FrameLayouts
    FrameLayout fullBody, biceps, chestShoulder, legs, customPlan;

    // Bottom bar buttons
    ImageButton btnHome, btnWorkoutIcon, btnNutrient, btnProgress, btnProfile;
    private int userId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.workout_listing);
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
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
        fullBody.setOnClickListener(v -> openExercises("Full Body",day));
        biceps.setOnClickListener(v -> openExercises("Biceps",day));
        chestShoulder.setOnClickListener(v -> openExercises("Chest and Shoulder",day));
        legs.setOnClickListener(v -> openExercises("Legs",day));
        customPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(WorkoutActivity.this, CustomPlanActivity.class);
                intent.putExtra("USER_ID",userId);
                startActivity(intent);
            }
        });
        // Optional: Bottom bar clicks
        btnHome.setOnClickListener(v -> { /* TODO: Home activity intent */ });
        btnWorkoutIcon.setOnClickListener(v -> { /* Stay in this activity */ });
        btnNutrient.setOnClickListener(v -> { /* TODO: Open nutrient activity */ });
        btnProgress.setOnClickListener(v -> { /* TODO: Open progress activity */ });
        btnProfile.setOnClickListener(v -> { /* TODO: Open profile activity */ });
    }

    // Helper function to start GenericListActivity with plan name for DB fetching
    private void openExercises(String planName,int day) {
        day = ((day - 1) % 7) + 1;
        Intent i = new Intent(this, GenericListActivity.class);
        i.putExtra("TYPE", "EXERCISE");
        i.putExtra("DAY",day);
        i.putExtra("PLAN_NAME", planName); // Pass plan name for dynamic DB fetch
        i.putExtra("USER_ID", userId);
        startActivity(i);
    }
}
