/*
 * Projet : Murmur
 * Fichier : CategoryPicker.java
 * Description : Grille de cartes pour choisir la categorie
 */
package com.emsi.murmur.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;

import androidx.core.content.ContextCompat;

import com.emsi.murmur.R;

public class CategoryPicker extends LinearLayout {

    private static final int[] CARD_IDS = {R.id.card_0, R.id.card_1, R.id.card_2, R.id.card_3};
    private static final int[] ICON_IDS = {R.id.icon_0, R.id.icon_1, R.id.icon_2, R.id.icon_3};
    private static final int[] CIRCLE_IDS = {R.id.circle_0, R.id.circle_1, R.id.circle_2, R.id.circle_3};

    private int selectedIndex;

    public CategoryPicker(Context context, AttributeSet attributes) {
        super(context, attributes);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_category_picker, this, true);
        for (int i = 0; i < CARD_IDS.length; i++) {
            int index = i;
            findViewById(CARD_IDS[i]).setOnClickListener(view -> select(index));
        }
        select(0);
    }

    public void setCategory(String category) {
        String[] names = Categories.names(getContext());
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(category)) {
                select(i);
                return;
            }
        }
        select(0);
    }

    public String getCategory() {
        return Categories.names(getContext())[selectedIndex];
    }

    private void select(int index) {
        selectedIndex = index;
        for (int i = 0; i < CARD_IDS.length; i++) {
            boolean checked = i == index;
            ((RadioButton) findViewById(CARD_IDS[i])).setChecked(checked);
            ((ImageView) findViewById(CIRCLE_IDS[i])).setImageResource(checked ? R.drawable.ic_radio_on : R.drawable.ic_radio_off);
            int iconColor = ContextCompat.getColor(getContext(), checked ? R.color.background : R.color.text_primary);
            ((ImageView) findViewById(ICON_IDS[i])).setImageTintList(ColorStateList.valueOf(iconColor));
        }
    }
}
