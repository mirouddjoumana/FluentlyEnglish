package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.PasswordUtils;
import com.miashs.fluentlyenglish.utils.SessionManager;
import com.miashs.fluentlyenglish.utils.ValidationUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private TextView tvLoginMessage;
    private Button btnLogin;
    private TextView btnGoToRegister, btnForgotPassword;

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvLoginMessage = findViewById(R.id.tvLoginMessage);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);

        database = AppDatabase.getDatabase(getApplicationContext());
        session = new SessionManager(this);

        btnLogin.setOnClickListener(v -> login());

        btnGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterAccountActivity.class));
        });

        btnForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPasswordActivity.class));
        });
    }

    private void login() {
        String email = etEmail.getText().toString().trim().toLowerCase();
        String password = etPassword.getText().toString();

        // verify empty
        if (ValidationUtils.isEmpty(email) || ValidationUtils.isEmpty(password)) {
            showMessage("Please complete all fields.");
            return;
        }

        // check the email
        if (!ValidationUtils.isValidEmail(email)) {
            showMessage("Please enter a valid email address.");
            return;
        }

        btnLogin.setEnabled(false);
        showMessage("Signing in...");

        executor.execute(() -> {
            try {
                Learner learner = database.learnerDao().getLearnerByEmail(email);
                boolean success = false;

                if (learner != null) {
                    String computed = PasswordUtils.hashPassword(
                            password, learner.getPasswordSalt());
                    success = computed.equals(learner.getPasswordHash());
                }

                final boolean ok = success;
                final Learner l = learner;

                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);

                    if (ok && l != null) {
                        // success if the password AND email correct
                        showMessage("Login successful!");
                        session.saveSession(l.getId());

                        // switch to dashboard
                        etEmail.postDelayed(() -> {
                            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        }, 800);
                    } else {

                        showMessage("Incorrect email or password");
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    showMessage("Login failed. Please try again.");
                });
            }
        });
    }

    private void showMessage(String message) {
        tvLoginMessage.setText(message);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}