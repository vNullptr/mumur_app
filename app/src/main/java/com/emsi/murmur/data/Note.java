/*
 * Projet : Murmur
 * Fichier : Note.java
 * Description : Entite Room d'une note vocale
 */
package com.emsi.murmur.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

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
}
