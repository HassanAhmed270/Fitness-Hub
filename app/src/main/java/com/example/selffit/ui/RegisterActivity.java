package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;
import com.example.selffit.data.User;
import com.example.selffit.handler.DbHandler;
import com.example.selffit.handler.EmailException;
import com.example.selffit.handler.EmailValidator;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    LinearLayout registerLayout;
    TextInputEditText name, email, password, age, weight;
    Spinner goalSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        // Bind views
        name = findViewById(R.id.nameEditText);
        email = findViewById(R.id.emailEditText);
        password = findViewById(R.id.passwordEditText);
        age = findViewById(R.id.ageEditText);
        weight = findViewById(R.id.weightEditText);
        goalSpinner = findViewById(R.id.goalSpinner);
        registerLayout = findViewById(R.id.btnRegisterLayout);

        // Spinner adapter
        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.fitness_goals,
                        android.R.layout.simple_spinner_item
                );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        goalSpinner.setAdapter(adapter);

        // Register click
        registerLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // Get values from inputs
                    String nameValue = name.getText().toString().trim();
                    String emailValue = email.getText().toString().trim();
                    String passwordValue = password.getText().toString().trim();
                    String ageValue = age.getText().toString().trim();
                    String weightValue = weight.getText().toString().trim();
                    String goalValue = goalSpinner.getSelectedItem().toString();

                    // Basic validation - check empty fields
                    if (nameValue.isEmpty() || emailValue.isEmpty() || passwordValue.isEmpty() ||
                            ageValue.isEmpty() || weightValue.isEmpty()) {
                        Toast.makeText(RegisterActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Validate email format using custom EmailException
                    try {
                        EmailValidator.validateEmail(emailValue);
                    } catch (EmailException e) {
                        // Show the exception message to user
                        Toast.makeText(RegisterActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Validate and parse age
                    int ageInt;
                    try {
                        ageInt = Integer.parseInt(ageValue);
                        if (ageInt < 10 || ageInt > 100) {
                            Toast.makeText(RegisterActivity.this, "Age must be between 10 and 100 years", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(RegisterActivity.this, "Please enter a valid age number", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Validate and parse weight
                    double weightDouble;
                    try {
                        weightDouble = Double.parseDouble(weightValue);
                        if (weightDouble < 20 || weightDouble > 300) {
                            Toast.makeText(RegisterActivity.this, "Weight must be between 20 and 300 kg", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(RegisterActivity.this, "Please enter a valid weight number", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Validate password length
                    if (passwordValue.length() < 6) {
                        Toast.makeText(RegisterActivity.this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Create user object
                    User user = new User(
                            nameValue,
                            emailValue,
                            passwordValue,
                            ageInt,
                            String.valueOf(weightDouble),
                            goalValue
                    );

                    // Insert into database
                    DbHandler dbh = new DbHandler(RegisterActivity.this);
                    boolean isInserted = dbh.addUser(RegisterActivity.this, user);

                    if (isInserted) {
                        Toast.makeText(RegisterActivity.this, "Registration successful! Please login", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "Registration failed. Email may already exist.", Toast.LENGTH_SHORT).show();
                    }

                } catch (Exception e) {
                    Toast.makeText(RegisterActivity.this, "An error occurred: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }
        });
    }
}