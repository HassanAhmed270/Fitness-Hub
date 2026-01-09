package com.example.selffit.ui;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.Exercise;
import com.example.selffit.handler.DbHandler;

import java.util.HashMap;
import java.util.List;

public class ExerciseDetailActivity extends AppCompatActivity {

    private MediaPlayer mp;
    private SurfaceView surfaceView;
    private ImageView ivPlay;
    private TextView tvExercise, tvDescription, tvTime, tvSet;
    private Button btnCompletion;
    private CountDownTimer countDownTimer;
    private LinearLayout timerContainer;

    private long restTimeInMillis = 15 * 1000; // 15 seconds rest
    private long exerciseTimeInMillis = 15 * 1000; // 15 seconds for exercise timer display

    private String currentExerciseName;
    private int currentExerciseIndex = -1;
    private List<Exercise> exerciseList;
    private HashMap<String, String> exerciseDescriptions;
    private int totalCaloriesBurned = 0;
    private int userId;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercise_display);

        // --- Initialize views ---
        tvExercise = findViewById(R.id.tvExerciseName);
        tvDescription = findViewById(R.id.tvExerciseDescription);
        tvTime = findViewById(R.id.tvTimer);
        tvSet = findViewById(R.id.tvSets);
        ivPlay = findViewById(R.id.ivPlay);
        btnCompletion = findViewById(R.id.btnComplete);
        surfaceView = findViewById(R.id.surfaceView);
        timerContainer = findViewById(R.id.timerContainer);
        timerContainer.setVisibility(View.INVISIBLE);


        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // --- Hardcoded descriptions (optional: can move to DB later) ---
        exerciseDescriptions = new HashMap<>();
        exerciseDescriptions.put("chinups", "Strengthens back, biceps, and grip.");
        exerciseDescriptions.put("hipthrusts", "Targets glutes and hamstrings for hip strength.");
        exerciseDescriptions.put("plank", "Core stability and endurance exercise.");
        exerciseDescriptions.put("pullups", "Builds back, shoulders, and arm strength.");
        exerciseDescriptions.put("lunges", "Targets legs, glutes, and balance.");
        exerciseDescriptions.put("squats", "Strengthens quadriceps, glutes, and core.");
        exerciseDescriptions.put("calfraises", "Improves calf strength and ankle stability.");
        exerciseDescriptions.put("mountainclimbers", "Full body cardio and core exercise.");
        exerciseDescriptions.put("burpees", "High-intensity full body exercise for strength and cardio.");

        // --- Fetch exercises from DB based on plan ---
        String planName = getIntent().getStringExtra("PLAN_NAME");
        if (planName != null) {
            exerciseList = Exercise.getExerciseList(this, planName);
        }

        // --- Get specific exercise to start with ---
        String exerciseName = getIntent().getStringExtra("exercise_name");
        int sets = getIntent().getIntExtra("SETS", 3);

        if (exerciseList != null && !exerciseList.isEmpty()) {
            if (exerciseName == null) {
                // Default to first exercise if no exercise_name is provided
                currentExerciseIndex = 0;
                Exercise first = exerciseList.get(0);
                currentExerciseName = first.getName();
                setExercise(first.getName(), first.getRepsPerSet());
            } else {
                // Search for exercise in list
                for (int i = 0; i < exerciseList.size(); i++) {
                    if (exerciseList.get(i).getName().equalsIgnoreCase(exerciseName)) {
                        currentExerciseIndex = i;
                        break;
                    }
                }
                // Fallback if not found
                if (currentExerciseIndex == -1) currentExerciseIndex = 0;

                Exercise current = exerciseList.get(currentExerciseIndex);
                currentExerciseName = current.getName();
                setExercise(current.getName(), current.getRepsPerSet());
            }
        } else {
            Toast.makeText(this, "No exercises found for this plan!", Toast.LENGTH_SHORT).show();
        }

        // --- SurfaceHolder callback ---
        surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(@NonNull SurfaceHolder holder) { }

            @Override
            public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) { }

            @Override
            public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
                releaseVideo();
            }
        });

        // --- Play button logic ---
        ivPlay.setOnClickListener(v -> {
            if (mp != null && mp.isPlaying()) {
                mp.pause();
                ivPlay.setImageResource(android.R.drawable.ic_media_play);
            } else {
                if (mp == null && currentExerciseName != null) {
                    initMediaPlayer(currentExerciseName, surfaceView.getHolder());
                } else if (mp != null) {
                    mp.start();
                }
                ivPlay.setImageResource(android.R.drawable.ic_media_pause);
            }
        });

        // --- Completed button logic ---
        btnCompletion.setOnClickListener(v -> startRestAndNext());
    }

    private void setExercise(String name, int sets) {
        tvExercise.setText(name);
        tvSet.setText(sets + " Sets");
        tvDescription.setText(
                exerciseDescriptions.getOrDefault(name, "No description available.")
        );

        tvTime.setText(formatTime(exerciseTimeInMillis));
        releaseVideo();
        ivPlay.setImageResource(android.R.drawable.ic_media_play);
        mp = null;
    }

    private void startRestAndNext() {
        Toast.makeText(this, "Resting for 15 seconds...", Toast.LENGTH_SHORT).show();
        timerContainer.setVisibility(View.VISIBLE);
        countDownTimer = new CountDownTimer(restTimeInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) (millisUntilFinished / 1000);
                tvTime.setText("Rest: " + seconds + "s");
            }

            @Override
            public void onFinish() {
                tvTime.setText(formatTime(exerciseTimeInMillis));
                timerContainer.setVisibility(View.INVISIBLE);
                moveToNextExercise();
            }
        }.start();
    }

    private void moveToNextExercise() {
        // 🔹 current exercise ki calories add karo
        addCaloriesOfCurrentExercise();
        if (exerciseList == null || exerciseList.isEmpty()) return;

        if (currentExerciseIndex < exerciseList.size() - 1) {
            currentExerciseIndex++;
            Exercise next = exerciseList.get(currentExerciseIndex);
            currentExerciseName = next.getName();
            setExercise(next.getName(), next.getRepsPerSet());
        } else {
            saveTotalCaloriesToDb();
            Toast.makeText(this,
                    "Workout completed! Calories burned: " + totalCaloriesBurned,
                    Toast.LENGTH_LONG).show();
        }
    }

    private int getVideoResId(String exerciseName) {
        String videoName = exerciseName.toLowerCase().replace(" ", "_");
        return getResources().getIdentifier(videoName, "raw", getPackageName());
    }

    private void initMediaPlayer(String exerciseName, SurfaceHolder holder) {
        int videoResId = getVideoResId(exerciseName);
        if (videoResId == 0) {
            Toast.makeText(this, "Video not found for " + exerciseName, Toast.LENGTH_SHORT).show();
            return;
        }

        releaseVideo();
        mp = new MediaPlayer();
        mp.setDisplay(holder);
        mp.setLooping(true);

        try {
            String path = "android.resource://" + getPackageName() + "/" + videoResId;
            mp.setDataSource(this, Uri.parse(path));
            mp.setOnPreparedListener(MediaPlayer::start);
            mp.prepareAsync();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load video", Toast.LENGTH_SHORT).show();
        }
    }

    private void releaseVideo() {
        if (mp != null) {
            if (mp.isPlaying()) mp.stop();
            mp.release();
            mp = null;
        }
    }

    private String formatTime(long millis) {
        int seconds = (int) (millis / 1000);
        return "0:" + (seconds < 10 ? "0" + seconds : seconds);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releaseVideo();
        if (countDownTimer != null) countDownTimer.cancel();
    }
    private void addCaloriesOfCurrentExercise() {
        if (exerciseList == null || currentExerciseIndex < 0) return;

        Exercise current = exerciseList.get(currentExerciseIndex);
        int calories = (int) current.getCalories();
        totalCaloriesBurned += calories;
    }
    private void saveTotalCaloriesToDb() {
        DbHandler db = new DbHandler(this);
        db.updateUserCalories(userId, totalCaloriesBurned);
    }



}
