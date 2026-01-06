package com.example.selffit.data;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.selffit.handler.DbHandler;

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
    public static Diet[] dietList = {
            new Diet("breakfast", "oats, eggs, banana"),
            new Diet("lunch", "grilled chicken, rice, salad"),
            new Diet("dinner", "fish, vegetables"),
            new Diet("snacks", "nuts, fruits")
    };

    /**
     * Fetch diets for a given plan from the DB
     * Falls back to hardcoded list if nothing found
     */
    public static ArrayList<Diet> getDietList(Context context, String planName) {
        ArrayList<Diet> dietItems = new ArrayList<>();
        DbHandler db = new DbHandler(context);
        SQLiteDatabase sqdb = db.getReadableDatabase();

        try {
            // Step 1: Get comma-separated diet names from diet_plans table
            String query = "SELECT Diets FROM diet_plans WHERE PlanName = ?";
            Cursor cursor = sqdb.rawQuery(query, new String[]{planName});

            if (cursor.moveToFirst()) {
                String dietsStr = cursor.getString(0); // comma-separated diet names
                String[] dietsArray = dietsStr.split(",");

                // Step 2: For each diet name, fetch details from diets table
                for (String dietName : dietsArray) {
                    dietName = dietName.trim(); // remove extra spaces
                    String dietQuery = "SELECT dietName, dietQuantity, calories FROM diets WHERE dietName = ?";
                    Cursor dietCursor = sqdb.rawQuery(dietQuery, new String[]{dietName});

                    if (dietCursor.moveToFirst()) {
                        String name = dietCursor.getString(0);
                        String quantity = dietCursor.getString(1); // portion/quantity
                        double calories = dietCursor.getDouble(2);

                        String desc = quantity + " | " + calories + " cal";
                        dietItems.add(new Diet(name, desc));
                    }
                    dietCursor.close();
                }
            }

            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Fallback: if DB returns empty, use static list
        if (dietItems.isEmpty()) {
            for (Diet d : Diet.dietList) {
                dietItems.add(new Diet(d.getTitle(), d.getSubtitle()));
            }
        }

        return dietItems;
    }
}
