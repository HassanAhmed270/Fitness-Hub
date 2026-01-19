package com.example.selffit.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.selffit.handler.DbHandler;

import org.json.JSONObject;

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
        return reps > 0 ? "Reps: " + reps : "Rest Day";
    }

    /* =====================================================
       FETCH EXERCISES FOR GIVEN PLAN & DAY (FIXED)
       ===================================================== */
    public static ArrayList<Exercise> getExerciseListForDay(
            Context context, String planName, int day) {

        ArrayList<Exercise> exerciseList = new ArrayList<>();
        DbHandler db = new DbHandler(context);
        SQLiteDatabase sqdb = db.getReadableDatabase();

        String dayKey = "Day" + day;   // ✅ FIX: dynamic correct day
        Log.d("ExerciseDebug", "Plan=" + planName + " | DayKey=" + dayKey);

        Cursor cursor = null;
        Cursor exCursor = null;

        try {
            /* ===== 1. FETCH PLAN JSON ===== */
            String query =
                    "SELECT ExercisesPerDay FROM workout_plans WHERE PlanName = ?";
            cursor = sqdb.rawQuery(query, new String[]{planName});

            if (!cursor.moveToFirst()) {
                Log.d("ExerciseDebug", "Workout plan not found");
                return exerciseList;
            }

            String exercisesJson = cursor.getString(0);
            JSONObject jsonObject = new JSONObject(exercisesJson);

            if (!jsonObject.has(dayKey)) {
                Log.d("ExerciseDebug", "Day not found in JSON: " + dayKey);
                return exerciseList;
            }

            String exercisesStr = jsonObject.getString(dayKey).trim();

            /* ===== 2. REST DAY HANDLING ===== */
            if (exercisesStr.toLowerCase().contains("no exercise")) {

                // IMPORTANT: add dummy item so UI can detect rest day
                exerciseList.add(
                        new Exercise("No Exercise - Rest Day", 0, 0)
                );

                Log.d("ExerciseDebug", "Rest day detected");
                return exerciseList;
            }

            /* ===== 3. NORMAL EXERCISES ===== */
            String[] exercisesArray = exercisesStr.split(",");

            for (String exerciseName : exercisesArray) {

                exerciseName = exerciseName.trim().toLowerCase(); // ✅ CASE FIX

                String exQuery =
                        "SELECT exerciseName, reps, caloriesBurned " +
                                "FROM exercises WHERE LOWER(exerciseName) = ?";

                exCursor = sqdb.rawQuery(exQuery, new String[]{exerciseName});

                if (exCursor.moveToFirst()) {
                    String name = exCursor.getString(0);
                    int reps = exCursor.getInt(1);
                    double calories = exCursor.getDouble(2);

                    exerciseList.add(
                            new Exercise(name, reps, calories)
                    );

                    Log.d("ExerciseDebug", "Added exercise: " + name);
                } else {
                    Log.d("ExerciseDebug",
                            "Exercise not found in DB: " + exerciseName);
                }

                exCursor.close();
                exCursor = null;
            }

        } catch (Exception e) {
            Log.e("ExerciseDebug", "Error fetching exercises", e);
        } finally {
            if (cursor != null) cursor.close();
            if (exCursor != null) exCursor.close();
        }

        return exerciseList;
    }
}
