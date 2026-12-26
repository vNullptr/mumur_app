/*
 * Projet : Murmur
 * Fichier : WaveformView.java
 * Description : Vue dessinee au Canvas : ondes de la voix
 */
package com.emsi.murmur.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.emsi.murmur.R;

import java.util.Arrays;

public class WaveformView extends View {

    private static final int BAR_COUNT = 40;
    private static final float MAX_AMPLITUDE = 32767f;

    private final float[] levels = new float[BAR_COUNT];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float minBarHeight;

    public WaveformView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setColor(ContextCompat.getColor(context, R.color.accent));
        minBarHeight = 4 * context.getResources().getDisplayMetrics().density;
    }

    public void addAmplitude(int amplitude) {
        System.arraycopy(levels, 1, levels, 0, BAR_COUNT - 1);
        levels[BAR_COUNT - 1] = Math.min(1f, (float) Math.sqrt(amplitude / MAX_AMPLITUDE));
        invalidate();
    }

    public void clear() {
        Arrays.fill(levels, 0f);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float slotWidth = getWidth() / (float) BAR_COUNT;
        float barWidth = slotWidth * 0.6f;
        float centerY = getHeight() / 2f;
        for (int i = 0; i < BAR_COUNT; i++) {
            float barHeight = Math.max(minBarHeight, levels[i] * getHeight());
            float left = i * slotWidth + (slotWidth - barWidth) / 2;
            canvas.drawRoundRect(left, centerY - barHeight / 2, left + barWidth, centerY + barHeight / 2,
                    barWidth / 2, barWidth / 2, paint);
        }
    }
}
