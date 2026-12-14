package com.miashs.fluentlyenglish;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.PasswordUtils;
import com.miashs.fluentlyenglish.utils.ValidationUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail, etNewPassword, etConfirmPassword;
    private TextView tvMessage;
    private Button btnVerifyEmail, btnResetPassword;
    private LinearLayout layoutReset;

    private AppDatabase database;
    private Learner currentLearner;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        tvMessage = findViewById(R.id.tvMessage);
        btnVerifyEmail = findViewById(R.id.btnVerifyEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        layoutReset = findViewById(R.id.layoutReset);

        layoutReset.setVisibility(LinearLayout.GONE);

        database = AppDatabase.getDatabase(getApplicationContext());

        btnVerifyEmail.setOnClickListener(v -> verifyEmail());
        btnResetPassword.setOnClickListener(v -> resetPassword());
    }

    private void verifyEmail() {
        String email = etEmail.getText().toString().trim().toLowerCase();

        if (ValidationUtils.isEmpty(email)) {
            showMessage("Please enter your email.");
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            showMessage("Please enter a valid email address.");
            return;
        }

        btnVerifyEmail.setEnabled(false);
        showMessage("Verifying...");

        executor.execute(() -> {
            try {
                Learner learner = database.learnerDao().getLearnerByEmail(email);
                runOnUiThread(() -> {
                    btnVerifyEmail.setEnabled(true);
                    if (learner == null) {
                        showMessage("No account found with this email.");
                    } else {
                        currentLearner = learner;
                        layoutReset.setVisibility(LinearLayout.VISIBLE);
                        etEmail.setEnabled(false);
                        btnVerifyEmail.setEnabled(false);
                        showMessage("Email verified. Enter a new password.");
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnVerifyEmail.setEnabled(true);
                    showMessage("Something went wrong. Try again.");
                });
            }
        });
    }

    private void resetPassword() {
        String pwd = etNewPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (ValidationUtils.isEmpty(pwd) || ValidationUtils.isEmpty(confirm)) {
            showMessage("Please fill both password fields.");
            return;
        }
        if (!ValidationUtils.isStrongPassword(pwd)) {
            showMessage("Password must be at least 8 chars, with upper, lower, digit.");
            return;
        }
        if (!pwd.equals(confirm)) {
            showMessage("Passwords do not match.");
            return;
        }

        btnResetPassword.setEnabled(false);
        showMessage("Resetting password...");

        executor.execute(() -> {
            try {
                String salt = PasswordUtils.generateSalt();
                String hash = PasswordUtils.hashPassword(pwd, salt);
                database.learnerDao().updatePassword(currentLearner.getId(), hash, salt);

                runOnUiThread(() -> {
                    btnResetPassword.setEnabled(true);
                    showMessage("Password reset successfully! You can now login.");
                    etNewPassword.postDelayed(this::finish, 1500);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnResetPassword.setEnabled(true);
                    showMessage("Reset failed. Please try again.");
                });
            }
        });
    }

    private void showMessage(String msg) {
        tvMessage.setText(msg);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
