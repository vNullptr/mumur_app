/*
 * Projet : Murmur
 * Fichier : EditNoteActivity.java
 * Description : Modification d'une note et de son rappel
 */
package com.emsi.murmur;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.emsi.murmur.data.AppDatabase;
import com.emsi.murmur.data.Note;
import com.emsi.murmur.data.NoteDao;
import com.emsi.murmur.reminder.ReminderScheduler;
import com.emsi.murmur.ui.Categories;

import java.util.Calendar;

public class EditNoteActivity extends AppCompatActivity {

    private static final int NOTIFICATION_PERMISSION_REQUEST = 2;

    private NoteDao noteDao;
    private Note note;
    private long reminderAt;
    private EditText titleField;
    private EditText summaryField;
    private RadioGroup categoryGroup;
    private CheckBox favoriteCheckbox;
    private TextView reminderText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT), SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_edit_note);
        applySystemBarInsets();
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        setTitle(R.string.edit_title);
        noteDao = AppDatabase.getInstance(this).noteDao();
        note = noteDao.findById(getIntent().getLongExtra(NoteDetailActivity.EXTRA_NOTE_ID, 0));
        if (note == null) {
            finish();
            return;
        }
        findViews();
        showNote();
        findViewById(R.id.pick_reminder_button).setOnClickListener(view -> pickReminderDate());
        findViewById(R.id.remove_reminder_button).setOnClickListener(view -> setReminder(0));
        findViewById(R.id.save_button).setOnClickListener(view -> saveNote());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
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

    private void findViews() {
        titleField = findViewById(R.id.title_field);
        summaryField = findViewById(R.id.summary_field);
        categoryGroup = findViewById(R.id.category_group);
        favoriteCheckbox = findViewById(R.id.favorite_checkbox);
        reminderText = findViewById(R.id.reminder_text);
    }

    private void showNote() {
        titleField.setText(note.title);
        summaryField.setText(note.summary);
        Categories.select(this, categoryGroup, note.category);
        favoriteCheckbox.setChecked(note.favorite);
        setReminder(note.reminderAt);
    }

    private void setReminder(long timeMs) {
        reminderAt = timeMs;
        if (timeMs == 0) {
            reminderText.setText(R.string.no_reminder);
        } else {
            reminderText.setText(Note.formatDateTime(timeMs));
        }
    }

    private void pickReminderDate() {
        Calendar now = Calendar.getInstance();
        new DatePickerDialog(this, (picker, year, month, day) -> pickReminderTime(year, month, day),
                now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pickReminderTime(int year, int month, int day) {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this, (picker, hour, minute) -> chooseReminder(year, month, day, hour, minute),
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true).show();
    }

    private void chooseReminder(int year, int month, int day, int hour, int minute) {
        Calendar chosen = Calendar.getInstance();
        chosen.set(year, month, day, hour, minute, 0);
        chosen.set(Calendar.MILLISECOND, 0);
        if (chosen.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, R.string.reminder_in_past, Toast.LENGTH_SHORT).show();
            return;
        }
        setReminder(chosen.getTimeInMillis());
        askNotificationPermission();
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_REQUEST);
        }
    }

    private void saveNote() {
        String title = titleField.getText().toString().trim();
        note.title = title.isEmpty() ? getString(R.string.untitled_note) : title;
        note.summary = summaryField.getText().toString().trim();
        note.category = Categories.selected(this, categoryGroup);
        note.favorite = favoriteCheckbox.isChecked();
        note.reminderAt = reminderAt;
        noteDao.update(note);
        ReminderScheduler.update(this, note);
        finish();
    }
}
