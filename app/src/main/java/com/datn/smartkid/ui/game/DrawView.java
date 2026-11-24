package com.datn.smartkid.ui.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Bảng vẽ tự do: mỗi lần chạm-kéo-nhấc tay là một nét; ở chế độ hình dán thì chạm là đặt một hình dán. */
public class DrawView extends View {
    private static class Net {
        final Path path = new Path();
        final Paint paint;
        String hinhDan;            // khác null = hình dán (emoji) đặt tại (hx, hy)
        float hx, hy;
        Net(Paint p) { paint = p; }
    }

    private final List<Net> cacNet = new ArrayList<>();
    private final float dp;
    private final Paint paintDan = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int mau = 0xFF33285A;
    private boolean tay = false;
    private float day;                       // độ dày bút (px)
    private String hinhDan = null;           // đang chọn hình dán nào (null = đang vẽ bút)

    public DrawView(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        day = 8 * dp;
        paintDan.setTextAlign(Paint.Align.CENTER);
        paintDan.setTextSize(52 * dp);
        // Nền trắng bo góc, viền tím nhạt; nét vẽ bị cắt theo góc bo
        GradientDrawable nen = new GradientDrawable();
        nen.setColor(Color.WHITE);
        nen.setCornerRadius(18 * dp);
        nen.setStroke(Math.round(3 * dp), 0xFFCFC8F0);
        setBackground(nen);
        setClipToOutline(true);
    }

    public void setMau(int m) { mau = m; tay = false; hinhDan = null; }
    public void batTay() { tay = true; hinhDan = null; }          // tẩy = vẽ bằng màu trắng, nét to gấp 3
    /** Cỡ bút theo dp (kế hoạch: cấp 1 một cỡ bút, từ cấp 2 có thêm cỡ bút thứ hai). */
    public void setCoBut(float dpBut) { day = dpBut * dp; }
    public void chonHinhDan(String emoji) { hinhDan = emoji; tay = false; }
    public boolean trong() { return cacNet.isEmpty(); }
    public int soNet() { return cacNet.size(); }
    public void xoa() { cacNet.clear(); invalidate(); }

    /** Chụp bảng vẽ thành ảnh để lưu. */
    public Bitmap chupAnh() {
        Bitmap b = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(Color.WHITE);                    // ảnh lưu: nền trắng, không có viền bo
        ve(c);
        return b;
    }

    private void ve(Canvas c) {
        for (Net n : cacNet) {
            if (n.hinhDan != null) c.drawText(n.hinhDan, n.hx, n.hy, paintDan);
            else c.drawPath(n.path, n.paint);
        }
    }

    @Override
    protected void onDraw(Canvas c) { ve(c); }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                getParent().requestDisallowInterceptTouchEvent(true);
                if (hinhDan != null) {                      // đặt hình dán, căn giữa tại điểm chạm
                    Net n = new Net(new Paint());
                    n.hinhDan = hinhDan;
                    n.hx = x;
                    n.hy = y + 18 * dp;
                    cacNet.add(n);
                    break;
                }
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
                break;
            }
            case MotionEvent.ACTION_MOVE:
                if (hinhDan == null && !cacNet.isEmpty()) cacNet.get(cacNet.size() - 1).path.lineTo(x, y);
                break;
            default:
                break;
        }
        invalidate();
        return true;
    }
}
