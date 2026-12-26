/*
 * Projet : Murmur
 * Fichier : MainActivity.java
 * Description : Liste des notes vocales
 */
package com.emsi.murmur;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.emsi.murmur.data.AppDatabase;
import com.emsi.murmur.data.Note;
import com.emsi.murmur.data.NoteDao;
import com.emsi.murmur.data.SampleNotes;
import com.emsi.murmur.reminder.ReminderScheduler;
import com.emsi.murmur.ui.Categories;
import com.emsi.murmur.ui.NoteAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private NoteDao noteDao;
    private NoteAdapter adapter;
    private EditText searchField;
    private Spinner categorySpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT), SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_main);
        applySystemBarInsets();
        setSupportActionBar(findViewById(R.id.toolbar));
        SampleNotes.insertIfEmpty(this);
        noteDao = AppDatabase.getInstance(this).noteDao();
        setupList();
        setupFilters();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_new_note) {
            openRecordScreen();
            return true;
        }
        if (item.getItemId() == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private void setupList() {
        findViewById(R.id.record_button).setOnClickListener(view -> openRecordScreen());
        adapter = new NoteAdapter(this, this::showRowMenu);
        ListView listView = findViewById(R.id.note_list);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.empty_state));
        listView.setOnItemClickListener((parent, view, position, id) -> openNote(adapter.getItem(position)));
    }

    private void setupFilters() {
        searchField = findViewById(R.id.search_field);
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        List<String> filterNames = new ArrayList<>();
        filterNames.add(getString(R.string.category_all));
        filterNames.addAll(Arrays.asList(Categories.names(this)));
        categorySpinner = findViewById(R.id.category_spinner);
        categorySpinner.setAdapter(new ArrayAdapter<>(this, R.layout.item_spinner, filterNames));
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refreshList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private String selectedCategory() {
        int position = categorySpinner.getSelectedItemPosition();
        if (position <= 0) {
            return "";
        }
        return Categories.names(this)[position - 1];
    }

    private void refreshList() {
        adapter.clear();
        adapter.addAll(noteDao.search(selectedCategory(), searchField.getText().toString()));
    }

    private void openRecordScreen() {
        Intent intent = new Intent(this, RecordActivity.class);
        intent.putExtra(RecordActivity.EXTRA_CATEGORY, selectedCategory());
        startActivity(intent);
    }

    private void openNote(Note note) {
        Intent intent = new Intent(this, NoteDetailActivity.class);
        intent.putExtra(NoteDetailActivity.EXTRA_NOTE_ID, note.id);
        startActivity(intent);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.app_name)
                .setMessage(R.string.about_message)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showRowMenu(View anchor, Note note) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_note_row, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_rename) {
                showRenameDialog(note);
            } else {
                showDeleteDialog(note);
            }
            return true;
        });
        popup.show();
    }

    private void showRenameDialog(Note note) {
        View form = getLayoutInflater().inflate(R.layout.dialog_rename, null);
        EditText titleField = form.findViewById(R.id.title_field);
        titleField.setText(note.title);
        new AlertDialog.Builder(this)
                .setTitle(R.string.rename)
                .setView(form)
                .setPositiveButton(R.string.save, (dialog, which) -> renameNote(note, titleField.getText().toString()))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void renameNote(Note note, String newTitle) {
        String title = newTitle.trim();
        if (title.isEmpty()) {
            return;
        }
        note.title = title;
        noteDao.update(note);
        refreshList();
    }

    private void showDeleteDialog(Note note) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirm)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteNote(note))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteNote(Note note) {
        ReminderScheduler.cancel(this, note.id);
        note.deleteAudioFile();
        noteDao.delete(note);
        refreshList();
    }
}
