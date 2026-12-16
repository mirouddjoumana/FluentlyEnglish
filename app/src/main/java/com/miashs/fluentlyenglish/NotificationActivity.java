package com.miashs.fluentlyenglish;

import android.app.TimePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.miashs.fluentlyenglish.utils.NotificationHelper;

import java.util.Locale;

public class NotificationActivity extends AppCompatActivity {

    private MaterialSwitch switchReminder;
    private TextView tvTime;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        if (granted) {
                            NotificationHelper.setReminderEnabled(this, true);
                            NotificationHelper.applySavedSchedule(this);
                        } else {
                            switchReminder.setChecked(false);
                            NotificationHelper.setReminderEnabled(this, false);
                            Toast.makeText(
                                    this,
                                    R.string.notif_permission_denied,
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());

        switchReminder = findViewById(R.id.switchReminder);
        tvTime = findViewById(R.id.tvReminderTime);

        switchReminder.setChecked(NotificationHelper.isReminderEnabled(this));

        updateTime();

        switchReminder.setOnCheckedChangeListener((button, checked) -> {
            if (!button.isPressed()) return;

            if (checked) {
                if (Build.VERSION.SDK_INT >= 33
                        && !NotificationHelper.hasPermission(this)) {
                    permissionLauncher.launch(
                            android.Manifest.permission.POST_NOTIFICATIONS);
                    return;
                }
                NotificationHelper.setReminderEnabled(this, true);
            } else {
                NotificationHelper.setReminderEnabled(this, false);
            }

            NotificationHelper.applySavedSchedule(this);
        });

        findViewById(R.id.btnPickTime).setOnClickListener(v -> {
            new TimePickerDialog(
                    this,
                    (view, hour, minute) -> {
                        NotificationHelper.saveTime(this, hour, minute);
                        updateTime();
                    },
                    NotificationHelper.getHour(this),
                    NotificationHelper.getMinute(this),
                    false
            ).show();
        });

        findViewById(R.id.btnTest).setOnClickListener(v -> {
            if (NotificationHelper.hasPermission(this)) {
                NotificationHelper.showReminder(this);
            } else if (Build.VERSION.SDK_INT >= 33) {
                permissionLauncher.launch(
                        android.Manifest.permission.POST_NOTIFICATIONS);
            }
        });
    }

    private void updateTime() {
        String time = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                NotificationHelper.getHour(this),
                NotificationHelper.getMinute(this)
        );

        tvTime.setText(
                getString(R.string.notif_selected_time, time));
    }
}