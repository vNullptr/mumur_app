/*
 * Projet : Murmur
 * Fichier : ReminderReceiver.java
 * Description : Affichage de la notification de rappel
 */
package com.emsi.murmur.reminder;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.emsi.murmur.NoteDetailActivity;
import com.emsi.murmur.R;
import com.emsi.murmur.data.AppDatabase;
import com.emsi.murmur.data.Note;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        long noteId = intent.getLongExtra(ReminderScheduler.EXTRA_NOTE_ID, 0);
        Note note = AppDatabase.getInstance(context).noteDao().findById(noteId);
        if (note == null) {
            return;
        }
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT));
        Notification notification = new Notification.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(note.title)
                .setContentText(context.getString(R.string.reminder_message))
                .setContentIntent(createOpenNoteIntent(context, noteId))
                .setAutoCancel(true)
                .build();
        manager.notify((int) noteId, notification);
    }

    private PendingIntent createOpenNoteIntent(Context context, long noteId) {
        Intent intent = new Intent(context, NoteDetailActivity.class);
        intent.putExtra(NoteDetailActivity.EXTRA_NOTE_ID, noteId);
        return PendingIntent.getActivity(context, (int) noteId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
