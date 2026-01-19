package com.example.selffit.ui;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

import java.util.Calendar;

public class MotivationActivity extends AppCompatActivity {

    TextView dailyMotivation;

    private LinearLayout home, btnWorkoutIcon,btnProgress, btnProfile;
    private int userId;
    private ImageView motivated;

    // 7 Daily Quotes
    String[] quotes = {
            "💧\n\"Drink water before, during, and after workouts.\"",
            "🏃\n\"Consistency beats intensity. Stay active daily.\"",
            "🥗\n\"Eat clean today to feel strong tomorrow.\"",
            "🛌\n\"Proper sleep is as important as exercise.\"",
            "🔥\n\"Push yourself, but respect your limits.\"",
            "⏱\n\"Short workouts done daily are better than none.\"",
            "💪\n\"Progress takes time. Don’t quit.\""
    };



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.motivation);
        motivated=findViewById(R.id.motivated);
        motivated.setColorFilter(Color.GREEN, PorterDuff.Mode.SRC_IN);
        userId = getIntent().getIntExtra("USER_ID", -1);
        home = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MotivationActivity.this, DashboardActivity.class);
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
            Toast.makeText(this, "Profile coming soon!", Toast.LENGTH_SHORT).show();
        });
        dailyMotivation = findViewById(R.id.tvDailyTipMsg);

        // 🔹 Get today's date
        Calendar calendar = Calendar.getInstance();
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH); // 1–31

        // 🔹 Calculate index using modulo
        int index = (dayOfMonth - 1) % 7;

        // 🔹 Set daily quote
        dailyMotivation.setText(quotes[index]);

    }
}
