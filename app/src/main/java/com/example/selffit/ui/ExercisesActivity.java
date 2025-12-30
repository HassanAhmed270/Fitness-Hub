package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.Exercise;

public class ExercisesActivity extends AppCompatActivity {

    LinearLayout exerciseContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercises);

        exerciseContainer = findViewById(R.id.exerciseContainer);

        loadExercises();
    }

    private void loadExercises() {
        for (Exercise exercise : Exercise.exerciseList) {

            View view = LayoutInflater.from(this)
                    .inflate(R.layout.item_exercise, exerciseContainer, false);

            TextView name = view.findViewById(R.id.txtExerciseName);
            TextView sets = view.findViewById(R.id.txtSets);

            name.setText(exercise.getName());
            sets.setText("Sets: " + exercise.getSets());

            view.setOnClickListener(v -> {
                int index = exerciseContainer.indexOfChild(view); // get position of clicked exercise
                Intent intent = new Intent(ExercisesActivity.this, ExerciseDetailActivity.class);
                intent.putExtra("exercise_index", index); // send the index
                intent.putExtra("exercise_name", exercise.getName());
                intent.putExtra("SETS", exercise.getSets());
                startActivity(intent);
            });



            exerciseContainer.addView(view);
        }
    }
}
