package com.miashs.fluentlyenglish;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.miashs.fluentlyenglish.database.AppDatabase;
import com.miashs.fluentlyenglish.models.Learner;
import com.miashs.fluentlyenglish.utils.PasswordUtils;
import com.miashs.fluentlyenglish.utils.ValidationUtils;

import java.security.SecureRandom;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

public class ForgotPasswordActivity extends AppCompatActivity {

    private static final String TAG = "ForgotPassword";
    private static final long OTP_VALIDITY_MS = 5 * 60 * 1000L;
    private static final int MAX_OTP_ATTEMPTS = 3;

    // Views
    private TextInputLayout tilEmail, tilOtp, tilNewPassword, tilConfirmPassword;
    private EditText etEmail, etOtp, etNewPassword, etConfirmPassword;
    private TextView tvMessage, tvOtpDemo;
    private Button btnSendCode, btnVerifyOtp, btnResetPassword, btnChangeEmail;
    private LinearLayout layoutOtp, layoutReset;

    // State
    private AppDatabase database;
    private Learner currentLearner;
    private String generatedOtp;
    private long otpGeneratedAt;
    private int otpAttempts = 0;
    private boolean emailVerified = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean isSubmitting = new AtomicBoolean(false);
    private volatile boolean isDestroyedFlag = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Bind views
        tilEmail = findViewById(R.id.tilEmail);
        tilOtp = findViewById(R.id.tilOtp);
        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etEmail = findViewById(R.id.etEmail);
        etOtp = findViewById(R.id.etOtp);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        tvMessage = findViewById(R.id.tvMessage);
        tvOtpDemo = findViewById(R.id.tvOtpDemo);

        btnSendCode = findViewById(R.id.btnSendCode);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        btnChangeEmail = findViewById(R.id.btnChangeEmail);

        layoutOtp = findViewById(R.id.layoutOtp);
        layoutReset = findViewById(R.id.layoutReset);

        database = AppDatabase.getDatabase(getApplicationContext());

        layoutOtp.setVisibility(LinearLayout.GONE);
        layoutReset.setVisibility(LinearLayout.GONE);

        etEmail.addTextChangedListener(clearError(tilEmail));
        etOtp.addTextChangedListener(clearError(tilOtp));
        etNewPassword.addTextChangedListener(clearError(tilNewPassword));
        etConfirmPassword.addTextChangedListener(clearError(tilConfirmPassword));

        btnSendCode.setOnClickListener(v -> sendCode());
        btnVerifyOtp.setOnClickListener(v -> verifyOtp());
        btnResetPassword.setOnClickListener(v -> resetPassword());
        btnChangeEmail.setOnClickListener(v -> resetToEmailStep());
        findViewById(R.id.btnBackToLogin).setOnClickListener(v -> finish());
    }

    private void sendCode() {
        tilEmail.setError(null);
        showMessage("");

        String email = ValidationUtils.normalizeEmail(etEmail.getText().toString());

        if (ValidationUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address");
            return;
        }

        if (!isSubmitting.compareAndSet(false, true)) return;
        btnSendCode.setEnabled(false);
        showMessage("Checking account...");

        try {
            executor.execute(() -> {
                Learner learner = null;
                boolean technicalError = false;

                try {
                    learner = database.learnerDao().getLearnerByEmail(email);
                } catch (Exception e) {
                    Log.e(TAG, "Error querying account", e);
                    technicalError = true;
                }

                final Learner found = learner;
                final boolean techErr = technicalError;

                runOnUiThread(() -> {
                    isSubmitting.set(false);
                    if (isFinishing() || isDestroyed() || isDestroyedFlag) return;
                    btnSendCode.setEnabled(true);

                    if (techErr) {
                        showMessage("Unable to process right now. Please try again.");
                        return;
                    }

                    if (found == null) {
                        showMessage("If an account matches this email, a code will be shown.");
                        return;
                    }

                    currentLearner = found;
                    generatedOtp = generateOtp();
                    otpGeneratedAt = System.currentTimeMillis();
                    otpAttempts = 0;
                    emailVerified = false;

                    showMessage("If an account matches this email, a code will be shown.");
                    tvOtpDemo.setVisibility(TextView.VISIBLE);
                    tvOtpDemo.setText("Demo mode: In the official release, this code would be sent to your email.\nYour code: " + generatedOtp);
                    tvOtpDemo.postDelayed(() -> tvOtpDemo.setVisibility(TextView.GONE), 15000);

                    layoutOtp.setVisibility(LinearLayout.VISIBLE);
                    etEmail.setEnabled(false);
                    btnSendCode.setEnabled(false);
                    etOtp.requestFocus();
                });
            });
        } catch (RejectedExecutionException e) {
            isSubmitting.set(false);
            btnSendCode.setEnabled(true);
            showMessage("Unable to process right now. Please try again.");
        }
    }

    private void verifyOtp() {
        tilOtp.setError(null);
        showMessage("");

        String entered = etOtp.getText().toString().trim();

        if (ValidationUtils.isEmpty(entered)) {
            tilOtp.setError("Code is required");
            return;
        }

        if (System.currentTimeMillis() - otpGeneratedAt > OTP_VALIDITY_MS) {
            showMessage("Code expired. Please request a new one.");
            resetToEmailStep();
            return;
        }

        if (otpAttempts >= MAX_OTP_ATTEMPTS) {
            showMessage("Too many attempts. Please start over.");
            resetToEmailStep();
            return;
        }

        if (!entered.equals(generatedOtp)) {
            otpAttempts++;
            int remaining = MAX_OTP_ATTEMPTS - otpAttempts;
            tilOtp.setError("Incorrect code");
            if (remaining > 0) {
                showMessage("Incorrect code. " + remaining + " attempts left.");
            } else {
                showMessage("Too many attempts. Please start over.");
                resetToEmailStep();
            }
            return;
        }

        emailVerified = true;
        layoutReset.setVisibility(LinearLayout.VISIBLE);
        layoutOtp.setVisibility(LinearLayout.GONE);
        showMessage("Code verified. Please set your new password.");
        etNewPassword.requestFocus();
    }

    private void resetPassword() {
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);
        showMessage("");

        if (currentLearner == null || !emailVerified) {
            showMessage("Verification expired. Please start over.");
            resetToEmailStep();
            return;
        }

        String pwd = etNewPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (ValidationUtils.isEmpty(pwd)) {
            tilNewPassword.setError("Password is required");
            return;
        }
        if (!ValidationUtils.isStrongPassword(pwd)) {
            tilNewPassword.setError("At least 8 chars, with upper, lower and digit");
            return;
        }
        if (!pwd.equals(confirm)) {
            tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (!isSubmitting.compareAndSet(false, true)) return;
        btnResetPassword.setEnabled(false);
        showMessage("Resetting password...");

        try {
            executor.execute(() -> {
                int rows = 0;
                boolean technicalError = false;

                try {
                    String salt = PasswordUtils.generateSalt();
                    String hash = PasswordUtils.hashPassword(pwd, salt);
                    rows = database.learnerDao().updatePassword(currentLearner.getId(), hash, salt);
                } catch (Exception e) {
                    Log.e(TAG, "Error updating password", e);
                    technicalError = true;
                }

                final int finalRows = rows;
                final boolean techErr = technicalError;

                runOnUiThread(() -> {
                    isSubmitting.set(false);
                    if (isFinishing() || isDestroyed() || isDestroyedFlag) return;
                    btnResetPassword.setEnabled(true);

                    if (techErr) {
                        showMessage("Unable to reset right now. Please try again.");
                        return;
                    }

                    if (finalRows != 1) {
                        showMessage("Reset failed. Please try again.");
                        return;
                    }

                    showMessage("Password reset successfully! You can now sign in.");

                    etNewPassword.postDelayed(() -> {
                        if (!isFinishing() && !isDestroyed()) finish();
                    }, 1500);
                });
            });
        } catch (RejectedExecutionException e) {
            isSubmitting.set(false);
            btnResetPassword.setEnabled(true);
            showMessage("Unable to reset right now. Please try again.");
        }
    }

    private void resetToEmailStep() {
        layoutOtp.setVisibility(LinearLayout.GONE);
        layoutReset.setVisibility(LinearLayout.GONE);
        etEmail.setEnabled(true);
        btnSendCode.setEnabled(true);
        etOtp.setText("");
        etNewPassword.setText("");
        etConfirmPassword.setText("");
        generatedOtp = null;
        otpAttempts = 0;
        emailVerified = false;
        tvOtpDemo.setVisibility(TextView.GONE);
        tilOtp.setError(null);
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);
        etEmail.requestFocus();
    }

    // Utilities
    private String generateOtp() {
        SecureRandom r = new SecureRandom();
        int code = 100000 + r.nextInt(900000);
        return String.valueOf(code);
    }

    private void showMessage(String msg) {
        if (msg == null || msg.isEmpty()) {
            tvMessage.setVisibility(TextView.GONE);
        } else {
            tvMessage.setText(msg);
            tvMessage.setVisibility(TextView.VISIBLE);
        }
    }

    private TextWatcher clearError(TextInputLayout til) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { til.setError(null); }
        };
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isDestroyedFlag = true;
        executor.shutdownNow();
        generatedOtp = null;
    }
}