package com.example.selffit.data;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.selffit.handler.DbHandler;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class Diet implements DisplayItem {

    private String name;        // Name of the diet item
    private String description; // Could be ingredients or portion info

    // Constructor
    public Diet(String name, String description) {
        this.name = name;
        this.description = description;
    }

    @Override
    public String getTitle() {
        return name;
    }

    @Override
    public String getSubtitle() {
        return description;
    }

    // --- Static fallback list if DB is empty ---
//    public static Diet[] dietList = {
//            new Diet("breakfast", "oats, eggs, banana"),
//            new Diet("lunch", "grilled chicken, rice, salad"),
//            new Diet("dinner", "fish, vegetables"),
//            new Diet("snacks", "nuts, fruits")
//    };

    /**
     * Fetch diets for a given plan from the DB
     * Falls back to hardcoded list if nothing found
     */
    public static ArrayList<Diet> getDietList(Context context, String planName, int day) {
        ArrayList<Diet> dietItems = new ArrayList<>();
        DbHandler db = new DbHandler(context);
        SQLiteDatabase sqdb = db.getReadableDatabase();
        String dayKey = "Day" + day;

        String query = "SELECT DietsPerDay FROM diet_plans WHERE PlanName = ?";
        Cursor cursor = sqdb.rawQuery(query, new String[]{planName});

        if (cursor.moveToFirst()) {
            try {
                String jsonString = cursor.getString(0);
                JSONObject jsonObject = new JSONObject(jsonString);

                if (jsonObject.has(dayKey)) {
                    String dayPlan = jsonObject.getString(dayKey);
                    // dayPlan format: "Breakfast:Oats,Boiled Eggs|Lunch:Grilled Chicken,Brown Rice|..."

                    String[] meals = dayPlan.split("\\|");

                    for (String meal : meals) {
                        String[] mealParts = meal.split(":");
                        if (mealParts.length == 2) {
                            String mealName = mealParts[0].trim(); // Breakfast, Lunch, Dinner
                            String items = mealParts[1].trim();

                            String[] foodItems = items.split(",");
                            for (String food : foodItems) {
                                food = food.trim();

                                // Fetch from diets table
                                Cursor dietCursor = sqdb.rawQuery(
                                        "SELECT dietName, dietQuantity, calories FROM diets WHERE dietName = ?",
                                        new String[]{food}
                                );

                                if (dietCursor.moveToFirst()) {
                                    String name = dietCursor.getString(0);
                                    String quantity = dietCursor.getString(1);
                                    double calories = dietCursor.getDouble(2);
                                    String desc = quantity + " | " + calories + " cal";
                                    dietItems.add(new Diet(name, desc));
                                }
                                dietCursor.close();
                            }
                        }
                    }
                }
            } catch (JSONException e) {
                Log.e(TAG, "Error parsing diet plan JSON", e);
            }
        }
        cursor.close();
        return dietItems;

    }
}
