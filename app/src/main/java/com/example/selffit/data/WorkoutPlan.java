package com.example.selffit.data;
public class WorkoutPlan {

    // Attributes matching table columns
    private int planId;          // Optional: auto-generated in DB
    private String planName;
    private String exercises;    // Comma-separated exercise string

    // Constructor
    public WorkoutPlan() {
    }

    public WorkoutPlan(String planName, String exercises) {
        this.planName = planName;
        this.exercises = exercises;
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

    // Getter and Setter for Exercises
    public String getExercises() {
        return exercises;
    }

    public void setExercises(String exercises) {
        this.exercises = exercises;
    }

    // Optional: method to get exercises as an array
    public String[] getExercisesArray() {
        return exercises.split(",");
    }
}
