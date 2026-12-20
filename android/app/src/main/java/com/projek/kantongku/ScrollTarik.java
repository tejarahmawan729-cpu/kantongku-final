package com.projek.kantongku;

import android.content.Context;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.widget.ScrollView;

/** ScrollView dengan "tarik ke bawah untuk memuat ulang". Tidak mengganggu gulir biasa. */
public class ScrollTarik extends ScrollView {
    interface Pendengar { void segarkan(); }

    private Pendengar pendengar;
    private float awalY = -1;
    private boolean sudahPicu;

    public ScrollTarik(Context c) { super(c); }
    public ScrollTarik(Context c, AttributeSet a) { super(c, a); }
    public ScrollTarik(Context c, AttributeSet a, int gaya) { super(c, a, gaya); }

    void setPendengar(Pendengar p) { pendengar = p; }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                awalY = getScrollY() == 0 ? e.getY() : -1;
                sudahPicu = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (getScrollY() > 0) { awalY = -1; break; }
                if (awalY < 0) { awalY = e.getY(); break; }
                float jarak = 90 * getResources().getDisplayMetrics().density;
                if (!sudahPicu && e.getY() - awalY > jarak) {
                    sudahPicu = true;
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (pendengar != null) pendengar.segarkan();
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                awalY = -1;
                sudahPicu = false;
                break;
            default:
                break;
        }
        return super.dispatchTouchEvent(e);   // tidak menelan sentuhan
    }
}
