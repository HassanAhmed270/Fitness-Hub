package com.example.selffit.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

import java.util.Calendar;

public class FitQuizActivity extends AppCompatActivity {

    // ====== Dataset: 30 Questions & Options ======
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

    private int[] correctAnswers = new int[]{
            0, 0, 0, 1, 0, 1, 0, 1, 0, 0,
            0, 0, 0, 0, 1, 0, 1, 0, 0, 0,
            0, 1, 0, 0, 0, 0, 1, 0, 0, 0
    };

    private int score = 0;
    private boolean attemptedToday = false;

    // UI Elements
    private TextView tvQuestion, tvDayNumber, tvCorrect, tvIncorrect, tvAccuracy;
    private LinearLayout optionA, optionB, optionC;
    private TextView optionAText, optionBText, optionCText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fit_quiz);

        // ===== Bottom Bar Color =====
        LinearLayout bottomBar = findViewById(R.id.bottomBar);
        bottomBar.setBackgroundColor(Color.parseColor("#151515"));

        // ===== Header Buttons =====
        ImageButton btnProgress = findViewById(R.id.btnProgress);
        ImageButton btnProfile = findViewById(R.id.btnProfile);
        ImageButton btnNutrient = findViewById(R.id.btnNutrient);
        btnProgress.setColorFilter(Color.GREEN);
        btnProfile.setColorFilter(Color.GREEN);
        btnNutrient.setColorFilter(Color.GREEN);

        // ===== Quiz TextViews =====
        tvQuestion = findViewById(R.id.tvQuestion);
        tvDayNumber = findViewById(R.id.tvDayNumber);
        tvCorrect = findViewById(R.id.tvCorrect);
        tvIncorrect = findViewById(R.id.tvIncorrect);
        tvAccuracy = findViewById(R.id.tvAccuracy);

        // ===== Options =====
        optionA = findViewById(R.id.optionA);
        optionB = findViewById(R.id.optionB);
        optionC = findViewById(R.id.optionC);

        optionAText = findViewById(R.id.optionAText);
        optionBText = findViewById(R.id.optionBText);
        optionCText = findViewById(R.id.optionCText);

        // ===== Day Number =====
        int dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        tvDayNumber.setText("Day " + dayOfMonth + " of 30");

        // ===== Prevent Re-attempt =====
        attemptedToday = checkIfAttemptedFromDB(dayOfMonth);
        if (attemptedToday) {
            disableOptions();
            Toast.makeText(this, "You have already attempted today's quiz!", Toast.LENGTH_LONG).show();
            return;
        }

        // ===== Set Question and Options =====
        int questionIndex = (dayOfMonth - 1) % questions.length;
        tvQuestion.setText(questions[questionIndex]);
        optionAText.setText(options[questionIndex][0]);
        optionBText.setText(options[questionIndex][1]);
        optionCText.setText(options[questionIndex][2]);

        LinearLayout.OnClickListener listener = v -> {
            if (attemptedToday) return;

            int selected = -1;
            if (v.getId() == R.id.optionA) selected = 0;
            else if (v.getId() == R.id.optionB) selected = 1;
            else if (v.getId() == R.id.optionC) selected = 2;

            if (selected == correctAnswers[questionIndex]) {
                v.setBackgroundColor(Color.parseColor("#7CFFB2")); // Green
                score++;
                Toast.makeText(this, "Correct! Score: " + score, Toast.LENGTH_SHORT).show();
            } else {
                v.setBackgroundColor(Color.parseColor("#FF6B6B")); // Red
                Toast.makeText(this, "Incorrect!", Toast.LENGTH_SHORT).show();
            }

            attemptedToday = true;
            disableOptions();
            saveAttemptToDB(dayOfMonth, selected == correctAnswers[questionIndex]);
            updateProgressFromDB();
        };

        optionA.setOnClickListener(listener);
        optionB.setOnClickListener(listener);
        optionC.setOnClickListener(listener);
    }

    private void disableOptions() {
        optionA.setEnabled(false);
        optionB.setEnabled(false);
        optionC.setEnabled(false);
    }

    private boolean checkIfAttemptedFromDB(int day) {
        // TODO: fetch from DB
        return false;
    }

    private void saveAttemptToDB(int day, boolean correct) {
        // TODO: save attempt
    }

    private void updateProgressFromDB() {
        // TODO: fetch correct/incorrect count and accuracy
        tvCorrect.setText("7\nCorrect");
        tvIncorrect.setText("2\nIncorrect");
        tvAccuracy.setText("70%\nAccuracy");
    }
}
