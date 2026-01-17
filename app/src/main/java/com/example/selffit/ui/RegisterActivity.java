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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {

    MaterialButton register;
    TextInputEditText name, email, password, age, weight;
    Spinner goalSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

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
                String nameValue = name.getText().toString().trim();
                String emailValue = email.getText().toString().trim();
                String passwordValue = password.getText().toString().trim();
                String ageValue = age.getText().toString().trim();
                String weightValue = weight.getText().toString().trim();
                String goalValue = goalSpinner.getSelectedItem().toString();

                User user = new User(
                        nameValue,
                        emailValue,
                        passwordValue,
                        Integer.parseInt(ageValue),
                        weightValue,
                        goalValue
                );

                DbHandler dbh = new DbHandler(RegisterActivity.this);

                boolean isInserted = dbh.addUser(RegisterActivity.this, user);

                if (isInserted) {
                    // Go to login only if registration succeeded
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

    }
}
