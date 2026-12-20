package com.projek.kantongku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/** Diagram batang masuk vs keluar 12 bulan. */
public class BatangView extends View {
    private static final String HURUF = "JFMAMJJASOND";
    private final Paint cat = new Paint(Paint.ANTI_ALIAS_FLAG);
    private long[] masuk = new long[12], keluar = new long[12];

    public BatangView(Context c, AttributeSet a) { super(c, a); }

    void atur(long[] m, long[] k) {
        masuk = m;
        keluar = k;
        setContentDescription("Diagram batang uang masuk dan keluar per bulan");
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float dasar = getHeight() - 24 * d, tinggi = dasar - 4 * d, kolom = getWidth() / 12f;
        long maks = 1;
        for (int i = 0; i < 12; i++) maks = Math.max(maks, Math.max(masuk[i], keluar[i]));
        cat.setTextAlign(Paint.Align.CENTER);
        cat.setTextSize(10 * d);
        cat.setTypeface(getResources().getFont(R.font.sans));
        for (int i = 0; i < 12; i++) {
            float x = i * kolom + kolom * 0.14f, lebar = kolom * 0.35f;
            cat.setColor(getContext().getColor(R.color.batang_masuk));
            c.drawRect(x, dasar - tinggi * masuk[i] / maks, x + lebar, dasar, cat);
            x += lebar + d;
            cat.setColor(getContext().getColor(R.color.batang_keluar));
            c.drawRect(x, dasar - tinggi * keluar[i] / maks, x + lebar, dasar, cat);
            cat.setColor(getContext().getColor(R.color.abu));
            c.drawText(String.valueOf(HURUF.charAt(i)), i * kolom + kolom / 2, dasar + 17 * d, cat);
        }
        cat.setColor(getContext().getColor(R.color.garis));
        c.drawRect(0, dasar, getWidth(), dasar + d, cat);
    }
}
