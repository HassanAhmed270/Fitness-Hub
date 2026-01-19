package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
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
    LinearLayout home, btnWorkoutIcon,btnProgress, btnProfile;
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

        home = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);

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
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(WorkoutActivity.this, DashboardActivity.class);
                i.putExtra("USER_ID", userId);
                startActivity(i);
            }
        });
        btnWorkoutIcon.setOnClickListener(v -> {
            Intent i = new Intent(this, WorkoutActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        btnProgress.setOnClickListener(v -> {
            Intent i = new Intent(this, ProgressActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        btnProfile.setOnClickListener(v -> {
            Toast.makeText(this, "Profile coming soon!", Toast.LENGTH_SHORT).show();
        });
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
