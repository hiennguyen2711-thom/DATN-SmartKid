package com.datn.smartkid.ui.lesson;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class TangramView extends View {
    public interface Listener { void onXong(); void onThaSai(); }

    private static class Manh {
        final float[] pts;               // các đỉnh (x,y,x,y,...) so với góc trên-trái mảnh
        final int mau;
        final Path path = new Path();
        float rong, cao, tx, ty, x, y;   // kích thước, vị trí đích, vị trí hiện tại
        boolean khoa;

        Manh(float[] pts, int mau) {
            this.pts = pts;
            this.mau = mau;
            path.moveTo(pts[0], pts[1]);
            for (int i = 2; i < pts.length; i += 2) {
                path.lineTo(pts[i], pts[i + 1]);
                rong = Math.max(rong, pts[i]);
                cao = Math.max(cao, pts[i + 1]);
            }
            path.close();
            rong = Math.max(rong, pts[0]);
            cao = Math.max(cao, pts[1]);
        }
    }

    private final List<Manh> ds = new ArrayList<>();
    private final Paint ve = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Manh dangKeo;
    private float offX, offY, u, nenY;
    private Listener listener;

    public TangramView(Context c, AttributeSet a) { super(c, a); }

    public void setListener(Listener l) { listener = l; }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        if (!ds.isEmpty()) return;               // chỉ dựng một lần
        u = Math.min(w / 5f, h / 7f);
        nenY = h * 0.52f;                        // đường đáy của ngôi nhà
        float cx = w / 2f;

        Manh than = new Manh(new float[]{0, 0, 2 * u, 0, 2 * u, 2 * u, 0, 2 * u}, Color.parseColor("#FFB74D"));
        than.tx = cx - u;            than.ty = nenY - 2 * u;
        than.x = w * 0.05f;          than.y = h * 0.70f;

        Manh mai = new Manh(new float[]{0, 1.2f * u, 2.4f * u, 1.2f * u, 1.2f * u, 0}, Color.parseColor("#E57373"));
        mai.tx = cx - 1.2f * u;      mai.ty = nenY - 2 * u - 1.2f * u;
        mai.x = w * 0.36f;           mai.y = h * 0.82f;

        Manh cua = new Manh(new float[]{0, 0, 0.7f * u, 0, 0.7f * u, 1.1f * u, 0, 1.1f * u}, Color.parseColor("#795548"));
        cua.tx = cx - 0.35f * u;     cua.ty = nenY - 1.1f * u;
        cua.x = w * 0.86f;           cua.y = h * 0.74f;

        ds.add(than); ds.add(mai); ds.add(cua);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        ve.setStyle(Paint.Style.FILL);
        ve.setColor(Color.parseColor("#E4E4E4"));          // bóng đích
        for (Manh m : ds) {
            canvas.save();
            canvas.translate(m.tx, m.ty);
            canvas.drawPath(m.path, ve);
            canvas.restore();
        }
        for (Manh m : ds) {                                // các mảnh
            canvas.save();
            canvas.translate(m.x, m.y);
            ve.setStyle(Paint.Style.FILL);
            ve.setColor(m.mau);
            canvas.drawPath(m.path, ve);
            ve.setStyle(Paint.Style.STROKE);
            ve.setStrokeWidth(4f);
            ve.setColor(Color.BLACK);
            canvas.drawPath(m.path, ve);
            canvas.restore();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                Manh chon = null;
                for (int i = ds.size() - 1; i >= 0; i--) {     // mảnh nằm trên được ưu tiên
                    Manh m = ds.get(i);
                    float lx = x - m.x, ly = y - m.y;
                    if (!m.khoa && lx >= 0 && ly >= 0 && lx <= m.rong && ly <= m.cao) { chon = m; break; }
                }
                if (chon != null) {
                    dangKeo = chon;
                    offX = x - chon.x;
                    offY = y - chon.y;
                    ds.remove(chon);
                    ds.add(chon);                             // đưa mảnh đang kéo lên trên cùng
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (dangKeo != null) { dangKeo.x = x - offX; dangKeo.y = y - offY; }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (dangKeo != null) { thaManh(dangKeo); dangKeo = null; }
                break;
        }
        invalidate();
        return true;
    }

    private void thaManh(Manh m) {
        double khoangCach = Math.hypot(m.x - m.tx, m.y - m.ty);
        if (khoangCach < 0.5f * u) {                         // đủ gần: hít vào và khóa
            m.x = m.tx; m.y = m.ty; m.khoa = true;
            boolean xong = true;
            for (Manh k : ds) if (!k.khoa) xong = false;
            if (xong && listener != null) listener.onXong();
        } else if (m.y < nenY && listener != null) {         // thả vào vùng ngôi nhà nhưng sai chỗ
            listener.onThaSai();
        }
    }
}
