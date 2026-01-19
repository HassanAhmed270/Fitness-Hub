package com.example.selffit.ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.User;
import com.example.selffit.data.UserProgress;
import com.example.selffit.handler.DbHandler;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;
public class ProgressActivity extends AppCompatActivity {

    TextView calories, day,bmi;
    LinearLayout home, btnWorkoutIcon,btnProgress, btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.progress_activity);

        calories = findViewById(R.id.caloriesToday);
        day = findViewById(R.id.dayNo);
        int userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        DbHandler dbh = new DbHandler(this);
        Cursor cursor = dbh.getUserProgress(userId);

        String weightRecord = null;
        String bmiRecord = null;
        int caloriesToday = 0;
        String dayValue = "";

        if (cursor != null && cursor.moveToFirst()) {

            weightRecord = cursor.getString(
                    cursor.getColumnIndexOrThrow("Weight")
            );

            bmiRecord = cursor.getString(
                    cursor.getColumnIndexOrThrow("BmiIndex")
            );

            caloriesToday = cursor.getInt(
                    cursor.getColumnIndexOrThrow("CaloriesBurnedThisDay")
            );

            dayValue = cursor.getString(
                    cursor.getColumnIndexOrThrow("Day")
            );

            cursor.close();
        } else {
            Toast.makeText(this, "No progress data found", Toast.LENGTH_SHORT).show();
            return;
        }
        updateBMI(bmiRecord);
        calories.setText(String.valueOf(caloriesToday));
        day.setText(dayValue);

        GraphView graph = findViewById(R.id.graph);
        GraphView bmiGraph = findViewById(R.id.bmiGraph);

        // ------------------- WEIGHT GRAPH -------------------
        LineGraphSeries<DataPoint> weightSeries =
                new LineGraphSeries<>(convertStringToSeries(weightRecord));

        styleSeries(weightSeries);

        graph.addSeries(weightSeries);

        // ------------------- BMI GRAPH -------------------
        LineGraphSeries<DataPoint> bmiSeries =
                new LineGraphSeries<>(convertStringToSeries(bmiRecord));

        styleSeries(bmiSeries);

        bmiGraph.addSeries(bmiSeries);
        // ------------------- TAP LISTENERS -------------------
        weightSeries.setOnDataPointTapListener((s, dataPoint) -> {
            double weight = dataPoint.getY();
            String category;

            if (weight < 60) category = "Underweight";
            else if (weight <= 70) category = "Normal";
            else if (weight <= 80) category = "Overweight";
            else category = "Obese";

            Toast.makeText(
                    this,
                    "Day: " + (int) dataPoint.getX()
                            + " | Weight: " + weight
                            + " kg\nCategory: " + category,
                    Toast.LENGTH_SHORT
            ).show();
        });

        bmiSeries.setOnDataPointTapListener((s, dataPoint) -> {
            double bmi = dataPoint.getY();
            String category;

            if (bmi < 18.5) category = "Underweight";
            else if (bmi < 24.9) category = "Normal";
            else if (bmi < 29.9) category = "Overweight";
            else category = "Obese";

            Toast.makeText(
                    this,
                    "Day: " + (int) dataPoint.getX()
                            + " | BMI: " + bmi
                            + "\nCategory: " + category,
                    Toast.LENGTH_SHORT
            ).show();
        });

        // ------------------- GRAPH SETTINGS -------------------
        setupWeightGraph(graph);
        setupBmiGraph(bmiGraph);
        home = findViewById(R.id.btnHome);
        btnWorkoutIcon = findViewById(R.id.btnWorkoutIcon);
        btnProgress = findViewById(R.id.btnProgress);
        btnProfile = findViewById(R.id.btnProfile);
        // ===== Bottom Navigation Clicks =====
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(ProgressActivity.this, DashboardActivity.class);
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
    }

    private void updateBMI(String record) {
        String[] values = record.split(",");
        String lastValue = "0"; // default if record is empty

        if (values.length > 0) {
            lastValue = values[values.length - 1]; // last element in array
            bmi=findViewById(R.id.bmiRecord);
            bmi.setText(lastValue);
        }
    }

    // ------------------- HELPERS -------------------

    private DataPoint[] convertStringToSeries(String record) {
        int totalPoints = 7; // always show 7 days
        DataPoint[] points = new DataPoint[totalPoints];

        if (record == null || record.trim().isEmpty()) {
            // No data, fill all 7 with 0
            for (int i = 0; i < totalPoints; i++) {
                points[i] = new DataPoint(i + 1, 0);
            }
            return points;
        }

        String[] values = record.split(",");

        for (int i = 0; i < totalPoints; i++) {
            double y = 0; // default 0
            if (i < values.length) {
                try {
                    y = Double.parseDouble(values[i].trim());
                } catch (NumberFormatException e) {
                    y = 0; // bad data safety
                }
            }
            points[i] = new DataPoint(i + 1, y);
        }
        return points;
    }


    private void styleSeries(LineGraphSeries<DataPoint> series) {
        series.setDrawDataPoints(true);
        series.setDataPointsRadius(10);
        series.setThickness(5);
    }

    private void setupWeightGraph(GraphView graph) {
        graph.getViewport().setXAxisBoundsManual(true);
        graph.getViewport().setMinX(1);
        graph.getViewport().setMaxX(7);

        graph.getViewport().setYAxisBoundsManual(true);
        graph.getViewport().setMinY(40);
        graph.getViewport().setMaxY(100);

        graph.getGridLabelRenderer().setHorizontalAxisTitle("Day");
        graph.getGridLabelRenderer().setVerticalAxisTitle("Weight (kg)");

        applyLabelStyle(graph);
    }

    private void setupBmiGraph(GraphView graph) {
        graph.getViewport().setXAxisBoundsManual(true);
        graph.getViewport().setMinX(1);
        graph.getViewport().setMaxX(7);

        graph.getViewport().setYAxisBoundsManual(true);
        graph.getViewport().setMinY(15);
        graph.getViewport().setMaxY(40);

        graph.getGridLabelRenderer().setHorizontalAxisTitle("Day");
        graph.getGridLabelRenderer().setVerticalAxisTitle("BMI");

        applyLabelStyle(graph);
    }

    private void applyLabelStyle(GraphView graph) {
        int white = android.graphics.Color.WHITE;
        graph.getGridLabelRenderer().setHorizontalLabelsColor(white);
        graph.getGridLabelRenderer().setVerticalLabelsColor(white);
        graph.getGridLabelRenderer().setHorizontalAxisTitleColor(white);
        graph.getGridLabelRenderer().setVerticalAxisTitleColor(white);
    }
}
