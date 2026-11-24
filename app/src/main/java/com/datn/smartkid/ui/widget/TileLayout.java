package com.datn.smartkid.ui.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.LinearLayout;

/**
 * Thẻ bấm được ở MỌI điểm trong khung (hình, chữ, khoảng trống): layout cha giữ toàn bộ cú chạm,
 * các View con không nhận chạm riêng nên không bao giờ "nuốt" mất lượt bấm.
 */
public class TileLayout extends LinearLayout {
    public TileLayout(Context c) { super(c); }
    public TileLayout(Context c, AttributeSet a) { super(c, a); }
    public TileLayout(Context c, AttributeSet a, int s) { super(c, a, s); }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return true;
    }
}
