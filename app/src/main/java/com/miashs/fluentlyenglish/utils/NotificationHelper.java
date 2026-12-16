package com.miashs.fluentlyenglish.utils;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.miashs.fluentlyenglish.DashboardActivity;
import com.miashs.fluentlyenglish.R;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class NotificationHelper {

    public static final String CHANNEL_ID = "fluently_reminders";

    private static final String PREFS = "notification_settings";
    private static final String KEY_ENABLED = "reminder_enabled";
    private static final String KEY_HOUR = "reminder_hour";
    private static final String KEY_MINUTE = "reminder_minute";
    private static final String WORK_NAME = "daily_learning_reminder";
    private static final int DEFAULT_HOUR = 19;
    private static final int DEFAULT_MINUTE = 0;
    private static final int NOTIFICATION_ID = 200;

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(context.getString(R.string.notif_channel_desc));

            NotificationManager manager =
                    context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static boolean hasPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    public static boolean isReminderEnabled(Context context) {
        return getPrefs(context).getBoolean(KEY_ENABLED, false);
    }

    public static void setReminderEnabled(Context context, boolean enabled) {
        getPrefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static void saveTime(Context context, int hour, int minute) {
        getPrefs(context).edit()
                .putInt(KEY_HOUR, hour)
                .putInt(KEY_MINUTE, minute)
                .apply();
        applySavedSchedule(context);
    }

    public static int getHour(Context context) {
        return getPrefs(context).getInt(KEY_HOUR, DEFAULT_HOUR);
    }

    public static int getMinute(Context context) {
        return getPrefs(context).getInt(KEY_MINUTE, DEFAULT_MINUTE);
    }

    public static void applySavedSchedule(Context context) {
        WorkManager workManager = WorkManager.getInstance(context);
        if (!isReminderEnabled(context)) {
            workManager.cancelUniqueWork(WORK_NAME);
            return;
        }

        long delay = calculateInitialDelayMillis(getHour(context), getMinute(context));

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        ReminderWorker.class,
                        24,
                        TimeUnit.HOURS
                )
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .build();

        workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
        );
    }

    public static void scheduleDailyReminder(Context context) {
        long delay = calculateInitialDelayMillis(DEFAULT_HOUR, DEFAULT_MINUTE);

        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(
                        DailyReminderWorker.class,
                        24,
                        TimeUnit.HOURS
                )
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
        );
    }

    @SuppressLint("MissingPermission")
    public static void showReminder(Context context) {
        if (!hasPermission(context)) {
            return;
        }

        createChannel(context);

        Intent intent = new Intent(context, DashboardActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                100,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle(context.getString(R.string.notif_title))
                        .setContentText(context.getString(R.string.notif_message))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID, builder.build());
    }

    private static long calculateInitialDelayMillis(int hour, int minute) {
        Calendar now = Calendar.getInstance();
        Calendar reminder = Calendar.getInstance();
        reminder.set(Calendar.HOUR_OF_DAY, hour);
        reminder.set(Calendar.MINUTE, minute);
        reminder.set(Calendar.SECOND, 0);
        reminder.set(Calendar.MILLISECOND, 0);

        if (!reminder.after(now)) {
            reminder.add(Calendar.DAY_OF_YEAR, 1);
        }

        return reminder.getTimeInMillis() - now.getTimeInMillis();
    }
}