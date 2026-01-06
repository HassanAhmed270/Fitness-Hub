package com.example.selffit.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.selffit.handler.DbHandler;

import java.util.ArrayList;

public class Exercise implements DisplayItem {

    private String name;
    private int reps;
    private double calories;

    public Exercise(String name, int reps, double calories) {
        this.name = name;
        this.reps = reps;
        this.calories = calories;
    }

    public String getName() {
        return name;
    }

    public double getCalories() {
        return calories;
    }

    public int getRepsPerSet() {
        return reps;
    }

    @Override
    public String getTitle() {
        return name;
    }

    @Override
    public String getSubtitle() {
        return "Reps: " + reps;
    }

    /**
     * Fetch exercises for a given plan name from the database
     */
    public static ArrayList<Exercise> getExerciseList(Context context, String planName) {
        ArrayList<Exercise> exerciseList = new ArrayList<>();
        DbHandler db = new DbHandler(context);
        SQLiteDatabase sqdb = db.getReadableDatabase();

        try {
            String query = "SELECT Exercises FROM workout_plans WHERE PlanName = ?";
            Cursor cursor = sqdb.rawQuery(query, new String[]{planName});

            if (cursor.moveToFirst()) {
                String exercisesStr = cursor.getString(0);
                String[] exercisesArray = exercisesStr.split(",");

                for (String exerciseName : exercisesArray) {
                    exerciseName = exerciseName.trim();

                    String exQuery =
                            "SELECT exerciseName, reps, caloriesBurned FROM exercises WHERE exerciseName = ?";
                    Cursor exCursor = sqdb.rawQuery(exQuery, new String[]{exerciseName});

                    if (exCursor.moveToFirst()) {
                        String name = exCursor.getString(0);
                        int reps = exCursor.getInt(1);
                        double calories = exCursor.getDouble(2);

                        exerciseList.add(new Exercise(name, reps, calories));
                    }
                    exCursor.close();
                }
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (exerciseList.isEmpty()) {
            exerciseList.add(new Exercise("Chinups", 10, 50));
            exerciseList.add(new Exercise("Hip Thrusts", 12, 60));
            exerciseList.add(new Exercise("Plank", 1, 30));
            exerciseList.add(new Exercise("Pullups", 8, 55));
            exerciseList.add(new Exercise("Lunges", 15, 40));
            exerciseList.add(new Exercise("Squats", 12, 45));
            exerciseList.add(new Exercise("Calf Raises", 20, 25));
            exerciseList.add(new Exercise("Mountain Climbers", 30, 35));
            exerciseList.add(new Exercise("Burpees", 10, 70));
        }

        return exerciseList;
    }
}
