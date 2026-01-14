package com.ce.talabachi.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.ce.talabachi.models.Reminder;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        DatabaseHelper dbHelper = new DatabaseHelper(context);
        List<Reminder> reminders = dbHelper.getAllReminders();

        // Bazada hech narsa bo‘lmasa — hech narsa rejalashtirmaymiz
        if (reminders == null || reminders.isEmpty()) return;

        long now = System.currentTimeMillis();

        for (Reminder r : reminders) {
            // Faqat kelajakdagi eslatmalarni qayta yoqish
            if (r.dateTimeMillis > now) {
                // Yangi helper metodiga o‘tamiz: taskName + note + deadline
                NotificationHelper.scheduleTaskReminders(
                        context,
                        (int) r.id,        // bazadagi unik ID
                        r.subject,         // topshiriq nomi
                        r.note,            // izoh (bo‘sh bo‘lishi mumkin)
                        r.dateTimeMillis   // deadline (millis)
                );
            }
        }
    }
}
