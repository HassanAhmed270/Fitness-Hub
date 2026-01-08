package com.example.selffit.data;

public class UserProgress {

    private int progressId;
    private int userId;
    private String day; // e.g. "2026-01-03"
    private int progressPercentage;
    private int caloriesBurnedThisDay;
    private int caloriesBurnedPerMonth;
    private String weightRecord;
    private String bmiIndexRecord;

    public UserProgress(int userId, String day,
                        int progressPercentage,
                        int caloriesBurnedThisDay,
                        int caloriesBurnedPerMonth,
                        String weight,
                        String bmiIndex) {

        this.userId = userId;
        this.day = day;
        this.progressPercentage = progressPercentage;
        this.caloriesBurnedThisDay = caloriesBurnedThisDay;
        this.caloriesBurnedPerMonth = caloriesBurnedPerMonth;
        this.weightRecord = weight;
        this.bmiIndexRecord = bmiIndex;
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

    public String getWeight() {
        return weightRecord;
    }

    public String getBmiIndex() {
        return bmiIndexRecord;
    }
}
