/*
 * Projet : Murmur
 * Fichier : NoteAdapter.java
 * Description : Adaptateur de la liste des notes
 */
package com.emsi.murmur.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.emsi.murmur.R;
import com.emsi.murmur.data.Note;

import java.util.ArrayList;

public class NoteAdapter extends ArrayAdapter<Note> {

    public interface OnMoreClickListener {
        void onMoreClick(View anchor, Note note);
    }

    private final OnMoreClickListener moreClickListener;

    public NoteAdapter(Context context, OnMoreClickListener moreClickListener) {
        super(context, 0, new ArrayList<>());
        this.moreClickListener = moreClickListener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_note, parent, false);
        }
        Note note = getItem(position);
        TextView category = row.findViewById(R.id.category);
        category.setText(note.category);
        category.setTextColor(Categories.colorOf(getContext(), note.category));
        ((TextView) row.findViewById(R.id.title)).setText(note.title);
        ((TextView) row.findViewById(R.id.summary)).setText(firstLine(note));
        ((TextView) row.findViewById(R.id.meta)).setText(getContext().getString(
                R.string.note_meta, Note.formatDate(note.createdAt), Note.formatDuration(note.durationMs)));
        ImageView star = row.findViewById(R.id.star);
        star.setVisibility(note.favorite ? View.VISIBLE : View.GONE);
        row.findViewById(R.id.more_button).setOnClickListener(button -> moreClickListener.onMoreClick(button, note));
        return row;
    }

    private String firstLine(Note note) {
        if (note.summary.isEmpty()) {
            return getContext().getString(R.string.summary_unavailable);
        }
        return note.summary.split("\n")[0];
    }
}
