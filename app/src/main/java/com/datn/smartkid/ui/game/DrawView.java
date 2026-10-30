package com.datn.smartkid.ui.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Bảng vẽ tự do: mỗi lần chạm-kéo-nhấc tay là một nét (Path + Paint riêng). */
public class DrawView extends View {
    private static class Net {
        final Path path = new Path();
        final Paint paint;
        Net(Paint p) { paint = p; }
    }

    private final List<Net> cacNet = new ArrayList<>();
    private final float day;
    private int mau = 0xFF33285A;
    private boolean tay = false;

    public DrawView(Context c) {
        super(c);
        day = 8 * c.getResources().getDisplayMetrics().density;
    }

    public void setMau(int m) { mau = m; tay = false; }
    public void batTay() { tay = true; }                 // tẩy = vẽ bằng màu trắng, nét to gấp 3
    public boolean trong() { return cacNet.isEmpty(); }
    public void xoa() { cacNet.clear(); invalidate(); }

    /** Chụp bảng vẽ thành ảnh để lưu. */
    public Bitmap chupAnh() {
        Bitmap b = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        draw(new Canvas(b));
        return b;
    }

    @Override
    protected void onDraw(Canvas c) {
        c.drawColor(Color.WHITE);
        for (Net n : cacNet) c.drawPath(n.path, n.paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setStrokeWidth(tay ? day * 3 : day);
                p.setColor(tay ? Color.WHITE : mau);
                Net n = new Net(p);
                n.path.moveTo(x, y);
                n.path.lineTo(x + 0.1f, y);          // chạm một chấm cũng ra một chấm tròn
                cacNet.add(n);
                getParent().requestDisallowInterceptTouchEvent(true);
                break;
            }
            case MotionEvent.ACTION_MOVE:
                if (!cacNet.isEmpty()) cacNet.get(cacNet.size() - 1).path.lineTo(x, y);
                break;
            default:
                break;
        }
        invalidate();
        return true;
    }
}