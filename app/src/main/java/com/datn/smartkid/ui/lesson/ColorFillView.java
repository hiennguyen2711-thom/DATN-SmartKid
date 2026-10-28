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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ColorFillView extends View {
    public interface Listener { void onDoi(int daTo, int tong); }

    private final List<Path> hinh = new ArrayList<>();
    private final List<Region> vung = new ArrayList<>();
    private int[] mau = new int[0];             // màu đã tô của từng phần
    private int mauChon = Color.parseColor("#F44336");
    private Listener listener;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vien = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint den = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float chanX1, chanX2, chanY1, chanY2, matX, matY, matR;

    public ColorFillView(Context c, AttributeSet a) {
        super(c, a);
        fill.setStyle(Paint.Style.FILL);
        vien.setStyle(Paint.Style.STROKE);
        vien.setColor(Color.BLACK);
        vien.setStrokeWidth(8f);
        vien.setStrokeCap(Paint.Cap.ROUND);
        den.setColor(Color.BLACK);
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
        hinh.clear();
        vung.clear();
        float u = Math.min(w, h) * 0.8f;           // đơn vị kích thước
        float bx = w / 2f - u * 0.1f, by = h * 0.5f;

        Path than = new Path();                     // 0: thân
        than.addOval(new RectF(bx - 0.34f * u, by - 0.26f * u, bx + 0.34f * u, by + 0.26f * u), Path.Direction.CW);
        Path canh = new Path();                     // 1: cánh
        canh.addOval(new RectF(bx - 0.30f * u, by - 0.12f * u, bx + 0.06f * u, by + 0.12f * u), Path.Direction.CW);
        Path dau = new Path();                      // 2: đầu
        dau.addCircle(bx + 0.28f * u, by - 0.30f * u, 0.17f * u, Path.Direction.CW);
        Path mo = new Path();                       // 3: mỏ (tam giác)
        mo.moveTo(bx + 0.43f * u, by - 0.36f * u);
        mo.lineTo(bx + 0.43f * u, by - 0.22f * u);
        mo.lineTo(bx + 0.60f * u, by - 0.29f * u);
        mo.close();
        Path mao = new Path();                      // 4: mào
        mao.addCircle(bx + 0.27f * u, by - 0.52f * u, 0.07f * u, Path.Direction.CW);

        hinh.add(than); hinh.add(canh); hinh.add(dau); hinh.add(mo); hinh.add(mao);
        Region clip = new Region(0, 0, w, h);
        for (Path p : hinh) {
            Region r = new Region();
            r.setPath(p, clip);
            vung.add(r);
        }
        if (mau.length != hinh.size()) {            // lần đầu: tất cả màu trắng
            mau = new int[hinh.size()];
            Arrays.fill(mau, Color.WHITE);
        }
        chanX1 = bx - 0.10f * u; chanX2 = bx + 0.10f * u;
        chanY1 = by + 0.26f * u; chanY2 = by + 0.46f * u;
        matX = bx + 0.33f * u; matY = by - 0.34f * u; matR = 0.025f * u;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawLine(chanX1, chanY1, chanX1, chanY2, vien);     // hai chân
        canvas.drawLine(chanX2, chanY1, chanX2, chanY2, vien);
        for (int i = 0; i < hinh.size(); i++) {
            fill.setColor(mau[i]);
            canvas.drawPath(hinh.get(i), fill);
            canvas.drawPath(hinh.get(i), vien);
        }
        canvas.drawCircle(matX, matY, matR, den);                   // con mắt
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() != MotionEvent.ACTION_DOWN) return true;
        // duyệt từ hình vẽ sau (nằm trên) về trước để chọn đúng hình trên cùng
        for (int i = vung.size() - 1; i >= 0; i--) {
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
