/*
 * Projet : Murmur
 * Fichier : MainActivity.java
 * Description : Liste des notes vocales
 */
package com.emsi.murmur;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.emsi.murmur.data.AppDatabase;
import com.emsi.murmur.data.NoteDao;
import com.emsi.murmur.data.SampleNotes;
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
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);
        applySystemBarInsets();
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

    private void applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private void setupList() {
        adapter = new NoteAdapter(this);
        ListView listView = findViewById(R.id.note_list);
        listView.setAdapter(adapter);
        listView.setEmptyView(findViewById(R.id.empty_state));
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
}
