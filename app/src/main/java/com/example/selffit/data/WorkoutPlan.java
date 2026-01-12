package com.example.selffit.data;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

public class WorkoutPlan {

    // Attributes matching table columns
    private int planId;           // Optional: auto-generated in DB
    private String planName;
    private String exercisesPerDay; // JSON string {"Day1":"Pushup,Squat","Day2":"Pullup,Plank"}

    // Constructor
    public WorkoutPlan() {
    }

    public WorkoutPlan(String planName, String exercisesPerDay) {
        this.planName = planName;
        this.exercisesPerDay = exercisesPerDay;
    }

    // Getter and Setter for PlanId
    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    // Getter and Setter for PlanName
    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    // Getter and Setter for ExercisesPerDay (JSON string)
    public String getExercisesPerDay() {
        return exercisesPerDay;
    }

    public void setExercisesPerDay(String exercisesPerDay) {
        this.exercisesPerDay = exercisesPerDay;
    }

    /**
     * Optional: Convert JSON string to Map<String, String> for easy access
     */
    public JSONObject getExercisesPerDayAsJson() {
        try {
            return new JSONObject(exercisesPerDay);
        } catch (JSONException e) {
            e.printStackTrace();
            return new JSONObject();
        }
    }

    /**
     * Optional: Get exercises of a specific day as array
     */
    public String[] getExercisesForDay(String day) {
        try {
            JSONObject obj = new JSONObject(exercisesPerDay);
            if (obj.has(day)) {
                return obj.getString(day).split(",");
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return new String[0]; // return empty array if day not found
    }

    /**
     * Optional: Build JSON string from Map<String, String> (day -> exercises)
     */
    public void setExercisesFromMap(Map<String, String> dayExercises) {
        JSONObject obj = new JSONObject(dayExercises);
        this.exercisesPerDay = obj.toString();
    }
}
