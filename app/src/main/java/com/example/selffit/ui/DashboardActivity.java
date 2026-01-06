package com.example.selffit.ui;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.handler.InsertionDiet;
import com.example.selffit.R;
import com.example.selffit.handler.DbHandler;
import com.example.selffit.handler.InsertionExercise;

public class DashboardActivity extends AppCompatActivity {
    TextView welcome;
    LinearLayout workout, bmiChecker,diet,progress,motivation, fitQuiz;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard); // connects login.xml
        welcome=findViewById(R.id.welcome);
        String username = getIntent().getStringExtra("USERNAME_KEY");
        if(username == null) username = "User";

        welcome = findViewById(R.id.welcome);
        if(welcome != null) {
            welcome.setText("Welcome back " + username);
        } else {
            Toast.makeText(this, "Error: welcome TextView is null", Toast.LENGTH_LONG).show();
        }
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
        workout=findViewById(R.id.btnWorkout);
        workout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, WorkoutActivity.class);
                startActivity(intent);
            }
        });
        bmiChecker=findViewById(R.id.btnBMI);
        bmiChecker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, BMIActivity.class);
                startActivity(intent);
            }
        });
        diet=findViewById(R.id.btnDiet);
        diet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, DietActivity.class);
                startActivity(intent);
            }
        });
        progress=findViewById(R.id.btnReport);
        progress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, ProgressActivity.class);
                startActivity(intent);
            }
        });
        motivation=findViewById(R.id.btnMotivation);
        motivation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, MotivationActivity.class);
                startActivity(intent);
            }
        });
        fitQuiz=findViewById(R.id.btnFitQuiz);
        fitQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this,  FitQuizActivity.class);
                startActivity(intent);
            }
        });
        DbHandler db = new DbHandler(this);

// 1️⃣ Check if any diet plan exists
        Cursor cursor = db.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM diet_plans", null);
        boolean isEmpty = true;

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int count = cursor.getInt(0);
                if (count > 0) {
                    isEmpty = false; // Data already exists
                }
            }
            cursor.close();
        }

// 2️⃣ If empty, insert diets + diet plans
        if (isEmpty) {
            InsertionDiet.insertDiets(this);
            InsertionDiet.insertDietPlans(this);
        }

        DbHandler db1 = new DbHandler(this);

// Check exercises table
        Cursor cursorEx = db1.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM exercises", null);
        boolean exercisesEmpty = true;

        if (cursorEx != null) {
            if (cursorEx.moveToFirst()) {
                int count = cursorEx.getInt(0);
                if (count > 0) exercisesEmpty = false;
            }
            cursorEx.close();
        }

// Insert exercises + workout plans if empty
        if (exercisesEmpty) {
            InsertionExercise.insertExercises(this);
            InsertionExercise.insertWorkoutPlans(this);
        }







    }
}
