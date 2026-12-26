/*
 * Projet : Murmur
 * Fichier : ReminderScheduler.java
 * Description : Programmation et annulation des rappels
 */
package com.emsi.murmur.reminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.emsi.murmur.data.Note;

public class ReminderScheduler {

    public static final String EXTRA_NOTE_ID = "note_id";

    public static void update(Context context, Note note) {
        cancel(context, note.id);
        if (note.reminderAt <= System.currentTimeMillis()) {
            return;
        }
        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        PendingIntent alarm = createAlarmIntent(context, note.id);
        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, note.reminderAt, alarm);
        } catch (SecurityException e) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, note.reminderAt, alarm);
        }
    }

    public static void cancel(Context context, long noteId) {
        context.getSystemService(AlarmManager.class).cancel(createAlarmIntent(context, noteId));
    }

    private static PendingIntent createAlarmIntent(Context context, long noteId) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_NOTE_ID, noteId);
        return PendingIntent.getBroadcast(context, (int) noteId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
