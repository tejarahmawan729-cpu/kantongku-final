package com.projek.kantongku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

/** Diagram donat pengeluaran per kantong. */
public class DonatView extends View {
    private final Paint cat = new Paint(Paint.ANTI_ALIAS_FLAG);
    private long[] nilai = new long[0];
    private String[] warna = new String[0];
    private String tengah = "0";

    public DonatView(Context c, AttributeSet a) { super(c, a); }

    void atur(long[] n, String[] w, String teks) {
        nilai = n;
        warna = w;
        tengah = teks;
        setContentDescription("Pengeluaran " + teks);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density;
        float sisi = Math.min(getWidth(), getHeight()), tebal = sisi * 0.14f, p = tebal / 2;
        cat.setStyle(Paint.Style.STROKE);
        cat.setStrokeWidth(tebal);
        long total = 0;
        for (long n : nilai) total += n;
        if (total == 0) {
            cat.setColor(getContext().getColor(R.color.jalur));
            c.drawOval(p, p, sisi - p, sisi - p, cat);
        } else {
            float mulai = -90;
            for (int i = 0; i < nilai.length; i++) {
                float sudut = 360f * nilai[i] / total;
                cat.setColor(Color.parseColor(warna[i]));
                c.drawArc(p, p, sisi - p, sisi - p, mulai, sudut, false, cat);
                mulai += sudut;
            }
        }
        cat.setStyle(Paint.Style.FILL);
        cat.setTextAlign(Paint.Align.CENTER);
        Typeface huruf = getResources().getFont(R.font.sans);
        cat.setTypeface(Typeface.create(huruf, Typeface.BOLD));
        cat.setTextSize(16 * d);
        cat.setColor(getContext().getColor(R.color.teks));
        c.drawText(tengah, sisi / 2, sisi / 2 - 3 * d, cat);
        cat.setTypeface(huruf);
        cat.setTextSize(10 * d);
        cat.setColor(getContext().getColor(R.color.abu));
        c.drawText("keluar", sisi / 2, sisi / 2 + 15 * d, cat);
    }
}
