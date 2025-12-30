package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.MainActivity;
import com.example.selffit.R;

public class DashboardActivity extends AppCompatActivity {
    TextView welcome;
    LinearLayout workout;
    LinearLayout bmiChecker;
    LinearLayout diet;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dashboard); // connects login.xml
        welcome=findViewById(R.id.welcome);
        String username = getIntent().getStringExtra("USERNAME_KEY");
        welcome.setText("Welcome back "+username);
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

    }
}
