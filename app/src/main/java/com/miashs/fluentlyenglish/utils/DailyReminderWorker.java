package com.miashs.fluentlyenglish.utils;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.miashs.fluentlyenglish.DashboardActivity;
import com.miashs.fluentlyenglish.R;

public class DailyReminderWorker extends Worker {

    public DailyReminderWorker(
            @NonNull Context context,
            @NonNull WorkerParameters params) {

        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {

        Context context = getApplicationContext();

        Intent intent = new Intent(context, DashboardActivity.class);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                100,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        NotificationHelper.CHANNEL_ID
                )
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle("Time to learn English! 🌟")
                        .setContentText(
                                "Just 10 minutes today can improve your English. Let's learn!"
                        )
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        NotificationManagerCompat.from(context)
                .notify(200, builder.build());

        return Result.success();
    }
}