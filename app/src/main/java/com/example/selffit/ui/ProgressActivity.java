package com.example.selffit.ui;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;

public class ProgressActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.progress_activity);

        GraphView graph = findViewById(R.id.graph);
        GraphView bmiGraph = findViewById(R.id.bmiGraph);

        // Weight series
        LineGraphSeries<DataPoint> series = new LineGraphSeries<>(new DataPoint[]{
                new DataPoint(1, 60),
                new DataPoint(2, 69),
                new DataPoint(3, 65),
                new DataPoint(4, 67),
                new DataPoint(5, 66)
        });

        // BMI series
        LineGraphSeries<DataPoint> bmiSeries = new LineGraphSeries<>(new DataPoint[]{
                new DataPoint(1, 18),
                new DataPoint(2, 19),
                new DataPoint(3, 22),
                new DataPoint(4, 16),
                new DataPoint(5, 22),
                new DataPoint(6, 16),
                new DataPoint(7, 16),

        });

        // Common graph styling
        series.setDrawDataPoints(true);
        series.setDataPointsRadius(10);
        series.setThickness(5);

        bmiSeries.setDrawDataPoints(true);
        bmiSeries.setDataPointsRadius(10);
        bmiSeries.setThickness(5);

        // Weight tap listener with categorization
        series.setOnDataPointTapListener((s, dataPoint) -> {
            double weight = dataPoint.getY();
            String category;

            if (weight < 60) category = "Underweight";
            else if (weight <= 70) category = "Normal";
            else if (weight <= 80) category = "Overweight";
            else category = "Obese";

            Toast.makeText(
                    this,
                    "Day: " + (int) dataPoint.getX() +
                            " | Weight: " + weight +
                            " kg\nCategory: " + category,
                    Toast.LENGTH_SHORT
            ).show();
        });

        // BMI tap listener with standard BMI classification
        bmiSeries.setOnDataPointTapListener((s, dataPoint) -> {
            double bmi = dataPoint.getY();
            String category;

            if (bmi < 18.5) category = "Underweight";
            else if (bmi < 24.9) category = "Normal";
            else if (bmi < 29.9) category = "Overweight";
            else category = "Obese";

            Toast.makeText(
                    this,
                    "Day: " + (int) dataPoint.getX() +
                            " | BMI: " + bmi +
                            "\nCategory: " + category,
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Add series to graphs
        graph.addSeries(series);
        bmiGraph.addSeries(bmiSeries);

        // ------------------- SCALE SETTINGS -------------------

        // Weight Graph
        graph.getViewport().setXAxisBoundsManual(true);
        graph.getViewport().setMinX(0);
        graph.getViewport().setMaxX(6);

        graph.getViewport().setYAxisBoundsManual(true);
        graph.getViewport().setMinY(50);
        graph.getViewport().setMaxY(90);

        graph.getGridLabelRenderer().setHorizontalAxisTitle("Day");
        graph.getGridLabelRenderer().setVerticalAxisTitle("Weight (kg)");

        // BMI Graph
        bmiGraph.getViewport().setXAxisBoundsManual(true);
        bmiGraph.getViewport().setMinX(0);
        bmiGraph.getViewport().setMaxX(8);

        bmiGraph.getViewport().setYAxisBoundsManual(true);
        bmiGraph.getViewport().setMinY(15);
        bmiGraph.getViewport().setMaxY(35);

        bmiGraph.getGridLabelRenderer().setHorizontalAxisTitle("Day");
        bmiGraph.getGridLabelRenderer().setVerticalAxisTitle("BMI");

        // Common styling for labels
        int white = android.graphics.Color.WHITE;
        graph.getGridLabelRenderer().setHorizontalLabelsColor(white);
        graph.getGridLabelRenderer().setVerticalLabelsColor(white);
        graph.getGridLabelRenderer().setHorizontalAxisTitleColor(white);
        graph.getGridLabelRenderer().setVerticalAxisTitleColor(white);

        bmiGraph.getGridLabelRenderer().setHorizontalLabelsColor(white);
        bmiGraph.getGridLabelRenderer().setVerticalLabelsColor(white);
        bmiGraph.getGridLabelRenderer().setHorizontalAxisTitleColor(white);
        bmiGraph.getGridLabelRenderer().setVerticalAxisTitleColor(white);

        graph.getGridLabelRenderer().setNumHorizontalLabels(5);
        graph.getGridLabelRenderer().setNumVerticalLabels(6);
        graph.getGridLabelRenderer().setHumanRounding(true);

        bmiGraph.getGridLabelRenderer().setNumHorizontalLabels(5);
        bmiGraph.getGridLabelRenderer().setNumVerticalLabels(6);
        bmiGraph.getGridLabelRenderer().setHumanRounding(true);
    }
}
