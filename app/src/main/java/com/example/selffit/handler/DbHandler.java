package com.example.selffit.handler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.icu.util.Calendar;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.selffit.data.DietPlan;
import com.example.selffit.data.Exercise;
import com.example.selffit.data.User;
import com.example.selffit.data.UserProgress;
import com.example.selffit.data.WorkoutPlan;

public class DbHandler extends SQLiteOpenHelper {

    private static final String DB_NAME = "selffit_db";
    private static final int DB_VERSION = 1;
    private Context context;

    public DbHandler(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context; // store context for Toasts
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // User table with Age as INTEGER
        String createUserTable = "CREATE TABLE IF NOT EXISTS user (" +
                "Sno INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Name TEXT, " +
                "Email TEXT UNIQUE, " +
                "Password TEXT, " +
                "Age INTEGER, " +
                "Weight REAL, " +
                "Goal TEXT" +
                ")";
        db.execSQL(createUserTable);

        // User progress table
        String createProgressTable = "CREATE TABLE IF NOT EXISTS user_progress (" +
                "ProgressId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "UserId INTEGER, " +
                "Day TEXT, " +
                "ProgressPercentage INTEGER, " +
                "CaloriesBurnedThisDay INTEGER, " +
                "CaloriesBurnedPerMonth INTEGER, " +
                "Weight TEXT, " +
                "BmiIndex TEXT" +
                ")";
        db.execSQL(createProgressTable);

        String createWorkoutPlanTable = "CREATE TABLE IF NOT EXISTS workout_plans (" +
                "PlanId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "PlanName TEXT, " +
                "ExercisesPerDay TEXT" +     // JSON string {"Day1":"ex1,ex2","Day2":"ex3,ex4"}
                ")";
        db.execSQL(createWorkoutPlanTable);


        // User progress table
        String createExerciseTable = "CREATE TABLE IF NOT EXISTS exercises (" +
                "exerciseId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "exerciseName TEXT," +
                "reps INTEGER , " +
                "caloriesBurned REAL" +
                ")";
        db.execSQL(createExerciseTable);

        // Diet plans table (similar to workout_plans)
        String createDietPlanTable = "CREATE TABLE IF NOT EXISTS diet_plans (" +
                "PlanId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "PlanName TEXT, " +
                "DietsPerDay TEXT" +   // JSON string {"Day1":"meal1,meal4","Day2":"meal2,meal5"}
                ")";
        db.execSQL(createDietPlanTable);

        // Diet table (similar to exercises)
        String createDietTable = "CREATE TABLE IF NOT EXISTS diets (" +
                "dietId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "dietName TEXT, " +
                "dietQuantity TEXT, " +
                "calories REAL" +
                ")";
        db.execSQL(createDietTable);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE user ADD COLUMN Goal TEXT");
            } catch (Exception e) {
                Log.d("DbHandler", "Goal column may already exist: " + e.getMessage());
            }
        }
    }

    // ------------------- User methods -------------------
    public boolean addUser(Context context, User usr) {
        SQLiteDatabase sqdb = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("Name", usr.getName());
        values.put("Email", usr.getEmail());
        values.put("Password", usr.getPassword());
        values.put("Age", usr.getAge()); // INTEGER
        values.put("Weight", usr.getWeight());
        values.put("Goal", usr.getGoal());

        try {
            long rowId = sqdb.insertOrThrow("user", null, values);
            Toast.makeText(context, "Registered successfully!", Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Inserted user row id: " + rowId);
            return true;
        } catch (Exception e) {
            Toast.makeText(context, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "User insert failed: " + e.getMessage());
            return false;
        }
    }


    public User loginUser(Context context, String email, String password) {
        SQLiteDatabase sqdb = this.getReadableDatabase();

        Cursor cursor = null;
        User user = null;

        try {
            cursor = sqdb.query(
                    "user",
                    new String[]{"Sno", "Name", "Email", "Password", "Age", "Weight", "Goal"},
                    "Email=? AND Password=?",
                    new String[]{email, password},
                    null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("Sno"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("Name"));
                String emailDb = cursor.getString(cursor.getColumnIndexOrThrow("Email"));
                String pwd = cursor.getString(cursor.getColumnIndexOrThrow("Password"));
                int age = cursor.getInt(cursor.getColumnIndexOrThrow("Age"));
                String weight = cursor.getString(cursor.getColumnIndexOrThrow("Weight"));
                String goal = cursor.getString(cursor.getColumnIndexOrThrow("Goal"));

                user = new User(id, name, emailDb, pwd, age, weight, goal);

                Toast.makeText(context, "Login successful for " + name, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(context, "Login error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("DbHandler", "Login error: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
        }

        return user;
    }

    // ------------------- User Progress methods -------------------
    public void insertUserProgress(UserProgress progress) {
        SQLiteDatabase sqdb = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("UserId", progress.getUserId());
        values.put("Day", progress.getDay());
        values.put("ProgressPercentage", progress.getProgressPercentage());
        values.put("CaloriesBurnedThisDay", progress.getCaloriesBurnedThisDay());
        values.put("CaloriesBurnedPerMonth", progress.getCaloriesBurnedPerMonth());
        values.put("Weight", progress.getWeight());
        values.put("BmiIndex", progress.getBmiIndex());

        try {
            long rowId = sqdb.insertOrThrow("user_progress", null, values);
            Log.d("DbHandler", "Inserted progress row id: " + rowId);
        } catch (Exception e) {
            Log.d("DbHandler", "Progress insert failed: " + e.getMessage());
        }
    }


    // Optional: Fetch user progress
    public Cursor getUserProgress(int userId) {
        SQLiteDatabase sqdb = this.getReadableDatabase();
        return sqdb.query(
                "user_progress",
                null,
                "UserId=?",
                new String[]{String.valueOf(userId)},
                null, null, "Day ASC"
        );
    }

    // DbHandler.java
    public String getUserBmi(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String bmiRecord = null;

        Cursor cursor = db.rawQuery(
                "SELECT BmiIndex FROM user_progress WHERE UserId = ? ORDER BY Day DESC LIMIT 1",
                new String[]{String.valueOf(userId)}
        );

        if (cursor != null && cursor.moveToFirst()) {
            bmiRecord = cursor.getString(cursor.getColumnIndexOrThrow("BmiIndex"));
            cursor.close();
        }

        return bmiRecord; // can be null if no record exists
    }

    public int getUserCalories(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int caloriesMonth = 0;

        Cursor cursor = db.rawQuery(
                "SELECT CaloriesBurnedPerMonth FROM user_progress WHERE UserId = ? ORDER BY Day DESC LIMIT 1",
                new String[]{String.valueOf(userId)}
        );

        if (cursor != null && cursor.moveToFirst()) {
            caloriesMonth = cursor.getInt(cursor.getColumnIndexOrThrow("CaloriesBurnedPerMonth"));
            cursor.close();
        }
        return caloriesMonth; // can be null if no record exists
    }

    public String getUserWeight(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String weightRecord = null;
        Cursor cursor = db.rawQuery(
                "SELECT Weight FROM user_progress WHERE UserId = ? ORDER BY Day DESC LIMIT 1",
                new String[]{String.valueOf(userId)}
        );

        if (cursor != null && cursor.moveToFirst()) {
            weightRecord = cursor.getString(cursor.getColumnIndexOrThrow("Weight"));
            cursor.close();
        }

        return weightRecord; // can be null if no record exists
    }

    // DbHandler.java
    public void updateUserBmi(int userId, String newBmi) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1️⃣ Get current BMI string
        String bmiRecord = getUserBmi(userId);

        // 3️⃣ Set new BMI as last
        bmiRecord = String.valueOf(newBmi);

        // 5️⃣ Update database
        ContentValues cv = new ContentValues();
        cv.put("BmiIndex", bmiRecord);

        int rows = db.update("user_progress", cv, "UserId = ?", new String[]{String.valueOf(userId)});
        if (rows == 0) {
            // If no row exists, insert new
            cv.put("UserId", userId);
            db.insert("user_progress", null, cv);
        }
    }

    public void updateUserWeight(int userId, String newWeight) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1️⃣ Get current Weight Stataus string
        String weightRecord = getUserWeight(userId);

        // 3️⃣ Set new Weight Status as last
        weightRecord = String.valueOf(newWeight);

        // 5️⃣ Update database
        ContentValues cv = new ContentValues();
        cv.put("Weight", weightRecord);

        int rows = db.update("user_progress", cv, "UserId = ?", new String[]{String.valueOf(userId)});
        if (rows == 0) {
            // If no row exists, insert new
            cv.put("UserId", userId);
            db.insert("user_progress", null, cv);
        }
    }

    public void updateUserCalories(int userId, int calories) {

        SQLiteDatabase db = this.getWritableDatabase();

        int caloriesMonth = getUserCalories(userId);
        caloriesMonth = caloriesMonth + calories;

        ContentValues cv = new ContentValues();
        cv.put("CaloriesBurnedPerMonth", caloriesMonth);
        cv.put("CaloriesBurnedThisDay", calories);

        int rows = db.update(
                "user_progress",
                cv,
                "UserId = ?",
                new String[]{String.valueOf(userId)}
        );
        if (rows == 0) {
            // No row exists → insert new
            cv.put("UserId", userId);
            db.insert("user_progress", null, cv);
        }
    }


    //---------------EXERCISE CASE----------------
    public boolean insertExercise(Context context, Exercise exer) {
        SQLiteDatabase sqdb = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("exerciseName", exer.getName());
        values.put("reps", exer.getRepsPerSet());
        values.put("caloriesBurned", exer.getCalories()); //

        try {
            long rowId = sqdb.insertOrThrow("exercises", null, values);
            Toast.makeText(context, "Registered successfully!", Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Inserted user row id: " + rowId);
            return true;
        } catch (Exception e) {
            Toast.makeText(context, "Registration failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "User insert failed: " + e.getMessage());
            return false;
        }
    }

    public boolean insertWorkoutPlan(Context context, WorkoutPlan plan) {
        SQLiteDatabase sqdb = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Put plan name
        values.put("PlanName", plan.getPlanName());

        // Put JSON string for exercises per day
        // plan.getExercisesPerDay() should return something like:
        // {"Day1":"Pushup,Squat","Day2":"Pullup,Plank"}
        values.put("ExercisesPerDay", plan.getExercisesPerDay());

        try {
            long rowId = sqdb.insertOrThrow("workout_plans", null, values);
            Toast.makeText(context, "Plan inserted successfully!", Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Inserted plan row id: " + rowId);
            return true;
        } catch (Exception e) {
            Toast.makeText(context, "Insertion failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Plan insert failed: " + e.getMessage());
            return false;
        }
    }

    public boolean insertDiet(Context context, String dietName, String dietQuantity, double calories) {
        SQLiteDatabase sqdb = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("dietName", dietName);
        values.put("dietQuantity", dietQuantity);
        values.put("calories", calories);

        try {
            long rowId = sqdb.insertOrThrow("diets", null, values);
            Toast.makeText(context, "Diet inserted successfully!", Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Inserted diet row id: " + rowId);
            return true;
        } catch (Exception e) {
            Toast.makeText(context, "Diet insert failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Diet insert failed: " + e.getMessage());
            return false;
        }
    }
    public boolean insertDietPlan(Context context, DietPlan plan) {
        SQLiteDatabase sqdb = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        // Put plan name
        values.put("PlanName", plan.getPlanName());

        // Put JSON string for diets per day
        // plan.getDietsPerDay() should return something like:
        // {"Day1":"Eggs,Oats","Day2":"Chicken,Rice"}
        values.put("DietsPerDay", plan.getDietsPerDay());

        try {
            long rowId = sqdb.insertOrThrow("diet_plans", null, values);
            Toast.makeText(context, "Diet plan inserted successfully!", Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Inserted diet plan row id: " + rowId);
            return true;
        } catch (Exception e) {
            Toast.makeText(context, "Insertion failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            Log.d("DbHandler", "Diet plan insert failed: " + e.getMessage());
            return false;
        }
    }


}
