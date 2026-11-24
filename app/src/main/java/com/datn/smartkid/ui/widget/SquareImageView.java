package com.datn.smartkid.ui.widget;

import android.content.Context;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatImageView;

/** ImageView luôn vuông theo chiều rộng: để lưới avatar tự co theo màn hình mà không lệch. */
public class SquareImageView extends AppCompatImageView {
    public SquareImageView(Context c) { super(c); }
    public SquareImageView(Context c, AttributeSet a) { super(c, a); }
    public SquareImageView(Context c, AttributeSet a, int s) { super(c, a, s); }

    @Override
    protected void onMeasure(int w, int h) {
        super.onMeasure(w, w);
        int size = getMeasuredWidth();
        setMeasuredDimension(size, size);
    }
}
