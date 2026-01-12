package com.example.selffit.ui;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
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

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class ExerciseDetailActivity extends AppCompatActivity {

    // 🎥 Video
    private MediaPlayer mp;
    private SurfaceView surfaceView;
    private ImageView ivPlay;

    // ⏱ UI
    private TextView tvExercise, tvDescription, tvTime, tvSet;
    private Button btnCompletion;
    private LinearLayout timerContainer;

    // ⏱ Timer threading
    private Thread timerThread;
    private boolean isTimerRunning = false;
    private android.os.Handler uiHandler;

    // ⏱ Time
    private final long restTimeInMillis = 15 * 1000;
    private final long exerciseTimeInMillis = 15 * 1000;

    // 📦 Data
    private String currentExerciseName;
    private int currentExerciseIndex = -1;
    private List<Exercise> exerciseList;
    private HashMap<String, String> exerciseDescriptions;
    private int totalCaloriesBurned = 0;
    private int userId;
    Calendar calendar = Calendar.getInstance();
    int day = calendar.get(Calendar.DAY_OF_MONTH); // gives numeric day of the month

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercise_display);

        // 🔹 Handler
        uiHandler = new android.os.Handler(getMainLooper());

        // 🔹 Views
        tvExercise = findViewById(R.id.tvExerciseName);
        tvDescription = findViewById(R.id.tvExerciseDescription);
        tvTime = findViewById(R.id.tvTimer);
        tvSet = findViewById(R.id.tvSets);
        ivPlay = findViewById(R.id.ivPlay);
        btnCompletion = findViewById(R.id.btnComplete);
        surfaceView = findViewById(R.id.surfaceView);
        timerContainer = findViewById(R.id.timerContainer);
        timerContainer.setVisibility(View.INVISIBLE);

        // 🔹 User
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 🔹 Descriptions
        exerciseDescriptions = new HashMap<>();
        exerciseDescriptions.put("chinups", "Strengthens back and arms.");
        exerciseDescriptions.put("hipthrusts", "Targets glutes and hips.");
        exerciseDescriptions.put("plank", "Improves core strength.");
        exerciseDescriptions.put("pullups", "Builds upper body strength.");
        exerciseDescriptions.put("lunges", "Strengthens legs and balance.");
        exerciseDescriptions.put("squats", "Builds leg and core power.");
        exerciseDescriptions.put("calfraises", "Improves calf muscles.");
        exerciseDescriptions.put("mountainclimbers", "Cardio and core workout.");
        exerciseDescriptions.put("burpees", "Full body high-intensity workout.");

        // 🔹 Fetch exercises
        String planName = getIntent().getStringExtra("PLAN_NAME");
        if (planName != null) {
            exerciseList = Exercise.getExerciseListForDay(this, planName,day);
        }

        // 🔹 Start exercise
        if (exerciseList != null && !exerciseList.isEmpty()) {
            currentExerciseIndex = 0;
            Exercise first = exerciseList.get(0);
            currentExerciseName = first.getName();
            setExercise(first.getName(), first.getRepsPerSet());
        }

        // 🔹 Surface callback
        surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override public void surfaceCreated(@NonNull SurfaceHolder holder) {}
            @Override public void surfaceChanged(@NonNull SurfaceHolder holder, int f, int w, int h) {}
            @Override public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
                releaseVideo();
            }
        });

        // ▶ Play / Pause
        ivPlay.setOnClickListener(v -> {
            if (mp != null && mp.isPlaying()) {
                mp.pause();
                ivPlay.setImageResource(android.R.drawable.ic_media_play);
            } else {
                if (mp == null) {
                    initMediaPlayer(currentExerciseName, surfaceView.getHolder());
                } else {
                    mp.start();
                }
                ivPlay.setImageResource(android.R.drawable.ic_media_pause);
            }
        });

        // ✅ Complete button → background timer
        btnCompletion.setOnClickListener(v -> startRestTimerInBackground());
    }

    // 🔹 Set exercise UI
    private void setExercise(String name, int sets) {
        tvExercise.setText(name);
        tvSet.setText(sets + " Sets");
        tvDescription.setText(exerciseDescriptions.getOrDefault(name, "No description"));
        tvTime.setText(formatTime(exerciseTimeInMillis));
        releaseVideo();
        ivPlay.setImageResource(android.R.drawable.ic_media_play);
        mp = null;
    }

    // 🧵 BACKGROUND TIMER (MULTITHREADING)
    private void startRestTimerInBackground() {
        Toast.makeText(this, "Resting for 15 seconds...", Toast.LENGTH_SHORT).show();
        timerContainer.setVisibility(View.VISIBLE);
        isTimerRunning = true;

        timerThread = new Thread(() -> {
            long timeLeft = restTimeInMillis;

            while (timeLeft > 0 && isTimerRunning) {
                long finalTime = timeLeft;
                uiHandler.post(() ->
                        tvTime.setText("Rest: " + (finalTime / 1000) + "s")
                );

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {}

                timeLeft -= 1000;
            }

            uiHandler.post(() -> {
                timerContainer.setVisibility(View.INVISIBLE);
                tvTime.setText(formatTime(exerciseTimeInMillis));
                moveToNextExercise();
            });
        });

        timerThread.start();
    }

    // 🔹 Move next
    private void moveToNextExercise() {
        addCaloriesOfCurrentExercise();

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

    // 🎥 Video helpers
    private int getVideoResId(String name) {
        return getResources().getIdentifier(
                name.toLowerCase().replace(" ", "_"),
                "raw",
                getPackageName()
        );
    }

    private void initMediaPlayer(String name, SurfaceHolder holder) {
        int resId = getVideoResId(name);
        if (resId == 0) return;

        releaseVideo();
        mp = new MediaPlayer();
        mp.setDisplay(holder);
        mp.setLooping(true);

        try {
            mp.setDataSource(this,
                    Uri.parse("android.resource://" + getPackageName() + "/" + resId));
            mp.setOnPreparedListener(MediaPlayer::start);
            mp.prepareAsync();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void releaseVideo() {
        if (mp != null) {
            if (mp.isPlaying()) mp.stop();
            mp.release();
            mp = null;
        }
    }

    // 🔹 Utils
    private String formatTime(long millis) {
        int s = (int) (millis / 1000);
        return "0:" + (s < 10 ? "0" + s : s);
    }

    private void addCaloriesOfCurrentExercise() {
        if (exerciseList != null && currentExerciseIndex >= 0) {
            totalCaloriesBurned += (int) exerciseList.get(currentExerciseIndex).getCalories();
        }
    }

    private void saveTotalCaloriesToDb() {
        DbHandler db = new DbHandler(this);
        db.updateUserCalories(userId, totalCaloriesBurned);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isTimerRunning = false;
        releaseVideo();
    }
}
