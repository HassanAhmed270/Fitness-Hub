package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

public class DietActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.diet_categories);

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
                openDietList("High_Protein"));

        cardBalanced.setOnClickListener(v ->
                openDietList("Balanced"));

        cardMixed.setOnClickListener(v ->
                openDietList("Mixed"));
    }

    private void openDietList(String planName) {
        Intent intent = new Intent(this, GenericListActivity.class);
        intent.putExtra("TYPE", "DIET");
        intent.putExtra("PLAN_NAME", planName);
        startActivity(intent);
    }
}
