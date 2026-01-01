package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.DisplayItem;
import com.example.selffit.data.Diet;
import com.example.selffit.data.Exercise;

public class GenericListActivity extends AppCompatActivity {

    private LinearLayout container;
    private DisplayItem[] items;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercises); // SAME LAYOUT

        container = findViewById(R.id.exerciseContainer);

        String type = getIntent().getStringExtra("TYPE");

        if ("EXERCISE".equals(type)) {
            items = Exercise.exerciseList;
        } else if ("DIET".equals(type)) {
            items = Diet.dietList;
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
            if (items == Exercise.exerciseList) { // OR: "EXERCISE".equals(getIntent().getStringExtra("TYPE"))
                view.setOnClickListener(v -> {
                    Intent intent = new Intent(this, ExerciseDetailActivity.class);
                    intent.putExtra("TITLE", item.getTitle());
                    intent.putExtra("SUBTITLE", item.getSubtitle());
                    startActivity(intent);
                });
            } else {
                // If not exercise, disable click
                view.setOnClickListener(null);
            }

            container.addView(view);
        }
    }
}
