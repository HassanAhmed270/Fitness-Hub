package com.example.selffit.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.widget.Toast;

import com.example.selffit.handler.DbHandler;

import java.util.ArrayList;
import org.json.JSONObject;
import org.json.JSONException;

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

    public static ArrayList<Exercise> getExerciseListForDay(Context context, String planName, int day) {
        ArrayList<Exercise> exerciseList = new ArrayList<>();
        DbHandler db = new DbHandler(context);
        SQLiteDatabase sqdb = db.getReadableDatabase();

        Log.d("ExerciseDebug", "Fetching exercises for plan: " + planName + ", day: " + day);

        try {
            // 1. Fetch ExercisesPerDay JSON from DB
            String query = "SELECT ExercisesPerDay FROM workout_plans WHERE PlanName = ?";
            Cursor cursor = sqdb.rawQuery(query, new String[]{planName});

            if (cursor.moveToFirst()) {
                String exercisesJson = cursor.getString(0);
                String dayKey = "Day" + 2;

                JSONObject obj = new JSONObject(exercisesJson);

                if (obj.has(dayKey)) {
                    String exercisesStr = obj.getString(dayKey).trim();

                    if (exercisesStr.equalsIgnoreCase("No Exercise for Today Rest Today")) {
                        // Show Toast for rest day
                        Toast.makeText(context, "Rest day! No exercises scheduled today.", Toast.LENGTH_SHORT).show();
                        Log.d("ExerciseDebug", "Rest day detected for Day " + day);
                    } else {
                        // Normal exercises
                        String[] exercisesArray = exercisesStr.split(",");
                        for (String exerciseName : exercisesArray) {
                            exerciseName = exerciseName.trim();

                            // Fetch exercise details from exercises table
                            String exQuery = "SELECT exerciseName, reps, caloriesBurned FROM exercises WHERE exerciseName = ?";
                            Cursor exCursor = sqdb.rawQuery(exQuery, new String[]{exerciseName});

                            if (exCursor.moveToFirst()) {
                                String name = exCursor.getString(0);
                                int reps = exCursor.getInt(1);
                                double calories = exCursor.getDouble(2);
                                exerciseList.add(new Exercise(name, reps, calories));
                                Log.d("ExerciseDebug", "Added exercise: " + name);
                            } else {
                                Log.d("ExerciseDebug", "No details found for exercise: " + exerciseName);
                            }
                            exCursor.close();
                        }
                    }
                } else {
                    Log.d("ExerciseDebug", "Day key not found in JSON: " + dayKey);
                }

            } else {
                Log.d("ExerciseDebug", "No plan found with name: " + planName);
            }

            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
            Log.e("ExerciseDebug", "Error fetching exercises: " + e.getMessage());
        }

        return exerciseList;
    }


}
