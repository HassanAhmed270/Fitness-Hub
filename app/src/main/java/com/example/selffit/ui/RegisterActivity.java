package com.example.selffit.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.selffit.R;

public class RegisterActivity extends AppCompatActivity {

    LinearLayout register;
    EditText email, password, age, weight;
    Spinner goalSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        // Bind views
        email = findViewById(R.id.emailEditText);
        password = findViewById(R.id.passwordEditText);
        age = findViewById(R.id.ageEditText);
        weight = findViewById(R.id.weightEditText);
        goalSpinner = findViewById(R.id.goalSpinner);
        register = findViewById(R.id.btnRegister);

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
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Get values from XML
                String emailValue = email.getText().toString().trim();
                String passwordValue = password.getText().toString().trim();
                String ageValue = age.getText().toString().trim();
                String weightValue = weight.getText().toString().trim();
                String goalValue = goalSpinner.getSelectedItem().toString();

                // Intent
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);

                intent.putExtra("EMAIL", emailValue);
                intent.putExtra("PASSWORD", passwordValue);
                intent.putExtra("AGE", ageValue);
                intent.putExtra("WEIGHT", weightValue);
                intent.putExtra("GOAL", goalValue);

                startActivity(intent);
            }
        });
    }
}
