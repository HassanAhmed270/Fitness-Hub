package com.example.selffit.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.handler.DbHandler;
import com.example.selffit.handler.InsertionDiet;
import com.example.selffit.handler.InsertionExercise;
import com.example.selffit.handler.InsertionProgress;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardActivity extends AppCompatActivity {

    private LinearLayout workout, bmiChecker, diet, motivation, fitquiz,progress,
            home, btnWorkoutIcon,btnProgress, btnProfile;
    private Handler mainHandler;
    // Get reference to the new TextView
    private TextView tvWelcomeBack ;


    private int userId;
    private String username, weight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard);

        mainHandler = new Handler(Looper.getMainLooper());
        // -------------------------------
        // Fetch intent data (as before)
        // -------------------------------
        // Safely find the TextView
        tvWelcomeBack = findViewById(R.id.tvWelcomeBack);

// Fetch intent data
        username = getIntent().getStringExtra("USERNAME_KEY");
        if (username == null) username = "User";

        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvWelcomeBack.setText("Welcome back, " + username + "!");


        weight = getIntent().getStringExtra("WEIGHT");

        // -------------------------------
        // Setup buttons and intents
        // -------------------------------
        workout = findViewById(R.id.btnWorkout);
        bmiChecker = findViewById(R.id.btnBMI);
        diet = findViewById(R.id.btnDiet);
        motivation = findViewById(R.id.btnMotivate);
        fitquiz = findViewById(R.id.btnFitQuiz);
        progress = findViewById(R.id.btnReport);
        home = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);

        // Bottom bar icons
        ImageView btnStatus = findViewById(R.id.btnStatus);
        ImageView btnDietPlan = findViewById(R.id.btnDietPlan);
        ImageView btnMotivation = findViewById(R.id.btnMotivation);

        btnStatus.setColorFilter(Color.GREEN);
        btnDietPlan.setColorFilter(Color.GREEN);
        btnMotivation.setColorFilter(Color.GREEN);

        workout.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, WorkoutActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        bmiChecker.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, BMIActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        diet.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, DietActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });
        motivation.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, MotivationActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });
        fitquiz.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, FitQuizActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        progress.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, ProgressActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        home.setOnClickListener(v -> Toast.makeText(this, "Already on Home", Toast.LENGTH_SHORT).show());

        btnWorkoutIcon.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, WorkoutActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        btnProgress.setOnClickListener(v -> {
            Intent i = new Intent(DashboardActivity.this, ProgressActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        btnProfile.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Log out from the app?")
                    .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // Clear any simple preferences
                            SharedPreferences preferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);
                            preferences.edit().clear().apply();

                            // Go to login and clear back stack
                            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show(); });


        // Disable buttons until DB is ready
        setButtonsEnabled(false);

        // -------------------------------
        initDatabase();
    }

    // -----------------------------
    // Enable/disable buttons
    // -----------------------------
    private void setButtonsEnabled(boolean enabled) {
        if (workout != null) workout.setEnabled(enabled);
        if (bmiChecker != null) bmiChecker.setEnabled(enabled);
        if (diet != null) diet.setEnabled(enabled);
        if (progress != null) progress.setEnabled(enabled);
        if (motivation != null) motivation.setEnabled(enabled);
        if (fitquiz != null) fitquiz.setEnabled(enabled);
    }

    // -----------------------------
    // Initialize DB safely
    // -----------------------------
    private void initDatabase() {
        DbHandler db = new DbHandler(this);

        CountDownLatch latch = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Diet Init
        executor.execute(() -> {
            try {
                synchronized (db) {
                    Cursor cursor = db.getReadableDatabase()
                            .rawQuery("SELECT COUNT(*) FROM diet_plans", null);
                    boolean empty = !(cursor.moveToFirst() && cursor.getInt(0) > 0);
                    cursor.close();

                    if (empty) {
                        InsertionDiet.insertDiets(this);
                        InsertionDiet.insertDietPlans(this);
                    }
                }
            } finally {
                latch.countDown();
            }
        });

        // Exercise & Workout Init
        executor.execute(() -> {
            try {
                synchronized (db) {
                    Cursor cursor = db.getReadableDatabase()
                            .rawQuery("SELECT COUNT(*) FROM exercises", null);
                    boolean empty = !(cursor.moveToFirst() && cursor.getInt(0) > 0);
                    cursor.close();

                    if (empty) {
                        InsertionExercise.insertExercises(this);
                        InsertionExercise.insertWorkoutPlans(this);
                    }
                }
            } finally {
                latch.countDown();
            }
        });

        // Wait for Diet + Exercise to finish, then insert user progress
        executor.execute(() -> {
            try {
                latch.await();

                Cursor cursorPr = db.getReadableDatabase()
                        .rawQuery("SELECT COUNT(*) FROM user_progress WHERE UserId = ?",
                                new String[]{String.valueOf(userId)});
                boolean progressEmpty = !(cursorPr.moveToFirst() && cursorPr.getInt(0) > 0);
                cursorPr.close();

                if (progressEmpty) {
                    InsertionProgress progressInit = new InsertionProgress(this);
                    progressInit.initProgressIfNotExists(userId, weight);
                }

                // Update UI safely
                mainHandler.post(() -> {
                    if (!isFinishing()) {
                        setButtonsEnabled(true);
                        Toast.makeText(DashboardActivity.this,
                                "All data ready!",
                                Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (InterruptedException e) {
                e.printStackTrace();
            } finally {
                executor.shutdown();
            }
        });
    }
}
