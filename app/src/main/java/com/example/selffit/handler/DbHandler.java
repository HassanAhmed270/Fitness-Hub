package com.example.selffit.handler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.selffit.data.User;

public class DbHandler extends SQLiteOpenHelper {

    public DbHandler(@Nullable Context context) {
        super(context, "selffit_db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String table = "CREATE TABLE appuser (" +
                "Sno INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Name TEXT, " +
                "Email TEXT UNIQUE, " +
                "Password TEXT, " +
                "Age INTEGER, " +
                "Weight REAL, " +
                "Goal TEXT" +
                ")";
        db.execSQL(table);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS appuser");
        onCreate(db);
    }

    public void addUser(Context context ,User usr) {
        SQLiteDatabase sqdb = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("Name", usr.getName());
        values.put("Email", usr.getEmail());
        values.put("Password", usr.getPassword());
        values.put("Age", usr.getAge());
        values.put("Weight", usr.getWeight());
        values.put("Goal", usr.getGoal());

        try {
            long rowId = sqdb.insertOrThrow("appuser", null, values);
            Log.d("mytag", "Inserted row id: " + rowId);
        } catch (Exception e) {
            Log.d("mytag", "Insert failed: " + e.getMessage());
        }
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase sqdb = this.getReadableDatabase();

        Cursor cursor = sqdb.query(
                "appuser",
                new String[]{"Sno", "Name", "Email", "Age", "Weight", "Goal"},
                "Email=? AND Password=?",
                new String[]{email, password},
                null, null, null
        );

        User user = null;

        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    null,
                    cursor.getInt(3),
                    cursor.getDouble(4),
                    cursor.getString(5)
            );
            cursor.close();
        }
        return user;
    }
}
