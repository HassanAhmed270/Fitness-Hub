package com.example.selffit.handler;

import android.content.Context;
import android.util.Log;

import com.example.selffit.data.UserProgress;

import java.util.Calendar;

public class InsertionProgress {

    private DbHandler db;

    public InsertionProgress(Context context) {
        db = new DbHandler(context);
    }

    public void initProgressIfNotExists(int userId, String weight) {

        // 7-day history
        String weightRecord = weight + "," + weight + "," + weight + "," +
                weight + "," + weight + "," + weight + "," + weight;

        String bmiRecord = "0,0,0,0,0,0,0";

        UserProgress progress = new UserProgress(
                userId,
                getTodayDate(),
                0,
                0,
                0,
                weightRecord,
                bmiRecord
        );

        db.insertUserProgress(progress);
        Log.d("InsertionProgress", "Initial progress inserted");
    }

    private String getTodayDate() {
        int i = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        return String.valueOf(i);
    }
}
