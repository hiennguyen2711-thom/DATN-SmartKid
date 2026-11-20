package com.datn.smartkid.ui.lesson;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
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
 *
 * Dùng cho bài học Tangram (giữ nguyên hành vi cũ) và cho mini game Ghép hình. Mini game gọi setCheDo(cap):
 *  - Cấp 1: mỗi chỗ trống có viền và nền nhạt cùng MÀU của mảnh (gợi ý màu), vùng hít rộng.
 *  - Cấp 2: chỗ trống là bóng xám có viền mảnh phân cách từng mảnh (bớt gợi ý màu).
 *  - Cấp 3: chỉ còn hình bóng xám liền một khối, không viền, vùng hít hẹp hơn.
 *  - Thả sai: mảnh tự bật về khay. Mảnh nhỏ vẫn có vùng chạm tối thiểu 48dp.
 *  - Hai mảnh giống hệt nhau (cùng hình, cùng màu) hít vào chỗ nào của hai mảnh cũng được.
 */
public class TangramView extends View {
    public interface Listener { void onXong(); void onThaSai(); }

    private static final int KIEU_MAC_DINH = 3;       // bài học: bóng xám liền khối, như trước nay

    private static class Manh {
        final int mau;
        final float[] rel;                 // các đỉnh so với góc trên-trái của mảnh (px)
        final Path path = new Path();
        float rong, cao, tx, ty, x, y, hx, hy;
        boolean khoa, dangVe;

        Manh(float[] rel, int mau) {
            this.mau = mau;
            this.rel = rel;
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
    private int kieu = KIEU_MAC_DINH;
    private float banKinhHit = 0.08f;               // theo cạnh hình mẫu
    private boolean traVe = false;                  // thả sai thì mảnh bật về khay
    private final float dp = getResources().getDisplayMetrics().density;

    public TangramView(Context c, AttributeSet a) { super(c, a); }

    public void setListener(Listener l) { listener = l; }

    /** Chế độ mini game theo cấp độ 1..3 (xem mô tả lớp). Gọi trước setPuzzle. */
    public void setCheDo(int cap) {
        cap = Math.max(1, Math.min(3, cap));
        kieu = cap;
        banKinhHit = cap == 1 ? 0.16f : (cap == 2 ? 0.12f : 0.09f);
        traVe = true;
    }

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
        float gap = 12f * dp;
        float x = gap, y = nenY + gap, hang = 0;
        for (Manh k : thuTu) {
            if (x + k.rong > w - gap && x > gap) { x = gap; y += hang + gap; hang = 0; }
            k.x = x;
            k.y = y;
            k.hx = x;
            k.hy = y;
            x += k.rong + gap;
            hang = Math.max(hang, k.cao);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // Chỗ trống (hình bóng đích)
        for (Manh m : ds) {
            canvas.save();
            canvas.translate(m.tx, m.ty);
            if (kieu == 1) {                              // gợi ý màu: nền nhạt + viền cùng màu mảnh
                ve.setStyle(Paint.Style.FILL);
                ve.setColor((m.mau & 0x00FFFFFF) | 0x55000000);
                canvas.drawPath(m.path, ve);
                ve.setStyle(Paint.Style.STROKE);
                ve.setStrokeWidth(3f * dp);
                ve.setStrokeJoin(Paint.Join.ROUND);
                ve.setColor(m.mau);
                canvas.drawPath(m.path, ve);
            } else {
                ve.setStyle(Paint.Style.FILL);
                ve.setColor(Color.parseColor("#DAD5F2"));
                canvas.drawPath(m.path, ve);
                if (kieu == 2) {                          // viền mảnh để thấy ranh giới từng mảnh
                    ve.setStyle(Paint.Style.STROKE);
                    ve.setStrokeWidth(2f * dp);
                    ve.setStrokeJoin(Paint.Join.ROUND);
                    ve.setColor(Color.parseColor("#B9B2E0"));
                    canvas.drawPath(m.path, ve);
                }
            }
            canvas.restore();
        }
        for (Manh m : ds) {
            canvas.save();
            canvas.translate(m.x, m.y);
            if (!m.khoa) {                                    // bóng đổ: mảnh như đang nhấc khỏi mặt giấy
                ve.setStyle(Paint.Style.FILL);
                ve.setColor(0x33000000);
                canvas.save();
                canvas.translate(0, 5f * dp);
                canvas.drawPath(m.path, ve);
                canvas.restore();
            }
            ve.setStyle(Paint.Style.FILL);
            ve.setColor(m.mau);
            canvas.drawPath(m.path, ve);
            ve.setStyle(Paint.Style.STROKE);
            ve.setStrokeWidth(3.5f * dp);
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
                // Vùng chạm tối thiểu 48dp: mảnh nhỏ được nới rộng ra mọi phía để ngón tay bé dễ trúng
                float toiThieu = 48f * dp;
                for (int i = ds.size() - 1; i >= 0; i--) {      // mảnh nằm trên được ưu tiên
                    Manh m = ds.get(i);
                    if (m.khoa || m.dangVe) continue;
                    float exX = Math.max(0f, (toiThieu - m.rong) / 2f);
                    float exY = Math.max(0f, (toiThieu - m.cao) / 2f);
                    float lx = x - m.x, ly = y - m.y;
                    if (lx >= -exX && ly >= -exY && lx <= m.rong + exX && ly <= m.cao + exY) { chon = m; break; }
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
        float bk = banKinhHit * s;
        Manh chiCho = null;                    // mảnh có chỗ trống mà m sẽ vào (thường là chính m)
        if (Math.hypot(m.x - m.tx, m.y - m.ty) < bk) {
            chiCho = m;
        } else {
            // chỗ trống của một mảnh giống hệt chưa vào chỗ cũng dùng được
            for (Manh o : ds) {
                if (o == m || o.khoa || !giongNhau(m, o)) continue;
                if (Math.hypot(m.x - o.tx, m.y - o.ty) < bk) { chiCho = o; break; }
            }
        }
        if (chiCho != null) {
            if (chiCho != m) {                 // đổi chỗ trống cho nhau
                float tx = m.tx, ty = m.ty;
                m.tx = chiCho.tx; m.ty = chiCho.ty;
                chiCho.tx = tx; chiCho.ty = ty;
            }
            m.x = m.tx;
            m.y = m.ty;
            m.khoa = true;
            boolean xong = true;
            for (Manh k : ds) if (!k.khoa) xong = false;
            if (xong && listener != null) listener.onXong();
        } else {
            boolean thaVaoHinh = m.y + m.cao / 2f < nenY;      // thả vào vùng hình mẫu nhưng sai chỗ
            if (thaVaoHinh && listener != null) listener.onThaSai();
            if (traVe) bayVeKhay(m);
        }
    }

    /** Hai mảnh cùng màu và cùng hình dạng (ví dụ hai tay của chú robot). */
    private boolean giongNhau(Manh a, Manh b) {
        if (a.mau != b.mau || a.rel.length != b.rel.length) return false;
        for (int i = 0; i < a.rel.length; i++) if (Math.abs(a.rel[i] - b.rel[i]) > 1f) return false;
        return true;
    }

    /** Mảnh thả sai tự bật về chỗ cũ trong khay. */
    private void bayVeKhay(final Manh m) {
        final float x0 = m.x, y0 = m.y;
        m.dangVe = true;
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(260);
        va.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            m.x = x0 + (m.hx - x0) * t;
            m.y = y0 + (m.hy - y0) * t;
            invalidate();
        });
        va.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                m.x = m.hx;
                m.y = m.hy;
                m.dangVe = false;
                invalidate();
            }
        });
        va.start();
    }
}
