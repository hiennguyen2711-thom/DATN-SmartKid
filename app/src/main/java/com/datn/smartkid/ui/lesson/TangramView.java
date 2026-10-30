package com.datn.smartkid.ui.lesson;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.datn.smartkid.data.content.ContentStore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Ghép hình đọc từ JSON: mỗi mảnh là một đa giác. Bóng xám là vị trí đúng;
 * bé kéo mảnh từ khay bên dưới thả vào bóng, thả gần đúng thì mảnh "hít" vào và khóa lại.
 */
public class TangramView extends View {
    public interface Listener { void onXong(); void onThaSai(); }

    private static class Manh {
        final int mau;
        final Path path = new Path();
        float rong, cao, tx, ty, x, y;
        boolean khoa;

        Manh(float[] rel, int mau) {
            this.mau = mau;
            path.moveTo(rel[0], rel[1]);
            rong = rel[0];
            cao = rel[1];
            for (int i = 2; i + 1 < rel.length; i += 2) {
                path.lineTo(rel[i], rel[i + 1]);
                rong = Math.max(rong, rel[i]);
                cao = Math.max(cao, rel[i + 1]);
            }
            path.close();
        }
    }

    private final List<Manh> ds = new ArrayList<>();
    private final Paint ve = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ContentStore.Puzzle pz;
    private Manh dangKeo;
    private float offX, offY, s, nenY;
    private Listener listener;

    public TangramView(Context c, AttributeSet a) { super(c, a); }

    public void setListener(Listener l) { listener = l; }

    public void setPuzzle(ContentStore.Puzzle p) {
        pz = p;
        dung();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        dung();
    }

    private void dung() {
        ds.clear();
        int w = getWidth(), h = getHeight();
        if (pz == null || w == 0 || h == 0) return;
        s = Math.min(w * 0.8f, h * 0.46f);               // cạnh ô vuông chứa hình mẫu
        float ox = (w - s) / 2f, oy = h * 0.02f;
        nenY = oy + s;

        for (ContentStore.Manh m : pz.manh) {
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
            for (int i = 0; i + 1 < m.p.length; i += 2) {
                minX = Math.min(minX, m.p[i]);
                minY = Math.min(minY, m.p[i + 1]);
            }
            float[] rel = new float[m.p.length];
            for (int i = 0; i + 1 < m.p.length; i += 2) {
                rel[i] = (m.p[i] - minX) * s;
                rel[i + 1] = (m.p[i + 1] - minY) * s;
            }
            Manh k = new Manh(rel, Color.parseColor(m.mau));
            k.tx = ox + minX * s;
            k.ty = oy + minY * s;
            ds.add(k);
        }

        // Khay: xếp lần lượt từ trái sang phải, hết hàng thì xuống hàng
        List<Manh> thuTu = new ArrayList<>(ds);
        Collections.shuffle(thuTu, new Random(pz.ma.hashCode()));
        float gap = 12f * getResources().getDisplayMetrics().density;
        float x = gap, y = nenY + gap, hang = 0;
        for (Manh k : thuTu) {
            if (x + k.rong > w - gap && x > gap) { x = gap; y += hang + gap; hang = 0; }
            k.x = x;
            k.y = y;
            x += k.rong + gap;
            hang = Math.max(hang, k.cao);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        ve.setStyle(Paint.Style.FILL);
        ve.setColor(Color.parseColor("#DAD5F2"));         // bóng đích
        for (Manh m : ds) {
            canvas.save();
            canvas.translate(m.tx, m.ty);
            canvas.drawPath(m.path, ve);
            canvas.restore();
        }
        for (Manh m : ds) {
            canvas.save();
            canvas.translate(m.x, m.y);
            if (!m.khoa) {                                    // bóng đổ: mảnh như đang nhấc khỏi mặt giấy
                ve.setStyle(Paint.Style.FILL);
                ve.setColor(0x33000000);
                canvas.save();
                canvas.translate(0, 5f * getResources().getDisplayMetrics().density);
                canvas.drawPath(m.path, ve);
                canvas.restore();
            }
            ve.setStyle(Paint.Style.FILL);
            ve.setColor(m.mau);
            canvas.drawPath(m.path, ve);
            ve.setStyle(Paint.Style.STROKE);
            ve.setStrokeWidth(3.5f * getResources().getDisplayMetrics().density);
            ve.setStrokeJoin(Paint.Join.ROUND);
            ve.setColor(Color.parseColor("#33285A"));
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
                for (int i = ds.size() - 1; i >= 0; i--) {      // mảnh nằm trên được ưu tiên
                    Manh m = ds.get(i);
                    float lx = x - m.x, ly = y - m.y;
                    if (!m.khoa && lx >= 0 && ly >= 0 && lx <= m.rong && ly <= m.cao) { chon = m; break; }
                }
                if (chon != null) {
                    dangKeo = chon;
                    offX = x - chon.x;
                    offY = y - chon.y;
                    ds.remove(chon);
                    ds.add(chon);                               // đưa mảnh đang kéo lên trên cùng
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
        double kc = Math.hypot(m.x - m.tx, m.y - m.ty);
        if (kc < 0.08f * s) {                                    // đủ gần: hít vào và khóa
            m.x = m.tx;
            m.y = m.ty;
            m.khoa = true;
            boolean xong = true;
            for (Manh k : ds) if (!k.khoa) xong = false;
            if (xong && listener != null) listener.onXong();
        } else if (m.y + m.cao / 2f < nenY && listener != null) {  // thả vào vùng hình mẫu nhưng sai chỗ
            listener.onThaSai();
        }
    }
}
