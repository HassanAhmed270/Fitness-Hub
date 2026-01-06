package com.example.selffit.handler;
import android.content.Context;
import android.widget.Toast;

public class InsertionDiet {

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
            {"Nuts", "30g", 180.0}
    };

    // Hardcoded diet plans using categories
    public static Object[][] dietPlans = {
            {"HIGH_PROTEIN", "Grilled Chicken,Protein Shake,Boiled Eggs,Greek Yogurt,Nuts"},
            {"BALANCED", "Oats,Brown Rice,Salad,Boiled Eggs,Quinoa"},
            {"MIXED", "Oats,Grilled Chicken,Salad,Protein Shake,Nuts"}
    };

    // Insert diets into DB
    public static void insertDiets(Context context) {
        DbHandler db = new DbHandler(context);

        for (Object[] diet : diets) {
            String name = (String) diet[0];
            String quantity = (String) diet[1];
            double calories = (double) diet[2];

            try {
                boolean success = db.insertDiet(context, name, quantity, calories);
                if (success) {
                    Toast.makeText(context, "Inserted diet: " + name, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to insert diet: " + name, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Error inserting diet: " + name, Toast.LENGTH_LONG).show();
            }
        }
    }

    // Insert diet plans into DB
    public static void insertDietPlans(Context context) {
        DbHandler db = new DbHandler(context);

        for (Object[] plan : dietPlans) {
            String planName = (String) plan[0]; // matches category
            String diets = (String) plan[1];

            try {
                boolean success = db.insertDietPlan(context, planName, diets);
                if (success) {
                    Toast.makeText(context, "Inserted diet plan: " + planName, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to insert diet plan: " + planName, Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, "Error inserting diet plan: " + planName, Toast.LENGTH_LONG).show();
            }
        }
    }
}
