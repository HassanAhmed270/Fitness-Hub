package com.example.selffit.data;

public class UserProgress {

    private int progressId;
    private int userId;
    private String day; // e.g. "2026-01-03"
    private int progressPercentage;
    private int caloriesBurnedThisDay;
    private int caloriesBurnedPerMonth;
    private float weight;
    private float bmiIndex;

    public UserProgress(int progressId, int userId, String day,
                        int progressPercentage,
                        int caloriesBurnedThisDay,
                        int caloriesBurnedPerMonth,
                        float weight,
                        float bmiIndex) {

        this.progressId = progressId;
        this.userId = userId;
        this.day = day;
        this.progressPercentage = progressPercentage;
        this.caloriesBurnedThisDay = caloriesBurnedThisDay;
        this.caloriesBurnedPerMonth = caloriesBurnedPerMonth;
        this.weight = weight;
        this.bmiIndex = bmiIndex;
    }

    public int getProgressId() {
        return progressId;
    }

    public void setProgressId(int progressId) {
        this.progressId = progressId;
    }

    public int getUserId() {
        return userId;
    }

    public String getDay() {
        return day;
    }

    public int getProgressPercentage() {
        return progressPercentage;
    }

    public int getCaloriesBurnedThisDay() {
        return caloriesBurnedThisDay;
    }

    public int getCaloriesBurnedPerMonth() {
        return caloriesBurnedPerMonth;
    }

    public float getWeight() {
        return weight;
    }

    public float getBmiIndex() {
        return bmiIndex;
    }
}
