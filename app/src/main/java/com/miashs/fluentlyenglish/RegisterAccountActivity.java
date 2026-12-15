package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputLayout;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.PasswordUtils;
import com.miashs.fluentlyenglish.utils.SessionManager;
import com.miashs.fluentlyenglish.utils.ValidationUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class RegisterAccountActivity extends AppCompatActivity {

    private EditText etName, etAge, etEmail, etPassword, etConfirmPassword;
    private TextInputLayout tilName, tilAge, tilEmail, tilPassword, tilConfirmPassword;
    private Spinner spLevel;
    private TextView tvRegisterMessage, tvPasswordStrength, tvPasswordHint;

    private Button btnRegister;
    private TextView btnGoToLogin;
    private AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean isSubmitting = new AtomicBoolean(false);
    private volatile boolean isDestroyedFlag = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_account);

        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        tilName = findViewById(R.id.tilName);
        tilAge = findViewById(R.id.tilAge);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        spLevel = findViewById(R.id.spLevel);
        tvRegisterMessage = findViewById(R.id.tvRegisterMessage);
        tvPasswordStrength = findViewById(R.id.tvPasswordStrength);
        tvPasswordHint = findViewById(R.id.tvPasswordHint);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);

        database = AppDatabase.getDatabase(getApplicationContext());

        tvPasswordHint.setText("At least 8 characters • uppercase • lowercase • digit");

        etPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                updatePasswordStrength(s.toString());
                tilPassword.setError(null);
            }
        });

        etConfirmPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tilConfirmPassword.setError(null);
            }
        });

        etEmail.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tilEmail.setError(null);
            }
        });

        etName.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                tilName.setError(null);
            }
        });

        btnRegister.setOnClickListener(v -> registerLearner());

        btnGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void updatePasswordStrength(String pwd) {
        int score = ValidationUtils.passwordScore(pwd);
        String[] labels = {"Too short", "Weak", "Good", "Strong"};
        int[] colors = {
                ContextCompat.getColor(this, R.color.strength_weak),
                ContextCompat.getColor(this, R.color.strength_weak),
                ContextCompat.getColor(this, R.color.strength_medium),
                ContextCompat.getColor(this, R.color.strength_strong)
        };

        if (pwd.isEmpty()) {
            tvPasswordStrength.setText("");
            return;
        }

        tvPasswordStrength.setText(labels[score]);
        tvPasswordStrength.setTextColor(colors[score]);

        if (score == 2) {
            tvPasswordHint.setText("Strong password. Add a symbol for the best score.");
        } else if (score == 3) {
            tvPasswordHint.setText("Excellent password!");
        } else {
            tvPasswordHint.setText("At least 8 characters • uppercase • lowercase • digit");
        }
    }

    private void registerLearner() {
        tilName.setError(null);
        tilAge.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        tvRegisterMessage.setText("");

        String name = etName.getText().toString().trim();
        String ageText = etAge.getText().toString().trim();
        String emailRaw = etEmail.getText().toString();
        String email = ValidationUtils.normalizeEmail(emailRaw);
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        boolean hasEmpty = false;
        if (ValidationUtils.isEmpty(name)) { tilName.setError("Name is required"); hasEmpty = true; }
        if (ValidationUtils.isEmpty(ageText)) { tilAge.setError("Age is required"); hasEmpty = true; }
        if (ValidationUtils.isEmpty(email)) { tilEmail.setError("Email is required"); hasEmpty = true; }
        if (ValidationUtils.isEmpty(password)) { tilPassword.setError("Password is required"); hasEmpty = true; }
        if (ValidationUtils.isEmpty(confirm)) { tilConfirmPassword.setError("Confirm your password"); hasEmpty = true; }
        if (hasEmpty) {
            showMessage("Please complete all fields.");
            return;
        }

        if (spLevel.getSelectedItemPosition() == 0) {
            showMessage("Please select your English level.");
            return;
        }

        if (!ValidationUtils.isValidName(name)) {
            tilName.setError("Enter a valid name (2–40 letters)");
            showMessage("Please enter a valid name.");
            etName.requestFocus();
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address");
            showMessage("Please enter a valid email address.");
            etEmail.requestFocus();
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            tilAge.setError("Enter a valid number");
            showMessage("Please enter a valid age.");
            etAge.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidAge(age)) {
            tilAge.setError("Age must be between 5 and 120");
            showMessage("Please enter an age between 5 and 120.");
            etAge.requestFocus();
            return;
        }

        if (!ValidationUtils.isStrongPassword(password)) {
            tilPassword.setError("At least 8 chars, with upper, lower and digit");
            showMessage("Password does not meet the requirements.");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            tilConfirmPassword.setError("Passwords do not match");
            showMessage("Passwords do not match.");
            etConfirmPassword.requestFocus();
            return;
        }

        if (!isSubmitting.compareAndSet(false, true)) {
            return;
        }

        String level = spLevel.getSelectedItem().toString();
        btnRegister.setEnabled(false);
        showMessage("Creating your account...");

        try {
            executor.execute(() -> {
                long result;
                try {
                    String salt = PasswordUtils.generateSalt();
                    String hash = PasswordUtils.hashPassword(password, salt);

                    Learner learner = new Learner(name, age, level, email, hash, salt);
                    result = database.learnerDao().insertLearner(learner);
                } catch (Exception e) {
                    result = -2;
                }

                final long finalResult = result;
                runOnUiThread(() -> {
                    isSubmitting.set(false);
                    if (isFinishing() || isDestroyed() || isDestroyedFlag) {
                        return;
                    }
                    btnRegister.setEnabled(true);

                    if (finalResult == -1) {
                        tilEmail.setError("This email is already registered");
                        showMessage("This email is already registered.");
                    } else if (finalResult == -2) {
                        showMessage("Registration failed. Please try again.");
                    } else {
                        showMessage("Account created successfully!");

                        // finalResult هو learnerId (rowId)
                        SessionManager session = new SessionManager(RegisterAccountActivity.this);
                        session.saveSession((int) finalResult);

                        Intent intent = new Intent(RegisterAccountActivity.this, DashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                });
            });
        } catch (java.util.concurrent.RejectedExecutionException e) {
            isSubmitting.set(false);
            if (!isFinishing() && !isDestroyed()) {
                btnRegister.setEnabled(true);
                showMessage("Registration cancelled. Please try again.");
            }
        }
    }

    private void showMessage(String message) {
        tvRegisterMessage.setText(message);
        tvRegisterMessage.setVisibility(
                message == null || message.isEmpty() ? TextView.GONE : TextView.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isDestroyedFlag = true;
        executor.shutdownNow();
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}