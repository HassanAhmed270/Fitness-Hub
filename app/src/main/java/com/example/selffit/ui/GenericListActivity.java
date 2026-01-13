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

import java.util.ArrayList;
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
        String planName = getIntent().getStringExtra("PLAN_NAME");
        int day=getIntent().getIntExtra("DAY",1);
        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        /* ===================== EXERCISE (UNCHANGED) ===================== */
        if ("EXERCISE".equals(type)) {

            if (planName != null) {
                int dayNumber = ((day- 1) % 7) + 1;

                List<Exercise> dbList =
                        Exercise.getExerciseListForDay(this, planName, dayNumber);

                if (!dbList.isEmpty()) {
                    items = dbList.toArray(new DisplayItem[0]);
                } else {
                    Toast.makeText(
                            this,
                            "No exercises found for this plan/day! Day: " + dayNumber,
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        }

        /* ===================== DIET (MEALS → DIETS) ===================== */
        else if ("DIET".equals(type)) {

            if (planName != null) {

                String selectedMeal = getIntent().getStringExtra("MEAL");
                /* -------- STEP 1: SHOW MEALS -------- */
                if (selectedMeal == null) {
                    List<Diet> mealList = new ArrayList<>();
                    // Meals list (Display only)
                    mealList.add(new Diet("Breakfast", ""));
                    mealList.add(new Diet("Lunch", ""));
                    mealList.add(new Diet("Dinner", ""));
                    mealList.add(new Diet("Snacks", ""));
                    items = mealList.toArray(new DisplayItem[0]);
                }

                /* -------- STEP 2: SHOW DIET ITEMS -------- */
                else {
                    List<Diet> dbList = Diet.getDietList(this, planName);

                    if (!dbList.isEmpty()) {
                        items = dbList.toArray(new DisplayItem[0]);
                    } else {
                        Toast.makeText(this, "No diets found for this plan!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }

        /* ===================== SAFETY ===================== */
        if (items == null || items.length == 0) {
            Toast.makeText(this, "No items to display!", Toast.LENGTH_SHORT).show();
            return;
        }

        loadItems();
    }

    /* ===================== LOAD ITEMS ===================== */
    private void loadItems() {

        for (DisplayItem item : items) {

            View view = LayoutInflater.from(this)
                    .inflate(R.layout.item_exercise, container, false);

            TextView title = view.findViewById(R.id.txtExerciseName);
            TextView subtitle = view.findViewById(R.id.txtSets);

            title.setText(item.getTitle());
            subtitle.setText(item.getSubtitle());

            /* ===================== EXERCISE CLICK ===================== */
            if ("EXERCISE".equals(getIntent().getStringExtra("TYPE"))) {

                view.setOnClickListener(v -> {

                    Intent intent =
                            new Intent(this, ExerciseDetailActivity.class);

                    intent.putExtra("TITLE", item.getTitle());
                    intent.putExtra("SUBTITLE", item.getSubtitle());
                    intent.putExtra("USER_ID", userId);

                    String planName = getIntent().getStringExtra("PLAN_NAME");
                    if (planName != null) {
                        intent.putExtra("PLAN_NAME", planName);
                    }

                    startActivity(intent);
                });
            }

            /* ===================== DIET MEAL CLICK ===================== */
            else if ("DIET".equals(getIntent().getStringExtra("TYPE"))
                    && getIntent().getStringExtra("MEAL") == null) {

                // Clicking MEAL → reopen SAME activity
                view.setOnClickListener(v -> {

                    Intent intent =
                            new Intent(this, GenericListActivity.class);

                    intent.putExtra("TYPE", "DIET");
                    intent.putExtra("PLAN_NAME",
                            getIntent().getStringExtra("PLAN_NAME"));
                    intent.putExtra("DAY",
                            getIntent().getIntExtra("DAY", 1));
                    intent.putExtra("USER_ID", userId);
                    intent.putExtra("MEAL", item.getTitle());

                    startActivity(intent);
                });
            } else {
                view.setOnClickListener(null);
            }

            container.addView(view);
        }
    }
}

