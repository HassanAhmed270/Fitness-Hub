package com.example.selffit.ui;
import android.content.Intent;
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

    private EditText etPlanName, etGoal, etDays;
    private LinearLayout exercisesContainer;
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
        etPlanName = findViewById(R.id.etPlanName);
        etGoal = findViewById(R.id.etGoal);
        etDays = findViewById(R.id.etDays);
        exercisesContainer = findViewById(R.id.exercisesContainer);
        btnSavePlan = findViewById(R.id.btnSavePlan);
        myplan=findViewById(R.id.btnOpen);

        // Dynamically add checkboxes for exercises
        for (String ex : exercises) {
            CheckBox cb = new CheckBox(this);
            cb.setText(ex);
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
        String planName = etPlanName.getText().toString().trim();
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

            // Assign selected exercises to workout days
            for (int i = 0; i < days; i++) {
                dayExercises.put("Day" + dayCount, String.join(",", selectedExercises));
                dayCount++;
            }
            // Assign rest days
            for (int i = 0; i < restDays; i++) {
                dayExercises.put("Day" + dayCount, "Rest Day");
                dayCount++;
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
}
