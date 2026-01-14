package com.ce.talabachi.utils;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.ce.talabachi.R;
import com.ce.talabachi.models.Lesson;
import com.ce.talabachi.models.Reminder;

import java.util.List;

public class NotificationHelper {

    // 📌 Dars jadvali uchun eslatmalar (ScheduleFragment)
    public static void scheduleLessons(Context context, int baseId, String subject, String teacher, String room, long lessonStartTime) {
        long min = 60 * 1000;

        // Darsdan oldin eslatmalar (3 marta bildirishnoma)
        long[] offsets = {0, 5 * min, 10 * min};
        String[] labels = context.getResources().getStringArray(R.array.lesson_labels);

        for (int i = 0; i < offsets.length; i++) {
            long triggerAt = lessonStartTime - offsets[i];
            if (triggerAt > System.currentTimeMillis()) {
                setAlarm(context, baseId + i, "schedule", subject, labels[i], triggerAt, teacher, room, null, null);
            }
        }
    }

    // 📌 Topshiriqlar uchun eslatmalar (RemindersFragment)
    public static void scheduleTaskReminders(Context context, int baseId, String taskName, String note, long deadlineTime) {
        long min = 60 * 1000;
        long hour = 60 * min;
        long day = 24 * hour;

        // Topshiriq tugashidan oldin eslatmalar (8 marta bildirishnoma)
        long[] offsets = {0, 5 * min, 10 * min, 15 * min, hour, day, 2 * day, 3 * day};
        String[] labels = context.getResources().getStringArray(R.array.task_labels);

        for (int i = 0; i < offsets.length; i++) {
            long triggerAt = deadlineTime - offsets[i];
            if (triggerAt > System.currentTimeMillis()) {
                setAlarm(context, baseId + i, "reminder", taskName, labels[i], triggerAt, null, null, taskName, note);
            }
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private static void setAlarm(Context context, int id, String type, String title, String msg, long time,
                                 String teacher, String room, String taskName, String note) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);

        intent.putExtra("type", type);
        intent.putExtra("id", id);
        intent.putExtra("message", msg);

        if ("schedule".equals(type)) {
            intent.putExtra("subject", title);
            intent.putExtra("teacher", teacher);
            intent.putExtra("room", room);
        } else {
            intent.putExtra("taskName", taskName);
            intent.putExtra("note", note);
        }

        // PendingIntent FLAG_IMMUTABLE Android 12+ uchun majburiy
        PendingIntent pi = PendingIntent.getBroadcast(context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (am != null) {
            // Uyqu rejimida ham ishlashi uchun setExactAndAllowWhileIdle
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, time, pi);
            }
        }
    }

    // 📌 BITTA ESLATMANI TO'LIQ BEKOR QILISH
    // Eslatma o'chirilganda barcha (3 yoki 8 ta) PendingIntentlarni tozalaydi
    public static void cancelSingleAlarm(Context context, int baseId, String type) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        int offsetsCount = "schedule".equals(type) ? 3 : 8;

        for (int i = 0; i < offsetsCount; i++) {
            Intent intent = new Intent(context, AlarmReceiver.class);
            // FLAG_NO_CREATE - agar alarm mavjud bo'lmasa, yangisini yaratmaydi
            PendingIntent pi = PendingIntent.getBroadcast(context, baseId + i, intent,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);

            if (am != null) {
                am.cancel(pi); // Tizimdan o'chirish
            }
            if (pi != null) {
                pi.cancel(); // PendingIntent'ni o'zini o'ldirish
            }
        }
    }

    // 📌 Clear Data bosilganda barcha alarmlarni bekor qilish
    public static void cancelAllAlarms(Context context) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);

        try {
            // 1. Darslar (Lessons) bildirishnomalarini o'chirish
            List<Lesson> lessons = dbHelper.getAllLessons();
            if (lessons != null) {
                for (Lesson l : lessons) {
                    // DIQQAT: Bu formula dars qo'shishdagi formula bilan 100% bir xil bo'lishi shart!
                    int baseId = (l.subject + l.dateMillis + l.pairNumber).hashCode();
                    cancelSingleAlarm(context, baseId, "schedule");
                }
            }

            // 2. Eslatmalar (Reminders) bildirishnomalarini o'chirish
            List<Reminder> reminders = dbHelper.getAllReminders();
            if (reminders != null) {
                for (Reminder r : reminders) {
                    // ReminderFragmentda baseId sifatida r.id ishlatilgan bo'lishi kerak
                    cancelSingleAlarm(context, (int) r.id, "reminder");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbHelper.close(); // Bazani yopish
        }
    }
}