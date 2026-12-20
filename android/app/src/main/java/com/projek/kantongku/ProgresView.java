package com.projek.kantongku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/** Garis sisa saldo pada kartu kantong. */
public class ProgresView extends View {
    private final Paint cat = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float porsi = 0;
    private int warna = Color.GRAY;

    public ProgresView(Context c, AttributeSet a) { super(c, a); }

    void atur(float p, String w) {
        porsi = Math.max(0, Math.min(1, p));
        warna = Color.parseColor(w);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float t = getHeight(), r = t / 2;
        cat.setColor(getContext().getColor(R.color.jalur));
        c.drawRoundRect(0, 0, getWidth(), t, r, r, cat);
        if (porsi <= 0) return;
        cat.setColor(warna);
        c.drawRoundRect(0, 0, Math.max(t, getWidth() * porsi), t, r, r, cat);
    }
}
