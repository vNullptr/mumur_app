/*
 * Projet : Murmur
 * Fichier : MainActivity.java
 * Description : Liste des notes vocales
 */
package com.emsi.murmur;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.emsi.murmur.data.SampleNotes;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        SampleNotes.insertIfEmpty(this);
    }
}
