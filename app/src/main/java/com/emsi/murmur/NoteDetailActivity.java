/*
 * Projet : Murmur
 * Fichier : NoteDetailActivity.java
 * Description : Detail d'une note vocale
 */
package com.emsi.murmur;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.VolleyError;
import com.emsi.murmur.data.AppDatabase;
import com.emsi.murmur.data.Note;
import com.emsi.murmur.data.NoteDao;
import com.emsi.murmur.network.AnalysisService;
import com.emsi.murmur.network.NoteAnalysis;
import com.emsi.murmur.ui.Categories;

import java.io.File;

public class NoteDetailActivity extends AppCompatActivity {

    public static final String EXTRA_NOTE_ID = "note_id";

    private NoteDao noteDao;
    private Note note;
    private AnalysisService analysisService;
    private Button retryButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_note_detail);
        applySystemBarInsets();
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        noteDao = AppDatabase.getInstance(this).noteDao();
        analysisService = new AnalysisService(this);
        retryButton = findViewById(R.id.retry_button);
        retryButton.setOnClickListener(view -> retryAnalysis());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        analysisService.cancel();
    }

    @Override
    protected void onResume() {
        super.onResume();
        note = noteDao.findById(getIntent().getLongExtra(EXTRA_NOTE_ID, 0));
        if (note == null) {
            finish();
            return;
        }
        showNote();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
        } else if (id == R.id.action_share) {
            shareNote();
        } else if (id == R.id.action_delete) {
            showDeleteDialog();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private void showNote() {
        ((TextView) findViewById(R.id.title)).setText(note.title);
        TextView category = findViewById(R.id.category);
        category.setText(note.category);
        category.setTextColor(Categories.colorOf(this, note.category));
        ((TextView) findViewById(R.id.date)).setText(Note.formatDate(note.createdAt));
        ((TextView) findViewById(R.id.duration)).setText(Note.formatDuration(note.durationMs));
        ((TextView) findViewById(R.id.reminder)).setText(reminderText());
        showSummary();
        showKeyPoints();
    }

    private String reminderText() {
        if (note.reminderAt == 0) {
            return getString(R.string.no_reminder);
        }
        return Note.formatDateTime(note.reminderAt);
    }

    private void showSummary() {
        TextView summary = findViewById(R.id.summary);
        if (note.summary.isEmpty()) {
            summary.setText(R.string.summary_unavailable);
            summary.setTextColor(getColor(R.color.text_secondary));
            retryButton.setVisibility(note.audioPath == null ? View.GONE : View.VISIBLE);
        } else {
            retryButton.setVisibility(View.GONE);
            summary.setText(note.summary);
            summary.setTextColor(getColor(R.color.text_primary));
        }
    }

    private void retryAnalysis() {
        retryButton.setEnabled(false);
        retryButton.setText(R.string.retrying);
        analysisService.analyse(new File(note.audioPath), this::onRetrySuccess, this::onRetryFailure);
    }

    private void onRetrySuccess(NoteAnalysis analysis) {
        if (note.title.equals(getString(R.string.untitled_note))) {
            note.title = analysis.title;
        }
        note.summary = analysis.summary;
        note.keyPoints = analysis.keyPoints;
        note.transcript = analysis.transcript;
        noteDao.update(note);
        resetRetryButton();
        showNote();
    }

    private void onRetryFailure(VolleyError error) {
        Toast.makeText(this, R.string.analysis_failed_retry, Toast.LENGTH_LONG).show();
        resetRetryButton();
    }

    private void resetRetryButton() {
        retryButton.setEnabled(true);
        retryButton.setText(R.string.retry);
    }

    private void showKeyPoints() {
        findViewById(R.id.key_points_section).setVisibility(note.keyPoints.isEmpty() ? View.GONE : View.VISIBLE);
        LinearLayout container = findViewById(R.id.key_points);
        container.removeAllViews();
        if (note.keyPoints.isEmpty()) {
            return;
        }
        for (String point : note.keyPoints.split("\n")) {
            View row = getLayoutInflater().inflate(R.layout.item_key_point, container, false);
            ((TextView) row.findViewById(R.id.point_text)).setText(point);
            container.addView(row);
        }
    }

    private void shareNote() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, note.title);
        intent.putExtra(Intent.EXTRA_TEXT, note.title + "\n\n" + note.summary + "\n\n" + note.keyPoints);
        startActivity(Intent.createChooser(intent, getString(R.string.share)));
    }

    private void showDeleteDialog() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirm)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteNote())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteNote() {
        note.deleteAudioFile();
        noteDao.delete(note);
        finish();
    }
}
