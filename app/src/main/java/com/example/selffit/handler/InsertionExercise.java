package com.example.selffit.handler;

import android.content.Context;
import android.widget.Toast;

import com.example.selffit.data.WorkoutPlan;
import com.example.selffit.data.Exercise;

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
            {"burpees", 10, 200.0}
    };

    // Hardcoded workout plans (all lowercase)
    public static Object[][] workoutPlans = {
            {"Full Body", "pushup,pullup,chinups,plank,burpees,squats,lunges,calf raises"},
            {"Leg", "squats,lunges,hip thrusts,calf raises,lunges,squats,mountain climbers,burpees"},
            {"Biceps", "chinups,pullup,chinups,pushup,pullup,chinups,pushup,pullup"},
            {"Chest and Shoulder", "pushup,benchpress,pushup,dumbbell fly,pushup,benchpress,plank,burpees"}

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

        for (Object[] plan : workoutPlans) {
            String planName = (String) plan[0];
            String exercises = (String) plan[1];

            try {
                boolean success = db.insertWorkoutPlan(context, new WorkoutPlan(planName, exercises));
                if (success) {
                    Toast.makeText(context, "Inserted plan: " + planName, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to insert plan: " + planName, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Error inserting plan: " + planName, Toast.LENGTH_LONG).show();
            }
        }
    }
}
