package com.miashs.fluentlyenglish.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class ReminderWorker extends Worker {

    public ReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params) {

        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        Context context = getApplicationContext();

        if (NotificationHelper.isReminderEnabled(context)
                && NotificationHelper.hasPermission(context)) {

            NotificationHelper.showReminder(context);
        }

        return Result.success();
    }
}