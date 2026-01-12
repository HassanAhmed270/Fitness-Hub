package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.DisplayItem;
import com.example.selffit.data.Diet;
import com.example.selffit.data.Exercise;

import java.util.List;

public class GenericListActivity extends AppCompatActivity {
    private LinearLayout container;
    private DisplayItem[] items;
    private int userId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercises);

        container = findViewById(R.id.exerciseContainer);

        String type = getIntent().getStringExtra("TYPE");
        String planName = getIntent().getStringExtra("PLAN_NAME"); // DB plan
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if ("EXERCISE".equals(type)) {
            if (planName != null) {
                int dayFromIntent = getIntent().getIntExtra("DAY", 1);
                int dayNumber = ((dayFromIntent - 1) % 7) + 1; // ensures 1-7 range

                // Fetch exercises for this plan and day
                List<Exercise> dbList = Exercise.getExerciseListForDay(this, planName, dayNumber);

                if (!dbList.isEmpty()) {
                    items = dbList.toArray(new DisplayItem[0]);
                } else { Toast.makeText(this, "No exercises found for this plan/day! Day: " + dayNumber,
                        Toast.LENGTH_SHORT).show();
                    // items = Exercise.exerciseList;
                }
            } else {
                // Optional: fallback if planName is null
                // items = Exercise.exerciseList;
            }
        }
        else if ("DIET".equals(type)) {
            if (planName != null) {
                // Fetch from DB for the given diet plan
                List<Diet> dbList = Diet.getDietList(this, planName);
                if (!dbList.isEmpty()) {
                    items = dbList.toArray(new DisplayItem[0]);
                } else {
                    Toast.makeText(this, "No diets found for this plan!", Toast.LENGTH_SHORT).show();
                    // fallback to static list if DB empty
//                    items = Diet.dietList;
                }
            } else {
                // fallback if planName is null
//                items = Diet.dietList;
            }
        }


        // Safety: prevent crash if items is still null
        if (items == null || items.length == 0) {
            Toast.makeText(this, "No items to display!", Toast.LENGTH_SHORT).show();
            return;
        }

        loadItems();
    }

    private void loadItems() {
        for (DisplayItem item : items) {

            View view = LayoutInflater.from(this)
                    .inflate(R.layout.item_exercise, container, false);

            TextView title = view.findViewById(R.id.txtExerciseName);
            TextView subtitle = view.findViewById(R.id.txtSets);

            title.setText(item.getTitle());
            subtitle.setText(item.getSubtitle());

            // Only enable click if this is an exercise
            if ("EXERCISE".equals(getIntent().getStringExtra("TYPE"))) {
                view.setOnClickListener(v -> {
                    Intent intent = new Intent(this, ExerciseDetailActivity.class);
                    intent.putExtra("TITLE", item.getTitle());
                    intent.putExtra("SUBTITLE", item.getSubtitle());
                    intent.putExtra("USER_ID",userId);

                    // Pass plan name safely
                    String planName = getIntent().getStringExtra("PLAN_NAME");
                    if (planName != null) {
                        intent.putExtra("PLAN_NAME", planName);
                    }

                    // Optional: pass exercise_name safely
                    if (item.getTitle() != null) {
                        intent.putExtra("exercise_name", item.getTitle());
                    }

                    startActivity(intent);
                });
            } else {
                view.setOnClickListener(null);
            }

            container.addView(view);
        }
    }
}
