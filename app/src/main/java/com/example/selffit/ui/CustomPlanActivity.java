package com.example.selffit.ui;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.WorkoutPlan;
import com.example.selffit.handler.DbHandler;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomPlanActivity extends AppCompatActivity {

    private EditText etGoal, etDays;
    private LinearLayout exercisesContainer;
    private LinearLayout home, btnWorkoutIcon,btnProgress, btnProfile;
    private Button btnSavePlan,myplan;
    private int userId;
    private String[] exercises = {
            "Pushup", "Pullup", "Chinups", "Plank", "Burpees",
            "Squats", "Lunges", "Calf Raises", "Hip Thrusts", "Mountain Climbers"
    };
    Calendar calendar = Calendar.getInstance();
    int day = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
    private List<CheckBox> exerciseCheckBoxes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_plan);
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        etGoal = findViewById(R.id.etGoal);
        etDays = findViewById(R.id.etDays);
        exercisesContainer = findViewById(R.id.exercisesContainer);
        btnSavePlan = findViewById(R.id.btnSavePlan);
        myplan=findViewById(R.id.btnOpen);
        home = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(CustomPlanActivity.this, DashboardActivity.class);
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
        // Dynamically add checkboxes for exercises
        for (String ex : exercises) {
            CheckBox cb = new CheckBox(this);
            cb.setText(ex);

            // Text color
            cb.setTextColor(Color.WHITE);

            // Checkmark color
            cb.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));

            // Layout parameters
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 8, 0, 8);
            cb.setLayoutParams(params);

            // Padding
            cb.setPadding(16, 12, 16, 12);

            // Background (optional)
            cb.setBackgroundResource(R.drawable.crystal_black_bg);

            exercisesContainer.addView(cb);
            exerciseCheckBoxes.add(cb);
        }
        btnSavePlan.setOnClickListener(v -> saveCustomPlan());
        myplan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                day = ((day - 1) % 7) + 1;

                Intent i = new Intent(CustomPlanActivity.this, GenericListActivity.class);
                i.putExtra("TYPE", "EXERCISE");
                i.putExtra("DAY",day);
                i.putExtra("PLAN_NAME", "My Plan"); // Pass plan name for dynamic DB fetch
                i.putExtra("USER_ID", userId);
                startActivity(i);
            }
        });
    }

    private void saveCustomPlan() {
        String planName = "My Plan";
        String goal = etGoal.getText().toString().trim();
        String daysStr = etDays.getText().toString().trim();

        if (planName.isEmpty() || goal.isEmpty() || daysStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int days;
        try {
            days = Integer.parseInt(daysStr);
            if (days < 1 || days > 7) {
                Toast.makeText(this, "Days must be between 1 and 7", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number of days", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected exercises (max 5)
        List<String> selectedExercises = new ArrayList<>();
        for (CheckBox cb : exerciseCheckBoxes) {
            if (cb.isChecked()) selectedExercises.add(cb.getText().toString());
        }

        if (selectedExercises.size() > 5) {
            Toast.makeText(this, "Select maximum 5 exercises", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedExercises.isEmpty()) {
            Toast.makeText(this, "Select at least 1 exercise", Toast.LENGTH_SHORT).show();
            return;
        }

        // Prepare JSON for exercises per day
        try {
            Map<String, String> dayExercises = new LinkedHashMap<>();
            int restDays = 7 - days;
            int dayCount = 1;

// Case 1: If user enters 7 days → no rest
            if (days == 7) {
                for (int i = 0; i < days; i++) {
                    dayExercises.put(
                            "Day" + dayCount,
                            getRotatedExercises(selectedExercises, dayCount - 1)
                    );
                    dayCount++;
                }
            }
// Case 2: Any other number of days
            else {
                int remainingDays = days;

                // First 3 workout days
                int firstWorkout = Math.min(3, remainingDays);
                for (int i = 0; i < firstWorkout; i++) {
                    dayExercises.put("Day" + dayCount, String.join(",", selectedExercises));
                    dayCount++;
                }
                remainingDays -= firstWorkout;

                // First rest day
                dayExercises.put("Day" + dayCount, "Rest Day");
                dayCount++;

                // Remaining workout days
                for (int i = 0; i < remainingDays; i++) {
                    dayExercises.put("Day" + dayCount, String.join(",", selectedExercises));
                    dayCount++;
                }

                // Final rest day
                dayExercises.put("Day" + dayCount, "Rest Day");
            }



            JSONObject json = new JSONObject(dayExercises);
            String exercisesJson = json.toString();

            // Insert into DB
            DbHandler db = new DbHandler(this);
            boolean inserted = db.insertWorkoutPlan(this, new WorkoutPlan(planName, exercisesJson));
            if (inserted) finish(); // close activity after saving

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving plan", Toast.LENGTH_SHORT).show();
        }
    }
    private String getRotatedExercises(List<String> exercises, int dayIndex) {
        List<String> rotated = new ArrayList<>();

        int size = exercises.size();
        for (int i = 0; i < size; i++) {
            rotated.add(exercises.get((i + dayIndex) % size));
        }
        return String.join(",", rotated);
    }

}
