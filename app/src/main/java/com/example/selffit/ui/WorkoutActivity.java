package com.example.selffit.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

public class WorkoutActivity extends AppCompatActivity {
    TextView welcome;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.workout_listing); // connects login.xml
        ImageView imageView4 = findViewById(R.id.btnProgress);
        imageView4.setColorFilter(Color.GREEN); // simple red colo
        ImageView imageView5 = findViewById(R.id.btnProfile);
        imageView5.setColorFilter(Color.GREEN); // simple red colo
        ImageView imageView6 = findViewById(R.id.btnNutrient);
        imageView6.setColorFilter(Color.GREEN); // simple red colo
    }
}
