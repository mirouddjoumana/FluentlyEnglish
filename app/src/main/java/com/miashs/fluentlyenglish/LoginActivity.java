package com.miashs.fluentlyenglish;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.PasswordUtils;
import com.miashs.fluentlyenglish.utils.SessionManager;
import com.miashs.fluentlyenglish.utils.ValidationUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText etEmail, etPassword;
    private TextInputLayout tilEmail, tilPassword;
    private TextView tvLoginMessage;
    private Button btnLogin, btnGoToRegister, btnForgotPassword;

    private AppDatabase database;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean isSubmitting = new AtomicBoolean(false);
    private volatile boolean isDestroyedFlag = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        tvLoginMessage = findViewById(R.id.tvLoginMessage);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);

        database = AppDatabase.getDatabase(getApplicationContext());
        session = new SessionManager(this);

        etEmail.addTextChangedListener(new SimpleTextWatcher() {
            @Override public void afterTextChanged(Editable s) { tilEmail.setError(null); }
        });
        etPassword.addTextChangedListener(new SimpleTextWatcher() {
            @Override public void afterTextChanged(Editable s) { tilPassword.setError(null); }
        });

        btnLogin.setOnClickListener(v -> login());

        btnGoToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterAccountActivity.class));
        });

        btnForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPasswordActivity.class));
        });
    }

    private void login() {
        tilEmail.setError(null);
        tilPassword.setError(null);
        showMessage("");

        String email = ValidationUtils.normalizeEmail(etEmail.getText().toString());
        String password = etPassword.getText().toString();

        boolean hasEmpty = false;
        if (ValidationUtils.isEmpty(email)) { tilEmail.setError("Email is required"); hasEmpty = true; }
        if (ValidationUtils.isEmpty(password)) { tilPassword.setError("Password is required"); hasEmpty = true; }
        if (hasEmpty) { showMessage("Please complete all fields."); return; }

        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address");
            showMessage("Please enter a valid email address.");
            return;
        }

        if (!isSubmitting.compareAndSet(false, true)) return;

        btnLogin.setEnabled(false);
        showMessage("Signing in...");
        try {
            executor.execute(() -> {
                boolean success = false;
                boolean dbError = false;
                int learnerId = -1;

                try {
                    Learner learner = database.learnerDao().getLearnerByEmail(email);
                    if (learner != null) {
                        success = PasswordUtils.verifyPassword(
                                password,
                                learner.getPasswordHash(),
                                learner.getPasswordSalt());

                        if (success) learnerId = learner.getId();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Login error", e);
                    dbError = true;
                }

                final boolean ok = success;
                final boolean technicalError = dbError;
                final int id = learnerId;

                runOnUiThread(() -> {
                    isSubmitting.set(false);
                    if (isFinishing() || isDestroyed() || isDestroyedFlag) return;

                    btnLogin.setEnabled(true);

                    if (technicalError) {
                        showMessage("Unable to sign in right now. Please try again.");
                        return;
                    }

                    if (ok && id != -1) {
                        session.saveSession(id);
                        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        showMessage("Incorrect email or password");
                    }
                });
            });
        } catch (RejectedExecutionException e) {
            isSubmitting.set(false);
            if (!isFinishing() && !isDestroyed()) {
                btnLogin.setEnabled(true);
                showMessage("Unable to sign in right now. Please try again.");
            }
        }
    }

    private void showMessage(String message) {
        if (message == null || message.isEmpty()) {
            tvLoginMessage.setVisibility(TextView.GONE);
        } else {
            tvLoginMessage.setText(message);
            tvLoginMessage.setVisibility(TextView.VISIBLE);
        }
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