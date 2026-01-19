package com.example.selffit.handler;

import android.content.Context;
import android.util.Log;

import com.example.selffit.data.WorkoutPlan;
import com.example.selffit.data.Exercise;

import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

public class InsertionExercise {

    private static final String TAG = "InsertionExercise";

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

    // Hardcoded workout plans with day-wise exercises
    public static Map<String, String>[] workoutPlans = new Map[]{
            new LinkedHashMap<String, String>() {{
                put("Day1", "Pushups,Squats,Burpees,Plank,Lunges,Pullups,Chinups");
                put("Day2", "Squats,Burpees,Lunges,Calf Raises,Pullups,Chinups,Pushups");
                put("Day3", "Plank,Mountain Climbers,Burpees,Squats,Lunges,Pushups,Pullups");
                put("Day4", "Chinups,Pullups,Squats,Lunges,Calf Raises,Burpees,Pushups");
                put("Day5", "No Exercise for Today Rest Today");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "Pushups,Squats,Plank,Burpees,Lunges,Mountain Climbers,Chinups");
            }},
            new LinkedHashMap<String, String>() {{
                put("Day1", "Squats,Lunges,Hip Thrusts,Calf Raises,Burpees,Plank,Mountain Climbers");
                put("Day2", "Lunges,Squats,Calf Raises,Hip Thrusts,Burpees,Mountain Climbers,Plank");
                put("Day3", "Squats,Lunges,Hip Thrusts,Calf Raises,Burpees,Plank,Mountain Climbers");
                put("Day4", "Lunges,Squats,Calf Raises,Hip Thrusts,Burpees,Mountain Climbers,Plank");
                put("Day5", "No Exercise for Today Rest Today");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "Squats,Lunges,Hip Thrusts,Calf Raises,Burpees,Plank,Mountain Climbers");
            }},
            new LinkedHashMap<String, String>() {{
                put("Day1", "Chinups,Pullups,Pushups,Squats,Plank,Lunges,Burpees");
                put("Day2", "Pushups,Pullups,Chinups,Squats,Lunges,Calf Raises,Plank");
                put("Day3", "Chinups,Pullups,Pushups,Squats,Plank,Lunges,Burpees");
                put("Day4", "Pushups,Pullups,Squats,Lunges,Calf Raises,Plank,Burpees");
                put("Day5", "No Exercise for Today Rest Today");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "Chinups,Pullups,Pushups,Squats,Plank,Lunges,Burpees");
            }},
            new LinkedHashMap<String, String>() {{
                put("Day1", "Pushups,Squats,Burpees,Plank,Lunges,Pullups,Chinups");
                put("Day2", "Squats,Lunges,Pushups,Burpees,Plank,Mountain Climbers,Calf Raises");
                put("Day3", "Pushups,Squats,Burpees,Plank,Lunges,Pullups,Chinups");
                put("Day4", "Squats,Lunges,Pushups,Burpees,Plank,Mountain Climbers,Calf Raises");
                put("Day5", "No Exercise for Today Rest Today");
                put("Day6", "No Exercise for Today Rest Today");
                put("Day7", "Pushups,Squats,Burpees,Plank,Lunges,Pullups,Chinups");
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
                if (success) Log.d(TAG, "Inserted exercise: " + name);
                else Log.e(TAG, "Failed to insert exercise: " + name);
            } catch (Exception e) {
                Log.e(TAG, "Error inserting exercise: " + name, e);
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
                JSONObject json = new JSONObject(dayExercises);
                String exercisesPerDayJson = json.toString();

                boolean success = db.insertWorkoutPlan(context, new WorkoutPlan(planName, exercisesPerDayJson));
                if (success) Log.d(TAG, "Inserted plan: " + planName);
                else Log.e(TAG, "Failed to insert plan: " + planName);

            } catch (Exception e) {
                Log.e(TAG, "Error inserting plan: " + planName, e);
            }
        }
    }
}
