package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.MainActivity;
import com.example.selffit.R;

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
//                Intent intent = new Intent(DashboardActivity.this,  fitQuizActivity.class);
//                startActivity(intent);
            }
        });

    }
}
