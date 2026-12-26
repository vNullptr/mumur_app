/*
 * Projet : Murmur
 * Fichier : NoteDetailActivity.java
 * Description : Detail d'une note vocale
 */
package com.emsi.murmur;

import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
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
import com.emsi.murmur.reminder.ReminderScheduler;
import com.emsi.murmur.ui.Categories;

import java.io.File;
import java.io.IOException;

public class NoteDetailActivity extends AppCompatActivity {

    public static final String EXTRA_NOTE_ID = "note_id";
    public static final String EXTRA_NEW_NOTE = "new_note";

    private static final String STATE_POSITION = "position";
    private static final int PROGRESS_REFRESH_MS = 200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refreshProgress = new Runnable() {
        @Override
        public void run() {
            seekBar.setProgress(player.getCurrentPosition());
            handler.postDelayed(this, PROGRESS_REFRESH_MS);
        }
    };

    private MediaPlayer player;
    private int playbackPosition;
    private ImageButton playButton;
    private SeekBar seekBar;
    private NoteDao noteDao;
    private Note note;
    private AnalysisService analysisService;
    private Button retryButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT), SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_note_detail);
        applySystemBarInsets();
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        noteDao = AppDatabase.getInstance(this).noteDao();
        analysisService = new AnalysisService(this);
        retryButton = findViewById(R.id.retry_button);
        retryButton.setOnClickListener(view -> retryAnalysis());
        setupPlayerControls();
        findViewById(R.id.transcript_button).setOnClickListener(view -> openTranscript());
        if (savedInstanceState != null) {
            playbackPosition = savedInstanceState.getInt(STATE_POSITION);
        }
        if (savedInstanceState == null && getIntent().getBooleanExtra(EXTRA_NEW_NOTE, false)) {
            fadeIn(findViewById(R.id.summary_card), 200);
            fadeIn(findViewById(R.id.key_points_section), 500);
        }
    }

    private void fadeIn(View view, long delayMs) {
        view.setAlpha(0f);
        view.setTranslationY(48f);
        view.animate().alpha(1f).translationY(0f).setStartDelay(delayMs).setDuration(400).start();
    }

    @Override
    protected void onStart() {
        super.onStart();
        note = noteDao.findById(getIntent().getLongExtra(EXTRA_NOTE_ID, 0));
        if (note == null) {
            finish();
            return;
        }
        showNote();
        preparePlayer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (player != null) {
            handler.post(refreshProgress);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null && player.isPlaying()) {
            player.pause();
            playButton.setImageResource(R.drawable.ic_play);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(refreshProgress);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (player != null) {
            outState.putInt(STATE_POSITION, player.getCurrentPosition());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        analysisService.cancel();
        if (player != null) {
            player.release();
            player = null;
        }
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
        } else if (id == R.id.action_edit) {
            openEditor();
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

    private void setupPlayerControls() {
        playButton = findViewById(R.id.play_button);
        seekBar = findViewById(R.id.seek_bar);
        playButton.setOnClickListener(view -> togglePlayback());
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    player.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });
    }

    private void preparePlayer() {
        if (player != null || note.audioPath == null) {
            return;
        }
        MediaPlayer newPlayer = new MediaPlayer();
        try {
            newPlayer.setDataSource(note.audioPath);
            newPlayer.prepare();
        } catch (IOException e) {
            newPlayer.release();
            return;
        }
        player = newPlayer;
        player.seekTo(playbackPosition);
        player.setOnCompletionListener(finished -> playButton.setImageResource(R.drawable.ic_play));
        seekBar.setMax(player.getDuration());
        seekBar.setProgress(playbackPosition);
        findViewById(R.id.player_card).setVisibility(View.VISIBLE);
    }

    private void togglePlayback() {
        if (player.isPlaying()) {
            player.pause();
            playButton.setImageResource(R.drawable.ic_play);
        } else {
            player.start();
            playButton.setImageResource(R.drawable.ic_pause);
        }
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
        findViewById(R.id.transcript_button).setVisibility(note.transcript.isEmpty() ? View.GONE : View.VISIBLE);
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

    private void openEditor() {
        Intent intent = new Intent(this, EditNoteActivity.class);
        intent.putExtra(EXTRA_NOTE_ID, note.id);
        startActivity(intent);
    }

    private void openTranscript() {
        Intent intent = new Intent(this, TranscriptActivity.class);
        intent.putExtra(EXTRA_NOTE_ID, note.id);
        startActivity(intent);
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
        ReminderScheduler.cancel(this, note.id);
        note.deleteAudioFile();
        noteDao.delete(note);
        finish();
    }
}
