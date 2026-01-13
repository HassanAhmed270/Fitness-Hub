package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

import java.util.Calendar;

public class DietActivity extends AppCompatActivity {
    Calendar calendar = Calendar.getInstance();
    int day = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
    private int userId;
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

        // Bottom bar icons
        ImageButton btnProgress = findViewById(R.id.btnProgress);
        ImageButton btnProfile = findViewById(R.id.btnProfile);
        ImageButton btnNutrient = findViewById(R.id.btnNutrient);

        btnProgress.setColorFilter(Color.GREEN);
        btnProfile.setColorFilter(Color.GREEN);
        btnNutrient.setColorFilter(Color.GREEN);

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
