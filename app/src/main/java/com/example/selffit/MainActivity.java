package com.example.selffit;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.ui.LoginActivity;


public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Simulate loading / initialization
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isAppReady()) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // pr
            }
        }, 2000); // 2 seconds splash
    }
    private boolean isAppReady() {
        return true;
    }
}
