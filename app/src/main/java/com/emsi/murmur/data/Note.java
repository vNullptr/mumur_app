/*
 * Projet : Murmur
 * Fichier : Note.java
 * Description : Entite Room d'une note vocale
 */
package com.emsi.murmur.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@Entity(tableName = "notes")
public class Note {

    @PrimaryKey(autoGenerate = true)
    public long id;
    public String title;
    public String category;
    public String summary;
    public String keyPoints;
    public String transcript;
    public String audioPath;
    public long durationMs;
    public long createdAt;
    public boolean favorite;
    public long reminderAt;

    public void deleteAudioFile() {
        if (audioPath != null) {
            new File(audioPath).delete();
        }
    }

    public static String formatDuration(long durationMs) {
        long totalSeconds = durationMs / 1000;
        return String.format(Locale.FRENCH, "%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    public static String formatDate(long timeMs) {
        return new SimpleDateFormat("d MMM yyyy", Locale.FRENCH).format(new Date(timeMs));
    }

    public static String formatDateTime(long timeMs) {
        return new SimpleDateFormat("d MMM yyyy HH:mm", Locale.FRENCH).format(new Date(timeMs));
    }
}
