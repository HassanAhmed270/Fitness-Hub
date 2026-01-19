package com.example.selffit.handler;

import android.content.Context;
import android.util.Log;

import com.example.selffit.data.DietPlan;

import org.json.JSONObject;

public class InsertionDiet {

    private static final String TAG = "InsertionDiet";

    // Hardcoded diets list
    public static Object[][] diets = {
            {"Oats", "1 bowl", 150.0},
            {"Boiled Eggs", "2 eggs", 140.0},
            {"Grilled Chicken", "150g", 250.0},
            {"Salad", "1 plate", 90.0},
            {"Brown Rice", "1 cup", 220.0},
            {"Protein Shake", "1 scoop", 120.0},
            {"Greek Yogurt", "1 cup", 100.0},
            {"Quinoa", "1 cup", 120.0},
            {"Nuts", "30g", 180.0},
            {"Fruit Salad", "1 bowl", 80.0},
            {"Fish", "150g", 230.0},
            {"Vegetables", "1 plate", 70.0}
    };

    // Hardcoded diet plans for 7 days/week
    public static Object[][] dietPlans = {
            {
                    "High_Protein",
                    "Day1:Breakfast:Oats,Boiled Eggs|Lunch:Grilled Chicken,Brown Rice|Dinner:Fish,Vegetables",
                    "Day2:Breakfast:Protein Shake,Greek Yogurt|Lunch:Grilled Chicken,Quinoa|Dinner:Fish,Salad",
                    "Day3:Breakfast:Oats,Boiled Eggs|Lunch:Grilled Chicken,Brown Rice|Dinner:Fish,Vegetables",
                    "Day4:Breakfast:Protein Shake,Greek Yogurt|Lunch:Grilled Chicken,Quinoa|Dinner:Fish,Salad",
                    "Day5:Breakfast:Oats,Boiled Eggs|Lunch:Grilled Chicken,Brown Rice|Dinner:Fish,Vegetables",
                    "Day6:Breakfast:Protein Shake,Greek Yogurt|Lunch:Grilled Chicken,Quinoa|Dinner:Fish,Salad",
                    "Day7:Breakfast:Oats,Boiled Eggs|Lunch:Grilled Chicken,Brown Rice|Dinner:Fish,Vegetables"
            },
            {
                    "Balanced",
                    "Day1:Breakfast:Oats,Greek Yogurt|Lunch:Brown Rice,Salad|Dinner:Fish,Vegetables",
                    "Day2:Breakfast:Oats,Boiled Eggs|Lunch:Brown Rice,Quinoa|Dinner:Grilled Chicken,Salad",
                    "Day3:Breakfast:Oats,Greek Yogurt|Lunch:Brown Rice,Salad|Dinner:Fish,Vegetables",
                    "Day4:Breakfast:Oats,Boiled Eggs|Lunch:Brown Rice,Quinoa|Dinner:Grilled Chicken,Salad",
                    "Day5:Breakfast:Oats,Greek Yogurt|Lunch:Brown Rice,Salad|Dinner:Fish,Vegetables",
                    "Day6:Breakfast:Oats,Boiled Eggs|Lunch:Brown Rice,Quinoa|Dinner:Grilled Chicken,Salad",
                    "Day7:Breakfast:Oats,Greek Yogurt|Lunch:Brown Rice,Salad|Dinner:Fish,Vegetables"
            },
            {
                    "Mixed",
                    "Day1:Breakfast:Oats,Nuts|Lunch:Grilled Chicken,Salad|Dinner:Protein Shake,Quinoa",
                    "Day2:Breakfast:Greek Yogurt,Boiled Eggs|Lunch:Brown Rice,Grilled Chicken|Dinner:Fish,Vegetables",
                    "Day3:Breakfast:Oats,Nuts|Lunch:Grilled Chicken,Salad|Dinner:Protein Shake,Quinoa",
                    "Day4:Breakfast:Greek Yogurt,Boiled Eggs|Lunch:Brown Rice,Grilled Chicken|Dinner:Fish,Vegetables",
                    "Day5:Breakfast:Oats,Nuts|Lunch:Grilled Chicken,Salad|Dinner:Protein Shake,Quinoa",
                    "Day6:Breakfast:Greek Yogurt,Boiled Eggs|Lunch:Brown Rice,Grilled Chicken|Dinner:Fish,Vegetables",
                    "Day7:Breakfast:Oats,Nuts|Lunch:Grilled Chicken,Salad|Dinner:Protein Shake,Quinoa"
            }
    };

    // ------------------ Insert diets into DB ------------------
    public static void insertDiets(Context context) {
        DbHandler db = new DbHandler(context);

        for (Object[] diet : diets) {
            String name = (String) diet[0];
            String quantity = (String) diet[1];
            double calories = (double) diet[2];

            try {
                boolean success = db.insertDiet(context, name, quantity, calories);
                if (success) Log.d(TAG, "Inserted diet: " + name);
                else Log.e(TAG, "Failed to insert diet: " + name);
            } catch (Exception e) {
                Log.e(TAG, "Error inserting diet: " + name, e);
            }
        }
    }

    // ------------------ Insert diet plans into DB ------------------
    public static void insertDietPlans(Context context) {
        DbHandler db = new DbHandler(context);

        for (Object[] plan : dietPlans) {
            String planName = (String) plan[0];

            try {
                JSONObject jsonDays = new JSONObject();
                for (int i = 1; i <= 7; i++) {
                    jsonDays.put("Day" + i, plan[i]);
                }

                DietPlan dietPlan = new DietPlan();
                dietPlan.setPlanName(planName);
                dietPlan.setDietsPerDay(jsonDays.toString());

                boolean success = db.insertDietPlan(context, dietPlan);
                if (success) Log.d(TAG, "Inserted diet plan: " + planName);
                else Log.e(TAG, "Failed to insert diet plan: " + planName);

            } catch (Exception e) {
                Log.e(TAG, "Error inserting diet plan: " + planName, e);
            }
        }
    }
}
