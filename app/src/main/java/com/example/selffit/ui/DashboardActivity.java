package com.example.selffit.ui;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.handler.DbHandler;
import com.example.selffit.handler.InsertionDiet;
import com.example.selffit.handler.InsertionExercise;
import com.example.selffit.handler.InsertionProgress;

public class DashboardActivity extends AppCompatActivity {

    TextView welcome;
    LinearLayout workout, bmiChecker, diet, progress, motivation, fitQuiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard);

        welcome = findViewById(R.id.welcome);

        String username = getIntent().getStringExtra("USERNAME_KEY");
        if (username == null) username = "User";

        int userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String weight = getIntent().getStringExtra("WEIGHT");

        welcome.setText("Welcome back " + username);

        // Icons color
        ImageView imageView = findViewById(R.id.calculate);
        imageView.setColorFilter(Color.RED); // simple red color
        ImageView imageView2 = findViewById(R.id.diet);
        imageView2.setColorFilter(Color.BLUE); // simple red colo
        ImageView imageView3 = findViewById(R.id.report);
        imageView3.setColorFilter(Color.YELLOW); // simple red colo
        ImageView imageView4 = findViewById(R.id.btnProgress);
        imageView4.setColorFilter(Color.GREEN); // simple red colo
        ImageView imageView5 = findViewById(R.id.btnProfile);
        imageView5.setColorFilter(Color.GREEN); // simple red colo
        ImageView imageView6 = findViewById(R.id.btnNutrient);
        imageView6.setColorFilter(Color.GREEN); // simple red colo

        // Navigation
        workout = findViewById(R.id.btnWorkout);
        workout.setOnClickListener(v ->{
                Intent intent=new Intent(this, WorkoutActivity.class);
                intent.putExtra("USER_ID", userId);
                startActivity(intent);
        });

        bmiChecker = findViewById(R.id.btnBMI);
        bmiChecker.setOnClickListener(v -> {
            Intent intent = new Intent(this, BMIActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        diet = findViewById(R.id.btnDiet);
        diet.setOnClickListener(v ->
                startActivity(new Intent(this, DietActivity.class)));

        progress = findViewById(R.id.btnReport);
        progress.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProgressActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        motivation = findViewById(R.id.btnMotivation);
        motivation.setOnClickListener(v ->
                startActivity(new Intent(this, MotivationActivity.class)));

        fitQuiz = findViewById(R.id.btnFitQuiz);
        fitQuiz.setOnClickListener(v ->
                startActivity(new Intent(this, FitQuizActivity.class)));

        DbHandler db = new DbHandler(this);

        // ------------------ DIET CHECK ------------------
        boolean isDietEmpty = true;
        Cursor cursorDiet = db.getReadableDatabase()
                .rawQuery("SELECT COUNT(*) FROM diet_plans", null);

        if (cursorDiet.moveToFirst() && cursorDiet.getInt(0) > 0) {
            isDietEmpty = false;
        }
        cursorDiet.close();

        if (isDietEmpty) {
            InsertionDiet.insertDiets(this);
            InsertionDiet.insertDietPlans(this);
        }

        // ------------------ EXERCISES CHECK ------------------
        boolean exercisesEmpty = true;
        Cursor cursorEx = db.getReadableDatabase()
                .rawQuery("SELECT COUNT(*) FROM exercises", null);

        if (cursorEx.moveToFirst() && cursorEx.getInt(0) > 0) {
            exercisesEmpty = false;
        }
        cursorEx.close();

        if (exercisesEmpty) {
            InsertionExercise.insertExercises(this);
            InsertionExercise.insertWorkoutPlans(this);
        }

        // ------------------ USER PROGRESS CHECK ------------------
        boolean userProgressEmpty = true;
        Cursor cursorPr = db.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM user_progress WHERE UserId = ?",
                new String[]{String.valueOf(userId)}
        );

        if (cursorPr.moveToFirst() && cursorPr.getInt(0) > 0) {
            userProgressEmpty = false;
        }
        cursorPr.close();

        if (userProgressEmpty) {
            InsertionProgress progressInit = new InsertionProgress(this);
            progressInit.initProgressIfNotExists(userId, weight);
        }
    }
}
