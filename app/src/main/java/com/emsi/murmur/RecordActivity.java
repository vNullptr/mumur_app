/*
 * Projet : Murmur
 * Fichier : RecordActivity.java
 * Description : Enregistrement d'une note vocale
 */
package com.emsi.murmur;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.emsi.murmur.data.AppDatabase;
import com.emsi.murmur.data.Note;
import com.android.volley.VolleyError;
import com.emsi.murmur.network.AnalysisService;
import com.emsi.murmur.network.NoteAnalysis;
import com.emsi.murmur.ui.Categories;
import com.emsi.murmur.ui.WaveformView;

import java.io.File;
import java.io.IOException;

public class RecordActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "category";

    private static final int MAX_DURATION_MS = 3 * 60 * 1000;
    private static final int TICK_MS = 60;
    private static final int PERMISSION_REQUEST = 1;
    private static final int PULSE_DURATION_MS = 1200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            onTick();
            if (recorder != null) {
                handler.postDelayed(this, TICK_MS);
            }
        }
    };

    private AnalysisService analysisService;
    private NoteAnalysis analysis;
    private MediaRecorder recorder;
    private File audioFile;
    private boolean paused;
    private boolean saved;
    private long elapsedMs;
    private long lastTickAt;
    private long durationMs;

    private View readyState;
    private View recordingState;
    private View analysingState;
    private View reviewState;
    private TextView timerText;
    private WaveformView waveform;
    private View pulseView;
    private ObjectAnimator pulseAnimator;
    private ImageButton pauseButton;
    private EditText titleField;
    private RadioGroup categoryGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_record);
        applySystemBarInsets();
        findViews();
        analysisService = new AnalysisService(this);
        selectCategory(getIntent().getStringExtra(EXTRA_CATEGORY));
        findViewById(R.id.mic_button).setOnClickListener(view -> askPermissionThenRecord());
        pauseButton.setOnClickListener(view -> togglePause());
        findViewById(R.id.stop_button).setOnClickListener(view -> stopRecording());
        findViewById(R.id.save_button).setOnClickListener(view -> saveNote());
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (recorder != null) {
            discardRecording();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(tick);
        analysisService.cancel();
        stopPulse();
        if (!saved && audioFile != null) {
            audioFile.delete();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != PERMISSION_REQUEST) {
            return;
        }
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startRecording();
        } else {
            showPermissionDialog();
        }
    }

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private void findViews() {
        readyState = findViewById(R.id.ready_state);
        recordingState = findViewById(R.id.recording_state);
        analysingState = findViewById(R.id.analysing_state);
        reviewState = findViewById(R.id.review_state);
        timerText = findViewById(R.id.timer);
        waveform = findViewById(R.id.waveform);
        pauseButton = findViewById(R.id.pause_button);
        titleField = findViewById(R.id.title_field);
        categoryGroup = findViewById(R.id.category_group);
    }

    private void showState(View state) {
        View[] states = {readyState, recordingState, analysingState, reviewState};
        for (View view : states) {
            view.setVisibility(view == state ? View.VISIBLE : View.GONE);
        }
        if (state == recordingState) {
            startPulse(findViewById(R.id.recording_pulse));
        } else if (state == analysingState) {
            startPulse(findViewById(R.id.analysing_pulse));
        } else {
            stopPulse();
        }
    }

    private void startPulse(View pulse) {
        stopPulse();
        pulseView = pulse;
        pulseAnimator = ObjectAnimator.ofPropertyValuesHolder(pulse,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 0.6f, 1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.6f, 1f),
                PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 0f));
        pulseAnimator.setDuration(PULSE_DURATION_MS);
        pulseAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        pulseAnimator.start();
    }

    private void stopPulse() {
        if (pulseAnimator == null) {
            return;
        }
        pulseAnimator.cancel();
        pulseAnimator = null;
        pulseView.setAlpha(0f);
    }

    private void selectCategory(String category) {
        String[] names = Categories.names(this);
        int index = 0;
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(category)) {
                index = i;
            }
        }
        ((RadioButton) categoryGroup.getChildAt(index)).setChecked(true);
    }

    private String selectedCategory() {
        int index = categoryGroup.indexOfChild(findViewById(categoryGroup.getCheckedRadioButtonId()));
        return Categories.names(this)[index];
    }

    private void askPermissionThenRecord() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            startRecording();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST);
        }
    }

    private void showPermissionDialog() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.permission_needed)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void startRecording() {
        audioFile = new File(getFilesDir(), "note_" + System.currentTimeMillis() + ".m4a");
        recorder = new MediaRecorder();
        try {
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            recorder.setAudioChannels(1);
            recorder.setAudioSamplingRate(44100);
            recorder.setAudioEncodingBitRate(64000);
            recorder.setOutputFile(audioFile.getAbsolutePath());
            recorder.prepare();
            recorder.start();
        } catch (IOException | RuntimeException e) {
            discardRecording();
            Toast.makeText(this, R.string.record_failed, Toast.LENGTH_SHORT).show();
            return;
        }
        paused = false;
        elapsedMs = 0;
        lastTickAt = SystemClock.elapsedRealtime();
        timerText.setText(Note.formatDuration(0));
        waveform.clear();
        pauseButton.setImageResource(R.drawable.ic_pause);
        pauseButton.setContentDescription(getString(R.string.pause));
        showState(recordingState);
        handler.post(tick);
    }

    private void onTick() {
        long now = SystemClock.elapsedRealtime();
        if (!paused) {
            elapsedMs += now - lastTickAt;
            waveform.addAmplitude(recorder.getMaxAmplitude());
        }
        lastTickAt = now;
        timerText.setText(Note.formatDuration(elapsedMs));
        if (elapsedMs >= MAX_DURATION_MS) {
            stopRecording();
        }
    }

    private void togglePause() {
        if (paused) {
            recorder.resume();
            startPulse(findViewById(R.id.recording_pulse));
            pauseButton.setImageResource(R.drawable.ic_pause);
            pauseButton.setContentDescription(getString(R.string.pause));
        } else {
            recorder.pause();
            stopPulse();
            pauseButton.setImageResource(R.drawable.ic_play);
            pauseButton.setContentDescription(getString(R.string.resume));
        }
        paused = !paused;
    }

    private void stopRecording() {
        handler.removeCallbacks(tick);
        try {
            recorder.stop();
        } catch (RuntimeException e) {
            discardRecording();
            return;
        }
        recorder.release();
        recorder = null;
        durationMs = elapsedMs;
        showState(analysingState);
        analysisService.analyse(audioFile, this::onAnalysisSuccess, this::onAnalysisFailure);
    }

    private void onAnalysisSuccess(NoteAnalysis result) {
        analysis = result;
        titleField.setText(result.title);
        selectCategory(result.category);
        showState(reviewState);
    }

    private void onAnalysisFailure(VolleyError error) {
        Toast.makeText(this, R.string.analysis_failed, Toast.LENGTH_LONG).show();
        showState(reviewState);
    }

    private void discardRecording() {
        handler.removeCallbacks(tick);
        if (recorder != null) {
            recorder.release();
            recorder = null;
        }
        audioFile.delete();
        audioFile = null;
        showState(readyState);
    }

    private void saveNote() {
        String title = titleField.getText().toString().trim();
        Note note = new Note();
        note.title = title.isEmpty() ? getString(R.string.untitled_note) : title;
        note.category = selectedCategory();
        note.summary = analysis == null ? "" : analysis.summary;
        note.keyPoints = analysis == null ? "" : analysis.keyPoints;
        note.transcript = analysis == null ? "" : analysis.transcript;
        note.audioPath = audioFile.getAbsolutePath();
        note.durationMs = durationMs;
        note.createdAt = System.currentTimeMillis();
        long id = AppDatabase.getInstance(this).noteDao().insert(note);
        saved = true;
        Intent intent = new Intent(this, NoteDetailActivity.class);
        intent.putExtra(NoteDetailActivity.EXTRA_NOTE_ID, id);
        startActivity(intent);
        finish();
    }
}
