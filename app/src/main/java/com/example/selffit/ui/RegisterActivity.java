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
import com.example.selffit.data.User;
import com.example.selffit.handler.DbHandler;

public class RegisterActivity extends AppCompatActivity {

    LinearLayout register;
    EditText name , email, password, age, weight;
    Spinner goalSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);
        //this.deleteDatabase("selffit_db");

        // Bind views
        name =findViewById(R.id.nameEditText);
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


        DbHandler dbh = new DbHandler(this);

// Insert employee with manual Sno



        // Register click
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get values from XML
                String nameValue = name.getText().toString().trim();
                String emailValue = email.getText().toString().trim();
                String passwordValue = password.getText().toString().trim();
                String ageValue = age.getText().toString().trim();
                String weightValue = weight.getText().toString().trim();
                String goalValue = goalSpinner.getSelectedItem().toString(); // Create a new User object with all required fields
                User user = new User(
                        nameValue,
                        emailValue,
                        passwordValue,
                        Integer.parseInt(ageValue),
                        (float) Double.parseDouble(weightValue),
                        goalValue
                );

                dbh.addUser(RegisterActivity.this,user);
                // Intent
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
            }
        });
    }
}
