package com.example.thyroidsymptomcheck.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.thyroidsymptomcheck.data.database.AppDatabase;
import com.example.thyroidsymptomcheck.data.dto.UserMedWithDetails;
import com.example.thyroidsymptomcheck.util.ReminderHelper;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Когато телефонът се рестартира, всички аларми се изтриват.
            // Тук ги възстановяваме от базата данни.
            AppDatabase.databaseExecutor.execute(() -> {
                AppDatabase db = AppDatabase.getInstance(context);
                List<UserMedWithDetails> activeReminders = db.userMedDao().getAllActiveReminders();
                
                for (UserMedWithDetails med : activeReminders) {
                    if (med.reminderTime != null && med.isReminderEnabled) {
                        ReminderHelper.scheduleReminder(context, med.userMedId, med.medName, med.reminderTime);
                    }
                }
            });
        }
    }
}
