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

        /* ===================== INTENT DATA ===================== */
        String type = getIntent().getStringExtra("TYPE");
        String planName = getIntent().getStringExtra("PLAN_NAME");
        int day = getIntent().getIntExtra("DAY", 1);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (type == null) {
            Toast.makeText(this, "Invalid list type!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        /* ===================== EXERCISE ===================== */
        if ("EXERCISE".equals(type)) {

            if (planName == null) {
                Toast.makeText(this, "Workout plan not found!", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Fetch exercises for given plan & day
            List<Exercise> dbList =
                    Exercise.getExerciseListForDay(this, planName, day);

            if (dbList == null || dbList.isEmpty()) {
                Toast.makeText(
                        this,
                        "No exercises found for Day " + day,
                        Toast.LENGTH_SHORT
                ).show();
                finish();
                return;
            }

            /* ===== REST DAY CHECK (DB BASED – SINGLE SOURCE OF TRUTH) ===== */
            Exercise firstExercise = dbList.get(0);
            if (firstExercise.getName() != null &&
                    firstExercise.getName().toLowerCase().contains("no exercise")) {

                Toast.makeText(
                        this,
                        "Day " + day + " is a Rest Day 💪",
                        Toast.LENGTH_LONG
                ).show();
                finish();
                return;
            }

            items = dbList.toArray(new DisplayItem[0]);
        }

        /* ===================== DIET ===================== */
        else if ("DIET".equals(type)) {

            if (planName == null) {
                Toast.makeText(this, "Diet plan not found!", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            List<Diet> dbList = Diet.getDietList(this, planName,day);

            if (dbList == null || dbList.isEmpty()) {
                Toast.makeText(this, "No diet found for this plan!", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            items = dbList.toArray(new DisplayItem[0]);
        }

        else {
            Toast.makeText(this, "Unsupported type!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        /* ===================== FINAL SAFETY ===================== */
        if (items == null || items.length == 0) {
            Toast.makeText(this, "No items to display!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadItems(type, planName);
    }

    /* ===================== LOAD ITEMS ===================== */
    private void loadItems(String type, String planName) {

        container.removeAllViews();

        for (DisplayItem item : items) {

            View view = LayoutInflater.from(this)
                    .inflate(R.layout.item_exercise, container, false);

            TextView title = view.findViewById(R.id.txtExerciseName);
            TextView subtitle = view.findViewById(R.id.txtSets);

            title.setText(item.getTitle());
            subtitle.setText(item.getSubtitle());

            /* ===================== CLICK HANDLING ===================== */
            if ("EXERCISE".equals(type)) {

                view.setOnClickListener(v -> {

                    Intent intent =
                            new Intent(this, ExerciseDetailActivity.class);

                    intent.putExtra("TITLE", item.getTitle());
                    intent.putExtra("SUBTITLE", item.getSubtitle());
                    intent.putExtra("USER_ID", userId);
                    intent.putExtra("PLAN_NAME", planName);

                    startActivity(intent);
                });

            } else {
                view.setOnClickListener(null);
            }

            container.addView(view);
        }
    }
}
