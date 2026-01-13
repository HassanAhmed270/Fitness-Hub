package com.example.selffit.data;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Iterator;
import java.util.Map;

public class DietPlan {

    // Attributes matching table columns
    private int planId;          // Auto-generated in DB
    private String planName;
    private String dietsPerDay;  // JSON string

    // Constructors
    public DietPlan() {
    }

    public DietPlan(String planName, String dietsPerDay) {
        this.planName = planName;
        this.dietsPerDay = dietsPerDay;
    }

    // PlanId
    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    // PlanName
    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    // DietsPerDay (JSON String)
    public String getDietsPerDay() {
        return dietsPerDay;
    }

    public void setDietsPerDay(String dietsPerDay) {
        this.dietsPerDay = dietsPerDay;
    }

    // Convert JSON String → JSONObject
    public JSONObject getDietsPerDayAsJson() {
        try {
            return new JSONObject(dietsPerDay);
        } catch (JSONException e) {
            e.printStackTrace();
            return new JSONObject();
        }
    }

    // 🔹 Get all meals for a specific day (Breakfast, Lunch, Dinner)
    public JSONObject getMealsForDay(String day) {
        try {
            JSONObject root = new JSONObject(dietsPerDay);
            if (root.has(day)) {
                return root.getJSONObject(day);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return new JSONObject();
    }

    // 🔹 Get diet items for specific day + meal
    public String[] getDietForDayAndMeal(String day, String meal) {
        try {
            JSONObject meals = getMealsForDay(day);
            if (meals.has(meal)) {
                return meals.getString(meal).split(",");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new String[0];
    }

    // 🔹 Set diets using Map structure
    // Map<Day, Map<Meal, Items>>
    public void setDietsFromMap(Map<String, Map<String, String>> dietMap) {
        JSONObject root = new JSONObject();

        try {
            for (String day : dietMap.keySet()) {
                JSONObject meals = new JSONObject(dietMap.get(day));
                root.put(day, meals);
            }
            this.dietsPerDay = root.toString();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // 🔹 Utility: Print complete diet plan (Debug)
    public void printDietPlan() {
        try {
            JSONObject root = new JSONObject(dietsPerDay);
            Iterator<String> days = root.keys();

            while (days.hasNext()) {
                String day = days.next();
                JSONObject meals = root.getJSONObject(day);
                Iterator<String> mealKeys = meals.keys();

                while (mealKeys.hasNext()) {
                    String meal = mealKeys.next();
                    String items = meals.getString(meal);
                    System.out.println(day + " - " + meal + ": " + items);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
