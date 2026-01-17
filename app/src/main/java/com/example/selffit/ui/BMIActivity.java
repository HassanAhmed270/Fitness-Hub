package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.handler.DbHandler;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;

public class BMIActivity extends AppCompatActivity {

    private EditText etWeight, etFeet;
    private int userId;
    private DbHandler db;
    private String bmiRecord,weightRecord; // comma separated BMI values
    private LinearLayout home, btnWorkoutIcon,btnProgress, btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bmi_check);
        home = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);
        home.setOnClickListener(v -> Toast.makeText(this, "Already on Home", Toast.LENGTH_SHORT).show());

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
            Toast.makeText(this, "Profile coming soon!", Toast.LENGTH_SHORT).show();
        });
        // -------------------- BIND VIEWS --------------------
        MaterialCardView btnCheck = findViewById(R.id.btnChecker);
        etWeight = findViewById(R.id.etWeight);
        etFeet = findViewById(R.id.etFeet);


        // -------------------- USER ID --------------------
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = new DbHandler(this);

        // -------------------- LOAD PREVIOUS BMI --------------------
        // ONLY WORKING PART (as you requested)
        bmiRecord = db.getUserBmi(userId);
        ArrayList<String> recordList = new ArrayList<>(Arrays.asList(bmiRecord.split(",")));
        weightRecord = db.getUserWeight(userId);
        ArrayList<String> weightList = new ArrayList<>(Arrays.asList(weightRecord.split(",")));
        // -------------------- BUTTON CLICK --------------------
        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String weightStr = etWeight.getText().toString().trim();
                String feetStr = etFeet.getText().toString().trim();

                if (weightStr.isEmpty()) {
                    etWeight.setError("Enter weight");
                    etWeight.requestFocus();
                    return;
                }

                if (feetStr.isEmpty()) {
                    etFeet.setError("Enter valid height");
                }

                double weightKg = Double.parseDouble(weightStr);
                double feet = Double.parseDouble(feetStr);

                double heightM = feet * 12 * 0.0254;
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

                Toast.makeText(
                        BMIActivity.this,
                        "BMI: " + bmiRounded + "\nCategory: " + category,
                        Toast.LENGTH_LONG
                ).show();
                // ===== BMI RECORDS =====
                if (!recordList.isEmpty() && recordList.size() > 6) {
                    recordList.subList(0, recordList.size() - 6).clear();
                }
                recordList.add(String.valueOf(bmiRounded));

                String bmiRecord = String.join(",", recordList);
                db.updateUserBmi(userId, bmiRecord);


// ===== WEIGHT RECORDS (SAME LOGIC) =====
                if (!weightList.isEmpty() && weightList.size() > 6) {
                    weightList.subList(0, weightList.size() - 6).clear();
                }
                weightList.add(String.valueOf(weightKg));

                String weightRecord = String.join(",", weightList);
                db.updateUserWeight(userId, weightRecord);
            }
        });

    }
}