package com.example.selffit.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

import java.util.Calendar;

public class FitQuizActivity extends AppCompatActivity {

    // ====== 30 Questions ======
    private String[] questions = new String[]{
            "How many minutes of moderate exercise are recommended per day?",
            "What is the best time to workout?",
            "Which nutrient helps build muscle?",
            "How many hours of sleep are optimal?",
            "Which exercise targets chest muscles?",
            "How many liters of water should you drink daily?",
            "Which vitamin is essential for bones?",
            "What is a healthy BMI range?",
            "Which activity burns most calories?",
            "How often should you stretch?",
            "Which exercise strengthens the core?",
            "Which food is high in protein?",
            "What is the safe rate of weight loss per week?",
            "Which exercise improves flexibility?",
            "How many steps are recommended daily?",
            "Which nutrient is a primary energy source?",
            "What is the recommended daily fiber intake?",
            "Which exercise helps with posture?",
            "Which mineral is important for muscle function?",
            "Which activity is best for cardiovascular health?",
            "Which food is rich in antioxidants?",
            "How often should you do strength training?",
            "Which habit helps reduce stress?",
            "Which type of fat is healthy?",
            "How many meals per day are recommended?",
            "Which exercise strengthens legs?",
            "Which drink is best post workout?",
            "Which nutrient aids recovery?",
            "How long should warm-up last?",
            "Which exercise improves balance?"
    };

    // ====== Options ======
    private String[][] options = new String[][]{
            {"30 min", "60 min", "90 min"},
            {"Morning", "Afternoon", "Night"},
            {"Protein", "Carbs", "Fat"},
            {"5-6 hours", "7-8 hours", "9-10 hours"},
            {"Push-ups", "Squats", "Plank"},
            {"1–2 liters", "2–3 liters", "3–4 liters"},
            {"Vitamin D", "Vitamin C", "Vitamin B12"},
            {"18-24", "25-29", "30-35"},
            {"Running", "Walking", "Yoga"},
            {"Daily", "Weekly", "Monthly"},
            {"Plank", "Push-ups", "Squats"},
            {"Chicken", "Rice", "Apple"},
            {"0.5 kg", "1 kg", "2 kg"},
            {"Yoga", "Weightlifting", "Cardio"},
            {"5000 steps", "10000 steps", "15000 steps"},
            {"Carbs", "Protein", "Fat"},
            {"10g", "25g", "35g"},
            {"Plank", "Squats", "Lunges"},
            {"Magnesium", "Iron", "Calcium"},
            {"Running", "Swimming", "Stretching"},
            {"Blueberries", "Bread", "Pasta"},
            {"2x/week", "3x/week", "5x/week"},
            {"Meditation", "Watching TV", "Gaming"},
            {"Unsaturated fat", "Saturated fat", "Trans fat"},
            {"3 meals", "4 meals", "5 meals"},
            {"Lunges", "Plank", "Push-ups"},
            {"Water", "Protein shake", "Soda"},
            {"Protein", "Carbs", "Fat"},
            {"5 minutes", "10 minutes", "15 minutes"},
            {"Yoga", "Squats", "Push-ups"}
    };

    // ====== Correct answer indexes (0=A,1=B,2=C) ======
    private int[] correctAnswers = new int[]{
            0, 0, 0, 1, 0, 1, 0, 1, 0, 0,
            0, 0, 0, 0, 1, 0, 1, 0, 0, 0,
            0, 1, 0, 0, 0, 0, 1, 0, 0, 0
    };

    private int score = 0, userId = -1;
    private boolean attemptedToday = false;

    // ===== UI Elements =====
    private TextView tvQuestion, tvDayNumber, tvCorrect, tvIncorrect, tvAccuracy;
    private LinearLayout optionA, optionB, optionC, btnHome, btnWorkoutIcon, btnProgress, btnProfile;
    private TextView optionAText, optionBText, optionCText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fit_quiz);

        // ===== USER_ID Safety Check =====
        userId = getIntent().getIntExtra("USER_ID", -1);
        if(userId == -1){
            Toast.makeText(this,"Invalid User ID!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ===== Find Views =====
        tvQuestion = findViewById(R.id.tvQuestion);
        tvDayNumber = findViewById(R.id.tvDayNumber);
        tvCorrect = findViewById(R.id.tvCorrect);
        tvIncorrect = findViewById(R.id.tvIncorrect);
        tvAccuracy = findViewById(R.id.tvAccuracy);

        optionA = findViewById(R.id.optionA);
        optionB = findViewById(R.id.optionB);
        optionC = findViewById(R.id.optionC);
        optionAText = findViewById(R.id.optionAText);
        optionBText = findViewById(R.id.optionBText);
        optionCText = findViewById(R.id.optionCText);

        btnHome = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);

        // Null check
        if(optionA==null || optionB==null || optionC==null){
            Log.e("FitQuizActivity","Option layout is null!");
            finish();
            return;
        }

        // ===== Day Number =====
        int dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        tvDayNumber.setText("Day " + dayOfMonth + " of 30");

        // ===== Load Quiz =====
        int questionIndex = (dayOfMonth-1) % questions.length;
        tvQuestion.setText(questions[questionIndex]);
        optionAText.setText(options[questionIndex][0]);
        optionBText.setText(options[questionIndex][1]);
        optionCText.setText(options[questionIndex][2]);

        // ===== Option Click Listener =====
        LinearLayout.OnClickListener listener = v -> {
            if(attemptedToday) return;

            int selected=-1;
            if(v.getId() == R.id.optionA) selected=0;
            else if(v.getId() == R.id.optionB) selected=1;
            else if(v.getId() == R.id.optionC) selected=2;

            if(selected == correctAnswers[questionIndex]){
                v.setBackgroundColor(Color.parseColor("#7CFFB2"));
                score++;
                Toast.makeText(this,"Correct! Score: "+score, Toast.LENGTH_SHORT).show();
            }else{
                v.setBackgroundColor(Color.parseColor("#FF6B6B"));
                Toast.makeText(this,"Incorrect!", Toast.LENGTH_SHORT).show();
            }

            attemptedToday = true;
            disableOptions();
            updateProgressDisplay();
        };

        optionA.setOnClickListener(listener);
        optionB.setOnClickListener(listener);
        optionC.setOnClickListener(listener);

        // ===== Bottom Navigation Clicks =====
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(FitQuizActivity.this, DashboardActivity.class);
                i.putExtra("USER_ID", userId);
                startActivity(i);
            }
        });
        btnWorkoutIcon.setOnClickListener(v -> {
            Intent i = new Intent(this, WorkoutActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        btnProgress.setOnClickListener(v -> {
            Intent i = new Intent(this, ProgressActivity.class);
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
                            Intent intent = new Intent(FitQuizActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show(); }); }

    private void disableOptions(){
        optionA.setEnabled(false);
        optionB.setEnabled(false);
        optionC.setEnabled(false);
    }

    private void updateProgressDisplay(){
        // Example values, replace with DB fetch if implemented
        tvCorrect.setText("7\nCorrect");
        tvIncorrect.setText("2\nIncorrect");
        tvAccuracy.setText("70%\nAccuracy");
    }
}
