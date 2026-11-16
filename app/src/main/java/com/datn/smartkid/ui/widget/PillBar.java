package com.datn.smartkid.ui.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Thanh tiến độ hình viên thuốc, viền mực, cùng phong cách nút nổi của app. */
public class PillBar extends View {
    private static final int NEN = 0xFFECE8FF, MUC = 0xFF33285A;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final float vien;
    private int mau = 0xFF5ED68E;
    private float hienTai = 0f;          // 0..100: phần đang vẽ
    private ValueAnimator anim;

    public PillBar(Context c) {
        super(c);
        vien = 2.5f * c.getResources().getDisplayMetrics().density;
    }

    public void setMau(int m) {
        mau = m;
        invalidate();
    }

    /** Chạy từ 0 tới giá trị cần hiện (0..100). */
    public void chayToi(int phanTram) {
        if (anim != null) anim.cancel();
        final float dich = Math.max(0, Math.min(100, phanTram));
        anim = ValueAnimator.ofFloat(0f, dich);
        anim.setDuration(700);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a -> {
            hienTai = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (anim != null) anim.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float nua = vien / 2f;
        r.set(nua, nua, w - nua, h - nua);
        float bk = r.height() / 2f;

        p.setStyle(Paint.Style.FILL);
        p.setColor(NEN);
        c.drawRoundRect(r, bk, bk, p);

        if (hienTai > 0f) {
            float cao = h - 2 * vien;                       // phần chạy nằm lọt trong viền
            float rong = Math.max(cao, (w - 2 * vien) * hienTai / 100f);
            r.set(vien, vien, vien + rong, h - vien);
            p.setColor(mau);
            c.drawRoundRect(r, cao / 2f, cao / 2f, p);
        }

        r.set(nua, nua, w - nua, h - nua);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(vien);
        p.setColor(MUC);
        c.drawRoundRect(r, bk, bk, p);
    }
}
