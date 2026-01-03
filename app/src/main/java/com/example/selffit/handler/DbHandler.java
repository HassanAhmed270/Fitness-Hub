package com.example.selffit.handler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.selffit.data.User;
import com.example.selffit.data.UserProgress;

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
                "Weight REAL, " +
                "BmiIndex TEXT" +
                ")";
        db.execSQL(createProgressTable);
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
    public boolean addUser(Context context,User usr) {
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
                double weight = cursor.getDouble(cursor.getColumnIndexOrThrow("Weight"));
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
}
