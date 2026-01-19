package com.example.selffit.ui;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.Exercise;
import com.example.selffit.handler.DbHandler;
import com.google.android.material.card.MaterialCardView;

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
    private MaterialCardView btnCompletion, btnSkip;
    private MaterialCardView timerContainer;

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
    int day = calendar.get(Calendar.DAY_OF_MONTH);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exercise_display);

        // 🔹 Handler
        uiHandler = new android.os.Handler(getMainLooper());

        // 🔹 Bind views from new XML
        tvExercise = findViewById(R.id.tvExerciseName);
        tvDescription = findViewById(R.id.tvExerciseDescription);
        tvTime = findViewById(R.id.tvTimer);
        // Note: tvSets is now in XML but we'll use it from btnComplete's text
        ivPlay = findViewById(R.id.ivPlay);
        btnCompletion = findViewById(R.id.btnComplete);
        btnSkip = findViewById(R.id.btnSkip);
        surfaceView = findViewById(R.id.surfaceView);
        timerContainer = findViewById(R.id.timerContainer);
        timerContainer.setVisibility(View.GONE); // Changed to GONE

        // Find tvSets from XML (if needed)
        TextView tvSets = findViewById(R.id.tvSets);

        // 🔹 User
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 🔹 Detailed Exercise Descriptions for better user guidance
        exerciseDescriptions = new HashMap<>();
        exerciseDescriptions.put("chinups",
                "• Targets: Back, biceps, shoulders\n" +
                        "• How to do: Grip bar with palms facing you, pull up until chin is above bar\n" +
                        "• Benefits: Builds upper body strength, improves grip\n" +
                        "• Sets: 3-4 sets of 8-12 reps\n" +
                        "• Rest: 60-90 seconds between sets");

        exerciseDescriptions.put("hipthrusts",
                "• Targets: Glutes, hamstrings, lower back\n" +
                        "• How to do: Lean back on bench, drive hips upward, squeeze glutes at top\n" +
                        "• Benefits: Strengthens posterior chain, improves posture\n" +
                        "• Sets: 3-4 sets of 12-15 reps\n" +
                        "• Rest: 60 seconds between sets");

        exerciseDescriptions.put("plank",
                "• Targets: Core, shoulders, back\n" +
                        "• How to do: Hold push-up position, keep body straight, engage core\n" +
                        "• Benefits: Improves core stability, reduces back pain\n" +
                        "• Duration: Hold for 30-60 seconds\n" +
                        "• Sets: 3-4 sets\n" +
                        "• Rest: 30 seconds between holds");

        exerciseDescriptions.put("pullups",
                "• Targets: Back, biceps, forearms\n" +
                        "• How to do: Grip bar with palms facing away, pull up until chin clears bar\n" +
                        "• Benefits: Builds back width, improves upper body power\n" +
                        "• Sets: 3-4 sets of 6-10 reps\n" +
                        "• Rest: 90-120 seconds between sets");

        exerciseDescriptions.put("lunges",
                "• Targets: Quads, glutes, hamstrings\n" +
                        "• How to do: Step forward, lower hips until both knees are bent at 90 degrees\n" +
                        "• Benefits: Improves balance, strengthens legs\n" +
                        "• Sets: 3-4 sets of 10-12 reps per leg\n" +
                        "• Rest: 60 seconds between sets");

        exerciseDescriptions.put("squats",
                "• Targets: Quads, glutes, hamstrings, core\n" +
                        "• How to do: Feet shoulder-width, lower hips back and down, keep chest up\n" +
                        "• Benefits: Builds leg strength, improves mobility\n" +
                        "• Sets: 3-4 sets of 10-15 reps\n" +
                        "• Rest: 60-90 seconds between sets");

        exerciseDescriptions.put("calfraises",
                "• Targets: Calf muscles (gastrocnemius and soleus)\n" +
                        "• How to do: Raise heels off ground, pause at top, lower slowly\n" +
                        "• Benefits: Strengthens calves, improves ankle stability\n" +
                        "• Sets: 3-4 sets of 15-20 reps\n" +
                        "• Rest: 45-60 seconds between sets");

        exerciseDescriptions.put("mountainclimbers",
                "• Targets: Core, shoulders, legs\n" +
                        "• How to do: In plank position, alternate bringing knees to chest\n" +
                        "• Benefits: Cardio + core workout, burns calories\n" +
                        "• Duration: 30-60 seconds\n" +
                        "• Sets: 3-4 sets\n" +
                        "• Rest: 30 seconds between sets");

        exerciseDescriptions.put("burpees",
                "• Targets: Full body (chest, arms, legs, core)\n" +
                        "• How to do: Squat, kick back to plank, do push-up, jump up\n" +
                        "• Benefits: High-intensity cardio, builds endurance\n" +
                        "• Sets: 3-4 sets of 10-15 reps\n" +
                        "• Rest: 60-90 seconds between sets");

        exerciseDescriptions.put("pushup",
                "• Targets: Chest, shoulders, triceps, core\n" +
                        "• How to do: Keep body straight, lower chest to ground, push back up\n" +
                        "• Benefits: Builds upper body strength, improves core stability\n" +
                        "• Sets: 3-4 sets of 12-15 reps\n" +
                        "• Rest: 60 seconds between sets");

        // 🔹 Fetch exercises (SAME AS BEFORE)
        String planName = getIntent().getStringExtra("PLAN_NAME");
        if (planName != null) {
            exerciseList = Exercise.getExerciseListForDay(this, planName, day);
        }

        // 🔹 Start exercise (SAME AS BEFORE)
        if (exerciseList != null && !exerciseList.isEmpty()) {
            currentExerciseIndex = 0;
            Exercise first = exerciseList.get(0);
            currentExerciseName = first.getName();
            setExercise(first.getName(), first.getRepsPerSet());
        }

        // 🔹 Surface callback (SAME AS BEFORE)
        surfaceView.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override public void surfaceCreated(@NonNull SurfaceHolder holder) {}
            @Override public void surfaceChanged(@NonNull SurfaceHolder holder, int f, int w, int h) {}
            @Override public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
                releaseVideo();
            }
        });

        // ▶ Play / Pause (SAME AS BEFORE)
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

        // ✅ Complete button → background timer (SAME LOGIC AS BEFORE)
        btnCompletion.setOnClickListener(v -> {
            if (!isTimerRunning) {
                startRestTimerInBackground();
            }
        });

        // ➡ Skip button (NEW FUNCTIONALITY)
        btnSkip.setOnClickListener(v -> {
            if (isTimerRunning) {
                // If timer is running, skip the rest
                isTimerRunning = false;
                if (timerThread != null) {
                    timerThread.interrupt();
                }
                timerContainer.setVisibility(View.GONE);
                addCaloriesOfCurrentExercise(); // Add calories before moving
                moveToNextExercise();
            } else {
                // Skip current exercise without adding calories
                Toast.makeText(this, "Exercise skipped", Toast.LENGTH_SHORT).show();
                moveToNextExercise();
            }
        });
    }

    // 🔹 Set exercise UI (UPDATED FOR NEW XML)
    private void setExercise(String name, int sets) {
        tvExercise.setText(name);
        // tvSet is not in XML anymore, so we don't set it
        tvDescription.setText(exerciseDescriptions.getOrDefault(name, "No description"));
        tvTime.setText(formatTime(exerciseTimeInMillis));
        releaseVideo();
        ivPlay.setImageResource(android.R.drawable.ic_media_play);
        mp = null;

        // Update button text
        updateButtonText();
    }

    private void updateButtonText() {
        // Get the TextView inside the MaterialCardView
        LinearLayout layout = (LinearLayout) btnCompletion.getChildAt(0);
        TextView buttonText = (TextView) layout.getChildAt(0);

        if (currentExerciseIndex < exerciseList.size() - 1) {
            buttonText.setText("Next");
        } else {
            buttonText.setText("Finish");
        }
    }

    // 🧵 BACKGROUND TIMER (SAME LOGIC AS BEFORE)
    private void startRestTimerInBackground() {
        Toast.makeText(this, "Resting for 15 seconds...", Toast.LENGTH_SHORT).show();
        timerContainer.setVisibility(View.VISIBLE);
        isTimerRunning = true;

        timerThread = new Thread(() -> {
            long timeLeft = restTimeInMillis;

            while (timeLeft > 0 && isTimerRunning) {
                long finalTime = timeLeft;
                uiHandler.post(() ->
                        tvTime.setText((finalTime / 1000) + "")
                );

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {}

                timeLeft -= 1000;
            }

            uiHandler.post(() -> {
                timerContainer.setVisibility(View.GONE);
                tvTime.setText(formatTime(exerciseTimeInMillis));
                addCaloriesOfCurrentExercise(); // Add calories after rest
                moveToNextExercise();
            });
        });

        timerThread.start();
    }

    // 🔹 Move next (SAME LOGIC AS BEFORE)
    private void moveToNextExercise() {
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
            finish();
        }
    }

    // 🎥 Video helpers - UPDATED FOR VIDEO FILE NAMING
    private int getVideoResId(String name) {
        // Convert exercise name to video file name format
        String videoName = convertToVideoFileName(name);

        return getResources().getIdentifier(
                videoName,
                "raw",
                getPackageName()
        );
    }

    // NEW METHOD: Convert exercise name to video file name
    private String convertToVideoFileName(String exerciseName) {
        // First, convert to lowercase and remove spaces
        String name = exerciseName.toLowerCase().trim();

        // Special mappings for your video files
        // Your video files: pushup.mp4, squats.mp4, etc.
        if (name.equals("pushups") || name.equals("pushup")) {
            return "pushup";
        } else if (name.equals("pullups") || name.equals("pullup")) {
            return "pullup"; // Assuming your file is pullup.mp4
        } else if (name.equals("calf raises") || name.equals("calfraises")) {
            return "calfraises";
        } else if (name.equals("mountain climbers") || name.equals("mountainclimbers")) {
            return "mountainclimbers";
        } else if (name.equals("hip thrusts") || name.equals("hipthrusts")) {
            return "hipthrusts";
        } else if (name.equals("chinups") || name.equals("chinup")) {
            return "chinups";
        }
        // For others, just remove spaces
        return name.replace(" ", "");
    }

    private void initMediaPlayer(String name, SurfaceHolder holder) {
        int resId = getVideoResId(name);
        if (resId == 0) {
            // Debug log
            Toast.makeText(this, "Video not found: " + name, Toast.LENGTH_SHORT).show();
            return;
        }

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
            Toast.makeText(this, "Error loading video: " + name, Toast.LENGTH_SHORT).show();
        }
    }

    private void releaseVideo() {
        if (mp != null) {
            if (mp.isPlaying()) mp.stop();
            mp.release();
            mp = null;
        }
    }

    // 🔹 Utils (SAME AS BEFORE)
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