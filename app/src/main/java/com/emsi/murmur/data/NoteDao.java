/*
 * Projet : Murmur
 * Fichier : NoteDao.java
 * Description : Requetes Room sur les notes
 */
package com.emsi.murmur.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface NoteDao {

    @Insert
    long insert(Note note);

    @Update
    void update(Note note);

    @Delete
    void delete(Note note);

    @Query("SELECT * FROM notes WHERE id = :id")
    Note findById(long id);

    @Query("SELECT COUNT(*) FROM notes")
    int count();

    @Query("SELECT * FROM notes "
            + "WHERE (:category = '' OR category = :category) "
            + "AND (title LIKE '%' || :text || '%' OR summary LIKE '%' || :text || '%') "
            + "ORDER BY favorite DESC, createdAt DESC")
    List<Note> search(String category, String text);
}
