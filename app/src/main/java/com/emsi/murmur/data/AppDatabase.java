/*
 * Projet : Murmur
 * Fichier : AppDatabase.java
 * Description : Base de donnees Room de l'application
 */
package com.emsi.murmur.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Note.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract NoteDao noteDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "murmur.db")
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}
