package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.PasswordUtils;
import com.miashs.fluentlyenglish.utils.ValidationUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterAccountActivity extends AppCompatActivity {

    private EditText etName, etAge, etEmail, etPassword, etConfirmPassword;
    private Spinner spLevel;
    private TextView tvRegisterMessage;
    private Button btnRegister;

    private AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_account);

        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        spLevel = findViewById(R.id.spLevel);
        tvRegisterMessage = findViewById(R.id.tvRegisterMessage);
        btnRegister = findViewById(R.id.btnRegister);

        database = AppDatabase.getDatabase(getApplicationContext());

        btnRegister.setOnClickListener(v -> registerLearner());
    }

    private void registerLearner() {
        String name = etName.getText().toString().trim();
        String ageText = etAge.getText().toString().trim();
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        // check empty fields
        if (ValidationUtils.isEmpty(name) || ValidationUtils.isEmpty(ageText)
                || ValidationUtils.isEmpty(email) || ValidationUtils.isEmpty(password)) {
            showMessage("Please complete all fields.");
            return;
        }

        // check your english level
        if (spLevel.getSelectedItemPosition() == 0) {
            showMessage("Please select your English level.");
            return;
        }

        // check email
        if (!ValidationUtils.isValidEmail(email)) {
            showMessage("Please enter a valid email address.");
            return;
        }

        // check age
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            showMessage("Please enter a valid age.");
            return;
        }
        if (!ValidationUtils.isValidAge(age)) {
            showMessage("Please enter an age between 5 and 120.");
            return;
        }

        //validate the strong of the password
        if (!ValidationUtils.isStrongPassword(password)) {
            showMessage("Password must be at least 8 characters and include uppercase, lowercase and a digit.");
            return;
        }


        if (!password.equals(confirm)) {
            showMessage("Passwords do not match.");
            return;
        }

        String level = spLevel.getSelectedItem().toString();


        btnRegister.setEnabled(false);
        showMessage("Creating your account...");


        executor.execute(() -> {
            try {
                String salt = PasswordUtils.generateSalt();
                String hash = PasswordUtils.hashPassword(password, salt);

                Learner learner = new Learner(name, age, level, email, hash, salt);
                long result = database.learnerDao().insertLearner(learner);

                runOnUiThread(() -> {
                    btnRegister.setEnabled(true);
                    if (result == -1) {
                        showMessage("This email is already registered.");
                    } else {
                        showMessage("Account created successfully!");
                        // switch to the login paga
                        etName.postDelayed(() -> {
                            startActivity(new Intent(RegisterAccountActivity.this, LoginActivity.class));
                            finish();
                        }, 1500);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnRegister.setEnabled(true);
                    showMessage("Registration failed. Please try again.");
                });
            }
        });
    }

    private void showMessage(String message) {
        tvRegisterMessage.setText(message);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}