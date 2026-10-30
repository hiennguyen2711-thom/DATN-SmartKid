package com.datn.smartkid.ui.lesson;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Vẽ một hình học (tròn, vuông, tam giác...) theo mã, tô màu tùy ý. */
public class ShapeView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vien = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Path path = build("TRON");

    public ShapeView(Context c) { super(c); init(); }
    public ShapeView(Context c, AttributeSet a) { super(c, a); init(); }

    private void init() {
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(Color.parseColor("#FFC93C"));
        vien.setStyle(Paint.Style.STROKE);
        vien.setColor(Color.parseColor("#33285A"));
        vien.setStrokeWidth(0.035f);                 // đơn vị 0..1, được phóng to theo canvas
        vien.setStrokeJoin(Paint.Join.ROUND);
    }

    public void setHinh(String ma, int color) {
        path = build(ma);
        fill.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float s = Math.min(getWidth(), getHeight());
        c.save();
        c.translate((getWidth() - s) / 2f, (getHeight() - s) / 2f);
        c.scale(s, s);
        c.drawPath(path, fill);
        c.drawPath(path, vien);
        c.restore();
    }

    /** Đường viền của hình trong ô vuông 0..1. */
    public static Path build(String ma) {
        Path p = new Path();
        switch (ma) {
            case "VUONG":
                p.addRect(0.1f, 0.1f, 0.9f, 0.9f, Path.Direction.CW);
                break;
            case "CHU_NHAT":
                p.addRect(0.05f, 0.25f, 0.95f, 0.75f, Path.Direction.CW);
                break;
            case "TAM_GIAC":
                p.moveTo(0.5f, 0.1f); p.lineTo(0.92f, 0.88f); p.lineTo(0.08f, 0.88f); p.close();
                break;
            case "BAU_DUC":
                p.addOval(new RectF(0.04f, 0.2f, 0.96f, 0.8f), Path.Direction.CW);
                break;
            case "THOI":
                p.moveTo(0.5f, 0.05f); p.lineTo(0.92f, 0.5f); p.lineTo(0.5f, 0.95f); p.lineTo(0.08f, 0.5f); p.close();
                break;
            case "SAO":
                for (int i = 0; i < 10; i++) {
                    double ang = Math.toRadians(-90 + i * 36);
                    float r = (i % 2 == 0) ? 0.46f : 0.19f;
                    float x = (float) (0.5 + r * Math.cos(ang));
                    float y = (float) (0.53 + r * Math.sin(ang));
                    if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
                }
                p.close();
                break;
            case "TIM":
                p.moveTo(0.5f, 0.88f);
                p.cubicTo(0.12f, 0.60f, 0.02f, 0.30f, 0.22f, 0.16f);
                p.cubicTo(0.36f, 0.06f, 0.48f, 0.16f, 0.5f, 0.28f);
                p.cubicTo(0.52f, 0.16f, 0.64f, 0.06f, 0.78f, 0.16f);
                p.cubicTo(0.98f, 0.30f, 0.88f, 0.60f, 0.5f, 0.88f);
                p.close();
                break;
            default:   // TRON
                p.addCircle(0.5f, 0.5f, 0.42f, Path.Direction.CW);
        }
        return p;
    }
}
