package com.datn.smartkid.ui.lesson;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.datn.smartkid.util.Fonts;

public class TracingView extends View {
    private String chu = "B";
    private final Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);   // chữ mẫu mờ
    private final Paint net = new Paint(Paint.ANTI_ALIAS_FLAG);     // nét của bé
    private final Paint vienChu = new Paint(Paint.ANTI_ALIAS_FLAG); // viền nét đứt quanh chữ mẫu
    private Bitmap bmNet;
    private Canvas cvNet;
    private float lastX, lastY;
    private final Rect r = new Rect();
    private final float[] pos = new float[2];

    public TracingView(Context c, AttributeSet a) {
        super(c, a);
        guide.setColor(Color.parseColor("#E3DDFA"));
        guide.setTypeface(Fonts.chuHoc(c));
        vienChu.setStyle(Paint.Style.STROKE);
        vienChu.setColor(Color.parseColor("#9B8FD6"));
        vienChu.setTypeface(Fonts.chuHoc(c));
        vienChu.setStrokeWidth(3.5f * c.getResources().getDisplayMetrics().density);
        vienChu.setPathEffect(new DashPathEffect(new float[]{16f * c.getResources().getDisplayMetrics().density,
                11f * c.getResources().getDisplayMetrics().density}, 0));
        net.setColor(Color.parseColor("#FF6B6B"));
        net.setStyle(Paint.Style.STROKE);
        net.setStrokeCap(Paint.Cap.ROUND);
        net.setStrokeJoin(Paint.Join.ROUND);
    }

    public void setChu(String s) {
        chu = s;
        // Chữ cái (hoa và thường) tô theo kiểu viết tay của vở tập viết; chữ số vẫn dùng kiểu in đậm
        boolean chuCai = !s.isEmpty() && Character.isLetter(s.charAt(0));
        Typeface tf = chuCai ? Fonts.chuViet(getContext()) : Fonts.chuHoc(getContext());
        guide.setTypeface(tf);
        vienChu.setTypeface(tf);
        invalidate();
    }

    public void xoa() {
        if (bmNet != null) bmNet.eraseColor(Color.TRANSPARENT);
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        if (w <= 0 || h <= 0) return;
        bmNet = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        cvNet = new Canvas(bmNet);
        net.setStrokeWidth(Math.min(w, h) * 0.09f);       // nét dày vì ngón tay bé to
        guide.setTextSize(Math.min(w, h) * 1.05f);
        vienChu.setTextSize(guide.getTextSize());
    }

    /** Tính vị trí vẽ để chữ nằm chính giữa View. */
    private void viTri(Paint p) {
        p.getTextBounds(chu, 0, chu.length(), r);
        pos[0] = getWidth() / 2f - r.exactCenterX();
        pos[1] = getHeight() / 2f - r.exactCenterY();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        viTri(guide);
        canvas.drawText(chu, pos[0], pos[1], guide);
        canvas.drawText(chu, pos[0], pos[1], vienChu);
        if (bmNet != null) canvas.drawBitmap(bmNet, 0, 0, null);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (cvNet == null) return false;
        float x = e.getX(), y = e.getY();
        switch (e.getAction()) {
            case MotionEvent.ACTION_DOWN:
                getParent().requestDisallowInterceptTouchEvent(true);
                cvNet.drawPoint(x, y, net);
                break;
            case MotionEvent.ACTION_MOVE:
                cvNet.drawLine(lastX, lastY, x, y, net);
                break;
        }
        lastX = x; lastY = y;
        invalidate();
        return true;
    }

    /** Phần trăm diện tích chữ mẫu đã được bé tô trúng (0..100). */
    public int tinhPhanTram() {
        int w = getWidth(), h = getHeight();
        if (bmNet == null || w <= 0 || h <= 0) return 0;

        Bitmap mask = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Paint p = new Paint(guide);
        p.setColor(Color.BLACK);
        viTri(p);
        new Canvas(mask).drawText(chu, pos[0], pos[1], p);

        int[] m = new int[w * h], u = new int[w * h];
        mask.getPixels(m, 0, w, 0, 0, w, h);
        bmNet.getPixels(u, 0, w, 0, 0, w, h);
        mask.recycle();

        int tong = 0, trung = 0;
        for (int i = 0; i < m.length; i += 3) {            // lấy mẫu 1/3 điểm cho nhanh
            if ((m[i] >>> 24) > 128) {                      // điểm này thuộc chữ mẫu
                tong++;
                if ((u[i] >>> 24) > 0) trung++;             // và bé đã tô lên nó
            }
        }
        return tong == 0 ? 0 : trung * 100 / tong;
    }
}