package com.example.selffit.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

import java.util.Calendar;

public class DietActivity extends AppCompatActivity {
    Calendar calendar = Calendar.getInstance();
    int day = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
    private int userId;

    LinearLayout home, btnWorkoutIcon,btnProgress, btnProfile;
    // ensures day is 1,2,...7
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.diet_categories);
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        home = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);

        // Diet Cards
        FrameLayout cardHighProtein = findViewById(R.id.cardHighProtein);
        FrameLayout cardBalanced = findViewById(R.id.cardBalanced);
        FrameLayout cardMixed = findViewById(R.id.cardMixed);

        cardHighProtein.setOnClickListener(v ->
                openDietList("High_Protein",day));

        cardBalanced.setOnClickListener(v ->
                openDietList("Balanced",day));

        cardMixed.setOnClickListener(v ->
                openDietList("Mixed",day));
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(DietActivity.this, DashboardActivity.class);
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
                            Intent intent = new Intent(DietActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();});
    }

    private void openDietList(String planName,int day) {
        day = ((day - 1) % 7) + 1;
        Intent intent = new Intent(this, GenericListActivity.class);
        intent.putExtra("TYPE", "DIET");
        intent.putExtra("PLAN_NAME", planName);
        intent.putExtra("DAY",day);
        intent.putExtra("USER_ID",userId);
        startActivity(intent);
    }
}
