package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.MainActivity;
import com.example.selffit.R;

public class LoginActivity extends AppCompatActivity {
    LinearLayout login;
    String username="Hassan";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login); // connects login.xml
        login=findViewById(R.id.btnLogin);
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent=new Intent(LoginActivity.this,DashboardActivity.class);
                intent.putExtra("USERNAME_KEY", username);
                startActivity(intent);
            }
        });
    }
}
