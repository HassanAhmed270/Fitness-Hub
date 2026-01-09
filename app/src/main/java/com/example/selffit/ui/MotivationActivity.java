package com.example.selffit.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

import java.util.Calendar;

public class MotivationActivity extends AppCompatActivity {

    TextView dailyMotivation;

    // 7 Daily Quotes
    String[] quotes = {
            "💧 Drink water before, during, and after workouts.",
            "🏃 Consistency beats intensity. Stay active daily.",
            "🥗 Eat clean today to feel strong tomorrow.",
            "🛌 Proper sleep is as important as exercise.",
            "🔥 Push yourself, but respect your limits.",
            "⏱ Short workouts done daily are better than none.",
            "💪 Progress takes time. Don’t quit."
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.motivation);

        dailyMotivation = findViewById(R.id.tvDailyTipMsg);

        // 🔹 Get today's date
        Calendar calendar = Calendar.getInstance();
        int dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH); // 1–31

        // 🔹 Calculate index using modulo
        int index = (dayOfMonth - 1) % 7;

        // 🔹 Set daily quote
        dailyMotivation.setText(quotes[index]);



        // Bottom icons color
        ImageView imageView4 = findViewById(R.id.btnProgress);
        imageView4.setColorFilter(Color.GREEN);

        ImageView imageView5 = findViewById(R.id.btnProfile);
        imageView5.setColorFilter(Color.GREEN);

        ImageView imageView6 = findViewById(R.id.btnNutrient);
        imageView6.setColorFilter(Color.GREEN);
    }
}
