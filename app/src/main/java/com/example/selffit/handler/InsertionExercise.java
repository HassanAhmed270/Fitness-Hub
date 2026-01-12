package com.example.selffit.handler;

import android.content.Context;
import android.widget.Toast;

import com.example.selffit.data.WorkoutPlan;
import com.example.selffit.data.Exercise;

import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

public class InsertionExercise {

    // Hardcoded exercises (all lowercase)
    public static Object[][] exercises = {
            {"chinups", 8, 100.0},
            {"hip thrusts", 12, 120.0},
            {"plank", 1, 60.0},
            {"pullups", 8, 100.0},
            {"lunges", 12, 110.0},
            {"squats", 12, 120.0},
            {"calf raises", 15, 50.0},
            {"mountain climbers", 12, 180.0},
            {"burpees", 10, 200.0},
            {"pushup", 12, 80.0},
            {"benchpress", 10, 150.0},
            {"dumbbell fly", 12, 120.0}
    };

    // Hardcoded workout plans with day-wise exercises (as maps)
    public static Map<String, String>[] workoutPlans = new Map[] {
            new LinkedHashMap<String, String>() {{
                put("Day1", "pushup,pullup,chinups");
                put("Day2", "plank,burpees,squats");
                put("Day3", "No Exercise for Today Rest Today");
                put("Day4", "plank,burpees,squats");
                put("Day5", "lunges,calf raises");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "plank,burpees,squats");
            }},
            new LinkedHashMap<String, String>() {{
                put("Day1", "squats,lunges,hip thrusts");
                put("Day2", "calf raises,lunges,squats");
                put("Day3", "No Exercise for Today Rest Today");
                put("Day4", "mountain climbers,burpees");
                put("Day5", "calf raises,lunges,squats");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "mountain climbers,burpees");
            }},
            new LinkedHashMap<String, String>() {{
                put("Day1", "chinups,pullup,chinups");
                put("Day2", "pushup,pullup,chinups");
                put("Day3", "No Exercise for Today Rest Today");
                put("Day4", "pushup,pullup");
                put("Day5", "chinups,pullup,chinups");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "pushup,pullup,chinups");
            }},
            new LinkedHashMap<String, String>() {{
                put("Day1", "pushup,benchpress,pushup");
                put("Day2", "dumbbell fly,pushup,benchpress");
                put("Day3", "No Exercise for Today Rest Today");
                put("Day4", "plank,burpees");
                put("Day5", "dumbbell fly,pushup,benchpress");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "plank,burpees");
            }}
    };

    // Corresponding plan names
    public static String[] planNames = {
            "Full Body",
            "Leg",
            "Biceps",
            "Chest and Shoulder"
    };

    // Insert exercises into DB
    public static void insertExercises(Context context) {
        DbHandler db = new DbHandler(context);

        for (Object[] ex : exercises) {
            String name = (String) ex[0];
            int reps = (int) ex[1];
            double calories = (double) ex[2];

            try {
                boolean success = db.insertExercise(context, new Exercise(name, reps, calories));
                if (success) {
                    Toast.makeText(context, "Inserted exercise: " + name, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to insert exercise: " + name, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Error inserting exercise: " + name, Toast.LENGTH_LONG).show();
            }
        }
    }

    // Insert workout plans into DB
    public static void insertWorkoutPlans(Context context) {
        DbHandler db = new DbHandler(context);

        for (int i = 0; i < workoutPlans.length; i++) {
            String planName = planNames[i];
            Map<String, String> dayExercises = workoutPlans[i];

            try {
                // Convert Map to JSON string
                JSONObject json = new JSONObject(dayExercises);
                String exercisesPerDayJson = json.toString();

                boolean success = db.insertWorkoutPlan(context, new WorkoutPlan(planName, exercisesPerDayJson));
                if (success) {
                    Toast.makeText(context, "Inserted plan: " + planName, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to insert plan: " + planName, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Error inserting plan: " + planName, Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        }
    }
}
