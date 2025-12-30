package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.Exercise;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ExerciseDetailActivity extends AppCompatActivity {

    private TextView tvExercise, tvDescription, tvTime, tvSet;
    private Button btnStart, btnViewInstruction, btnTrackProgresss, btnCompletion;
    private ImageView ivPlay;

    private CountDownTimer countDownTimer;
    private boolean timerRunning = false;
    private long timeLeftInMillis = 30 * 1000; // 30 seconds

    private HashMap<String, String> exerciseDescriptions;

    private int currentExerciseIndex = -1;
    private List<Exercise> exerciseList = Arrays.asList(Exercise.exerciseList);

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercise_display);

        // Initialize views
        tvExercise = findViewById(R.id.tvExerciseName);
        tvDescription = findViewById(R.id.tvExerciseDescription);
        tvTime = findViewById(R.id.tvTimer);
        tvSet = findViewById(R.id.tvSets);
        btnStart = findViewById(R.id.btnStartTimer);
        ivPlay = findViewById(R.id.ivPlay);
        btnViewInstruction = findViewById(R.id.btnViewInstructions);
        btnTrackProgresss = findViewById(R.id.btnTrackProgress);
        btnCompletion = findViewById(R.id.btnComplete);

        // Initialize HashMap with exercise descriptions
        exerciseDescriptions = new HashMap<>();
        exerciseDescriptions.put("Push ups", "Classic chest and triceps exercise.");
        exerciseDescriptions.put("Squats", "Strengthens legs and glutes.");
        exerciseDescriptions.put("Plank", "Core stability and strength exercise.");
        exerciseDescriptions.put("Lunges", "Targets legs, glutes, and balance.");
        exerciseDescriptions.put("Pull ups", "Strengthens back, biceps, and grip.");

        // Get exercise name and find its index
        String exerciseName = getIntent().getStringExtra("exercise_name");
        int sets = getIntent().getIntExtra("SETS", 3);

        if (exerciseName != null) {
            // Find current exercise index
            for (int i = 0; i < exerciseList.size(); i++) {
                if (exerciseList.get(i).getName().equalsIgnoreCase(exerciseName)) {
                    currentExerciseIndex = i;
                    break;
                }
            }
            // Set current exercise data
            setExercise(exerciseName, sets);
        }

        // Timer button click
        btnStart.setOnClickListener(v -> {
            if (!timerRunning) startTimer();
        });

        // View Instructions button click
        btnViewInstruction.setOnClickListener(v ->
                Toast.makeText(this, "View Instructions Clicked", Toast.LENGTH_SHORT).show());

        // Track Progress button click
        btnTrackProgresss.setOnClickListener(v ->
                Toast.makeText(this, "Track Progress Clicked", Toast.LENGTH_SHORT).show());

        // Complete button click → move to next exercise
        btnCompletion.setOnClickListener(v -> moveToNextExercise());
    }

    private void setExercise(String name, int sets) {
        tvExercise.setText(name);
        tvSet.setText(sets + " Sets");

        String description = exerciseDescriptions.get(name);
        if (description != null) {
            tvDescription.setText(description);
        } else {
            tvDescription.setText("No description available.");
        }

        // Reset timer
        if (countDownTimer != null) countDownTimer.cancel();
        timerRunning = false;
        timeLeftInMillis = 30 * 1000;
        tvTime.setText("0:30");
        btnStart.setText("Start");
    }

    private void moveToNextExercise() {
        if (currentExerciseIndex < exerciseList.size() - 1) {
            currentExerciseIndex++;
            Exercise nextExercise = exerciseList.get(currentExerciseIndex);

            // Start next exercise in the same Activity
            setExercise(nextExercise.getName(), nextExercise.getSets());
        } else {
            Toast.makeText(this, "All exercises completed!", Toast.LENGTH_SHORT).show();
        }
    }

    // Start 30-second timer
    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimer();
            }

            @Override
            public void onFinish() {
                timerRunning = false;
                btnStart.setText("Start");
                tvTime.setText("0:30");
                Toast.makeText(ExerciseDetailActivity.this, "Timer Finished!", Toast.LENGTH_SHORT).show();
            }
        }.start();

        timerRunning = true;
        btnStart.setText("Running...");
    }

    // Update timer TextView
    private void updateTimer() {
        int seconds = (int) (timeLeftInMillis / 1000);
        int minutes = seconds / 60;
        seconds %= 60;

        tvTime.setText(String.format("%d:%02d", minutes, seconds));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
