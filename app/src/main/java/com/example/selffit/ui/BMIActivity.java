package com.example.selffit.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

public class BMIActivity extends AppCompatActivity {

    private LinearLayout btnCheck;
    private EditText etWeight, etHeight;
    private TextView today;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bmi_check);

        // Bind views
        btnCheck = findViewById(R.id.btnChecker);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        today = findViewById(R.id.todayBMI);

        // Icon tinting
        ImageView btnProgress = findViewById(R.id.btnProgress);
        ImageView btnProfile = findViewById(R.id.btnProfile);
        ImageView btnNutrient = findViewById(R.id.btnNutrient);
        ImageView imgIcon = findViewById(R.id.imgIcon);

        btnProgress.setColorFilter(Color.GREEN);
        btnProfile.setColorFilter(Color.GREEN);
        btnNutrient.setColorFilter(Color.GREEN);
        imgIcon.setColorFilter(Color.BLUE);

        // Button click → BMI calculation
        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String weightStr = etWeight.getText().toString().trim();
                String heightStr = etHeight.getText().toString().trim();

                // Validation
                if (weightStr.isEmpty()) {
                    etWeight.setError("Enter weight");
                    etWeight.requestFocus();
                    return;
                }

                if (heightStr.isEmpty()) {
                    etHeight.setError("Enter height");
                    etHeight.requestFocus();
                    return;
                }

                double weightKg = Double.parseDouble(weightStr);
                double heightCm = Double.parseDouble(heightStr);
                double heightM = heightCm / 100;

                double bmi = weightKg / (heightM * heightM);
                double bmiRounded = Math.round(bmi * 10.0) / 10.0;

                String category;
                if (bmi < 18.5) {
                    category = "Underweight";
                } else if (bmi < 25) {
                    category = "Normal";
                } else if (bmi < 30) {
                    category = "Overweight";
                } else {
                    category = "Obese";
                }

                // Show BMI on screen
                today.setText(String.valueOf(bmiRounded));

                // Toast result
                Toast.makeText(
                        BMIActivity.this,
                        "BMI: " + bmiRounded + "\nCategory: " + category,
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
