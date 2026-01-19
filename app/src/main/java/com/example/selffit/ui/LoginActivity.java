package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.User;
import com.example.selffit.handler.DbHandler;

public class LoginActivity extends AppCompatActivity {
    LinearLayout btnLoginLayout, btnRegisterLayout; // Changed variable names
    EditText email, password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        email = findViewById(R.id.emailEditText);
        password = findViewById(R.id.passwordEditText);
        btnLoginLayout = findViewById(R.id.btnLoginLayout); // Updated ID
        btnRegisterLayout = findViewById(R.id.btnRegisterLayout); // Updated ID

        DbHandler dbh = new DbHandler(this);

        btnLoginLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String emailValue = email.getText().toString().trim();
                String passwordValue = password.getText().toString().trim();

                User user = dbh.loginUser(LoginActivity.this, emailValue, passwordValue);
                if (user != null) {
                    String username = user.getName();
                    int userId = user.getUserId();
                    String weight = user.getWeight();
                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    intent.putExtra("USERNAME_KEY", username);
                    intent.putExtra("USER_ID", userId);
                    intent.putExtra("WEIGHT", weight);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnRegisterLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}