/*
 * Projet : Murmur
 * Fichier : Categories.java
 * Description : Noms et couleurs des categories
 */
package com.emsi.murmur.ui;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.emsi.murmur.R;

public class Categories {

    private static final int[] NAME_IDS = {
            R.string.category_course, R.string.category_meeting, R.string.category_idea, R.string.category_personal};
    private static final int[] COLOR_IDS = {
            R.color.category_course, R.color.category_meeting, R.color.category_idea, R.color.category_personal};

    public static String[] names(Context context) {
        String[] names = new String[NAME_IDS.length];
        for (int i = 0; i < names.length; i++) {
            names[i] = context.getString(NAME_IDS[i]);
        }
        return names;
    }

    public static int colorOf(Context context, String category) {
        String[] names = names(context);
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(category)) {
                return ContextCompat.getColor(context, COLOR_IDS[i]);
            }
        }
        return ContextCompat.getColor(context, R.color.text_secondary);
    }
}
