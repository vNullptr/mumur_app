/*
 * Projet : Murmur
 * Fichier : TranscriptActivity.java
 * Description : Transcription exacte d'une note avec recherche
 */
package com.emsi.murmur;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.emsi.murmur.data.AppDatabase;
import com.emsi.murmur.data.Note;

import java.util.Locale;

public class TranscriptActivity extends AppCompatActivity {

    private String transcript;
    private TextView transcriptText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT), SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_transcript);
        applySystemBarInsets();
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Note note = AppDatabase.getInstance(this).noteDao()
                .findById(getIntent().getLongExtra(NoteDetailActivity.EXTRA_NOTE_ID, 0));
        if (note == null) {
            finish();
            return;
        }
        transcript = note.transcript;
        transcriptText = findViewById(R.id.transcript_text);
        transcriptText.setText(transcript);
        setupSearch();
        findViewById(R.id.copy_button).setOnClickListener(view -> copyTranscript());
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

    private void setupSearch() {
        EditText searchField = findViewById(R.id.search_field);
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                highlight(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void highlight(String query) {
        SpannableString text = new SpannableString(transcript);
        if (!query.isEmpty()) {
            String lowerTranscript = transcript.toLowerCase(Locale.FRENCH);
            String lowerQuery = query.toLowerCase(Locale.FRENCH);
            int index = lowerTranscript.indexOf(lowerQuery);
            while (index >= 0) {
                text.setSpan(new BackgroundColorSpan(getColor(R.color.highlight)), index, index + lowerQuery.length(),
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                index = lowerTranscript.indexOf(lowerQuery, index + lowerQuery.length());
            }
        }
        transcriptText.setText(text);
    }

    private void copyTranscript() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.transcript_title), transcript));
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
    }
}
