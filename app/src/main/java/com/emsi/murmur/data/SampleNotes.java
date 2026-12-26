/*
 * Projet : Murmur
 * Fichier : SampleNotes.java
 * Description : Notes d'exemple inserees au premier lancement
 */
package com.emsi.murmur.data;

import android.content.Context;

import com.emsi.murmur.R;

public class SampleNotes {

    private static final long ONE_DAY_MS = 24L * 60 * 60 * 1000;

    public static void insertIfEmpty(Context context) {
        NoteDao dao = AppDatabase.getInstance(context).noteDao();
        if (dao.count() > 0) {
            return;
        }
        long now = System.currentTimeMillis();
        dao.insert(create(context, R.string.category_course, R.string.sample_1_title, R.string.sample_1_summary,
                R.string.sample_1_points, R.string.sample_1_transcript, 94000, now - ONE_DAY_MS));
        dao.insert(create(context, R.string.category_meeting, R.string.sample_2_title, R.string.sample_2_summary,
                R.string.sample_2_points, R.string.sample_2_transcript, 132000, now - 2 * ONE_DAY_MS));
        dao.insert(create(context, R.string.category_idea, R.string.sample_3_title, R.string.sample_3_summary,
                R.string.sample_3_points, R.string.sample_3_transcript, 61000, now - 3 * ONE_DAY_MS));
    }

    private static Note create(Context context, int category, int title, int summary, int points,
                               int transcript, long durationMs, long createdAt) {
        Note note = new Note();
        note.category = context.getString(category);
        note.title = context.getString(title);
        note.summary = context.getString(summary);
        note.keyPoints = context.getString(points);
        note.transcript = context.getString(transcript);
        note.durationMs = durationMs;
        note.createdAt = createdAt;
        return note;
    }
}
