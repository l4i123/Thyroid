package com.example.thyroidsymptomcheck.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.thyroidsymptomcheck.R;
import com.example.thyroidsymptomcheck.util.ReminderHelper;

public class MedicineReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "MEDICINE_REMINDER_CHANNEL";

    @Override
    public void onReceive(Context context, Intent intent) {
        String medName = intent.getStringExtra("med_name");
        int userMedId = intent.getIntExtra("user_med_id", -1);
        String time = intent.getStringExtra("reminder_time");

        showNotification(context, medName);

        // Пренастройваме алармата за следващия ден (всекидневен прием)
        if (userMedId != -1 && time != null) {
            ReminderHelper.scheduleReminder(context, userMedId, medName, time);
        }
    }

    private void showNotification(Context context, String medName) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Напомняне за лекарства",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Време за лекарство")
                .setContentText("Не забравяйте: " + (medName != null ? medName : "Вашето лекарство"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
