package com.ce.talabachi.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.ce.talabachi.MainActivity;
import com.ce.talabachi.R;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String type = intent.getStringExtra("type"); // schedule yoki reminder
        int id = intent.getIntExtra("id", 0);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Kanal ID-larini aniqlash
        String scheduleChannelId = "schedule_channel";
        String remindersChannelId = "reminders_channel";

        // 1. Kanallarni sozlash (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            setupChannels(manager, scheduleChannelId, remindersChannelId, context);
        }

        // 2. Intent-ni tayyorlash (Bosilganda MainActivity ochiladi)
        Intent openAppIntent = new Intent(context, MainActivity.class);

        // FLAG_ACTIVITY_SINGLE_TOP — ilova ochiq bo'lsa, mavjud oynani ishlatish uchun
        openAppIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        // MainActivity navigatsiyani tushunishi uchun "navigate_to" kalitini ishlatamiz
        openAppIntent.putExtra("navigate_to", "schedule".equals(type) ? "schedule" : "reminders");

        // Har bir bildirishnoma o'zining noyob ID-si bilan ochilishi kerak
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                id,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder;

        if ("schedule".equals(type)) {
            String subject = intent.getStringExtra("subject");
            String teacher = intent.getStringExtra("teacher");
            String room = intent.getStringExtra("room");
            String message = intent.getStringExtra("message");

            builder = new NotificationCompat.Builder(context, scheduleChannelId)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(subject + " - " + teacher)
                    .setContentText(message + " | " + context.getString(R.string.rum)+ " " + room)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent);
        } else {
            String taskName = intent.getStringExtra("taskName");
            String note = intent.getStringExtra("note");
            String message = intent.getStringExtra("message");

            builder = new NotificationCompat.Builder(context, remindersChannelId)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(taskName)
                    .setContentText(message + (note != null && !note.isEmpty() ? " | " + context.getString(R.string.comm)+ " " + note : ""))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent);
        }

        // 3. Bildirishnomani ko'rsatish
        if (manager != null) {
            manager.notify(id, builder.build());
        }
    }

    private void setupChannels(NotificationManager manager, String scheduleId, String remindersId, Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Dars kanali
            NotificationChannel scheduleChan = new NotificationChannel(
                    scheduleId,
                    context.getString(R.string.lesson_remindr), // strings.xml dan olish
                    NotificationManager.IMPORTANCE_HIGH
            );
            scheduleChan.setVibrationPattern(new long[]{0, 500, 200, 500});
            scheduleChan.enableVibration(true);

            // Topshiriq kanali
            NotificationChannel remindersChan = new NotificationChannel(
                    remindersId,
                    context.getString(R.string.task_remindr), // strings.xml dan olish
                    NotificationManager.IMPORTANCE_HIGH
            );
            remindersChan.setVibrationPattern(new long[]{0, 500, 200, 500});
            remindersChan.enableVibration(true);

            manager.createNotificationChannel(scheduleChan);
            manager.createNotificationChannel(remindersChan);
        }
    }

}