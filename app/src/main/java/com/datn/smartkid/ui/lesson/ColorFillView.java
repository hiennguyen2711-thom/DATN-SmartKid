package com.datn.smartkid.ui.lesson;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.datn.smartkid.data.content.ContentStore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tranh tô màu đọc từ JSON. Mỗi hình trong tranh là một Path; chạm vào hình nào thì tô hình đó.
 * Để biết ngón tay chạm trúng hình nào ta đổi Path thành Region rồi hỏi region.contains(x, y).
 */
public class ColorFillView extends View {
    public interface Listener { void onDoi(int daTo, int tong); }

    private ContentStore.Tranh tranh;
    private final List<Path> hinh = new ArrayList<>();
    private final List<Region> vung = new ArrayList<>();
    private int[] mau = new int[0];
    private int mauChon = Color.parseColor("#F44336");
    private Listener listener;
    private float ox, oy, s;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vien = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint den = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ColorFillView(Context c, AttributeSet a) {
        super(c, a);
        fill.setStyle(Paint.Style.FILL);
        vien.setStyle(Paint.Style.STROKE);
        vien.setColor(Color.parseColor("#33285A"));
        vien.setStrokeCap(Paint.Cap.ROUND);
        vien.setStrokeJoin(Paint.Join.ROUND);
        den.setColor(Color.parseColor("#33285A"));
    }

    public void setTranh(ContentStore.Tranh t) {
        tranh = t;
        mau = new int[t.shapes.size()];
        Arrays.fill(mau, Color.WHITE);
        xay();
        invalidate();
    }

    public void setMau(int c) { mauChon = c; }
    public void setListener(Listener l) { listener = l; }
    public int tong() { return hinh.size(); }

    public int daTo() {
        int n = 0;
        for (int c : mau) if (c != Color.WHITE) n++;
        return n;
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        xay();
    }

    private void xay() {
        hinh.clear();
        vung.clear();
        int w = getWidth(), h = getHeight();
        if (tranh == null || w == 0 || h == 0) return;
        s = Math.min(w, h);
        ox = (w - s) / 2f;
        oy = (h - s) / 2f;
        vien.setStrokeWidth(Math.max(4f, s * 0.012f));
        Region clip = new Region(0, 0, w, h);

        for (ContentStore.Net n : tranh.shapes) {
            float[] v = n.v;
            Path p = new Path();
            switch (n.t) {
                case "oval":
                    p.addOval(new RectF(ox + (v[0] - v[2]) * s, oy + (v[1] - v[3]) * s,
                            ox + (v[0] + v[2]) * s, oy + (v[1] + v[3]) * s), Path.Direction.CW);
                    break;
                case "circle":
                    p.addCircle(ox + v[0] * s, oy + v[1] * s, v[2] * s, Path.Direction.CW);
                    break;
                case "rect":
                    p.addRect(ox + v[0] * s, oy + v[1] * s,
                            ox + (v[0] + v[2]) * s, oy + (v[1] + v[3]) * s, Path.Direction.CW);
                    break;
                default:   // poly
                    p.moveTo(ox + v[0] * s, oy + v[1] * s);
                    for (int i = 2; i + 1 < v.length; i += 2) p.lineTo(ox + v[i] * s, oy + v[i + 1] * s);
                    p.close();
            }
            Region r = new Region();
            r.setPath(p, clip);
            hinh.add(p);
            vung.add(r);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (tranh == null) return;
        for (int i = 0; i < hinh.size(); i++) {
            fill.setColor(mau[i]);
            canvas.drawPath(hinh.get(i), fill);
            canvas.drawPath(hinh.get(i), vien);
        }
        for (ContentStore.Net n : tranh.decor) {          // chân, mắt, tay nắm...
            float[] v = n.v;
            if (n.t.equals("l")) {
                canvas.drawLine(ox + v[0] * s, oy + v[1] * s, ox + v[2] * s, oy + v[3] * s, vien);
            } else {
                canvas.drawCircle(ox + v[0] * s, oy + v[1] * s, v[2] * s, den);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_DOWN) return true;
        for (int i = vung.size() - 1; i >= 0; i--) {         // hình vẽ sau nằm trên nên xét trước
            if (vung.get(i).contains((int) e.getX(), (int) e.getY())) {
                mau[i] = mauChon;
                invalidate();
                if (listener != null) listener.onDoi(daTo(), tong());
                break;
            }
        }
        return true;
    }
}
