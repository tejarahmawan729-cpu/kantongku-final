package com.projek.kantongku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/** Batang bertumpuk porsi pengeluaran per kantong. */
public class PorsiView extends View {
    private final Paint cat = new Paint();
    private long[] nilai = new long[0];
    private String[] warna = new String[0];

    public PorsiView(Context c, AttributeSet a) { super(c, a); }

    void atur(long[] n, String[] w) {
        nilai = n;
        warna = w;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        long total = 0;
        for (long n : nilai) total += n;
        if (total == 0) {
            cat.setColor(getContext().getColor(R.color.jalur));
            c.drawRect(0, 0, getWidth(), getHeight(), cat);
            return;
        }
        float x = 0;
        for (int i = 0; i < nilai.length; i++) {
            float lebar = (float) getWidth() * nilai[i] / total;
            cat.setColor(Color.parseColor(warna[i]));
            c.drawRect(x, 0, x + lebar, getHeight(), cat);
            x += lebar;
        }
    }
}
