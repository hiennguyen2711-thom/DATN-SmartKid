package com.datn.smartkid.ui.lesson;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.util.Fonts;

import java.util.ArrayList;
import java.util.List;

/**
 * Khung tô theo mẫu. Hai chế độ:
 *  - Tô chữ / tô số : chữ mẫu mờ, bé tô lên theo nét chữ (setChu).
 *  - Tô nét tập viết: nét thẳng, cong, móc, khuyết... vẽ bằng đường dẫn, có chấm xanh báo điểm bắt đầu
 *    và mũi tên báo hướng tô (setNet).
 */
public class TracingView extends View {
    private String chu = "B";
    private ContentStore.NetViet netViet;                            // khác null = chế độ tô nét
    private final List<Path> duong = new ArrayList<>();             // các đoạn nét, theo tọa độ màn hình
    private final List<float[]> diemDau = new ArrayList<>();        // {x, y} điểm bắt đầu mỗi đoạn
    private final List<float[]> diemCuoi = new ArrayList<>();       // {x, y, hướng X, hướng Y} cuối mỗi đoạn

    private final Paint guide = new Paint(Paint.ANTI_ALIAS_FLAG);   // chữ mẫu mờ
    private final Paint net = new Paint(Paint.ANTI_ALIAS_FLAG);     // nét của bé
    private final Paint vienChu = new Paint(Paint.ANTI_ALIAS_FLAG); // viền nét đứt quanh chữ mẫu
    private final Paint bang = new Paint(Paint.ANTI_ALIAS_FLAG);    // dải mờ rộng quanh nét mẫu
    private final Paint truc = new Paint(Paint.ANTI_ALIAS_FLAG);    // đường nét đứt ở giữa dải
    private final Paint cham = new Paint(Paint.ANTI_ALIAS_FLAG);    // chấm bắt đầu, mũi tên
    private final Paint so = new Paint(Paint.ANTI_ALIAS_FLAG);      // số thứ tự đoạn nét
    private final Paint mat = new Paint(Paint.ANTI_ALIAS_FLAG);     // dùng để tính điểm
    private Bitmap bmNet;
    private Canvas cvNet;
    private float lastX, lastY;
    private float dpx;
    private final Rect r = new Rect();
    private final float[] pos = new float[2];

    public TracingView(Context c, AttributeSet a) {
        super(c, a);
        dpx = c.getResources().getDisplayMetrics().density;
        guide.setColor(Color.parseColor("#E3DDFA"));
        guide.setTypeface(Fonts.chuHoc(c));
        vienChu.setStyle(Paint.Style.STROKE);
        vienChu.setColor(Color.parseColor("#9B8FD6"));
        vienChu.setTypeface(Fonts.chuHoc(c));
        vienChu.setStrokeWidth(3.5f * dpx);
        vienChu.setPathEffect(new DashPathEffect(new float[]{16f * dpx, 11f * dpx}, 0));
        net.setColor(Color.parseColor("#FF6B6B"));
        net.setStyle(Paint.Style.STROKE);
        net.setStrokeCap(Paint.Cap.ROUND);
        net.setStrokeJoin(Paint.Join.ROUND);

        bang.setColor(Color.parseColor("#E3DDFA"));
        bang.setStyle(Paint.Style.STROKE);
        bang.setStrokeCap(Paint.Cap.ROUND);
        bang.setStrokeJoin(Paint.Join.ROUND);
        truc.setColor(Color.parseColor("#9B8FD6"));
        truc.setStyle(Paint.Style.STROKE);
        truc.setStrokeCap(Paint.Cap.ROUND);
        truc.setStrokeJoin(Paint.Join.ROUND);
        truc.setStrokeWidth(3.5f * dpx);
        truc.setPathEffect(new DashPathEffect(new float[]{14f * dpx, 10f * dpx}, 0));
        cham.setStyle(Paint.Style.FILL);
        cham.setColor(Color.parseColor("#3FBF6F"));
        so.setColor(Color.WHITE);
        so.setTextAlign(Paint.Align.CENTER);
        so.setTypeface(Fonts.bold(c));
        mat.setStyle(Paint.Style.STROKE);
        mat.setStrokeCap(Paint.Cap.ROUND);
        mat.setStrokeJoin(Paint.Join.ROUND);
        mat.setColor(Color.BLACK);
    }

    /** Chế độ tô chữ cái / chữ số. */
    public void setChu(String s) {
        chu = s;
        netViet = null;
        // Chữ cái (hoa và thường) tô theo kiểu viết tay của vở tập viết; chữ số vẫn dùng kiểu in đậm
        boolean chuCai = !s.isEmpty() && Character.isLetter(s.charAt(0));
        Typeface tf = chuCai ? Fonts.chuViet(getContext()) : Fonts.chuHoc(getContext());
        guide.setTypeface(tf);
        vienChu.setTypeface(tf);
        invalidate();
    }

    /** Chế độ tô nét tập viết (nét thẳng, cong, móc, khuyết...). */
    public void setNet(ContentStore.NetViet n) {
        netViet = n;
        xayDuong();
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
        bang.setStrokeWidth(net.getStrokeWidth() * 1.5f);
        so.setTextSize(Math.min(w, h) * 0.05f);
        xayDuong();
    }

    /** Đổi tọa độ chuẩn hóa 0..1 của nét sang tọa độ màn hình (khung vuông nằm giữa View). */
    private void xayDuong() {
        duong.clear();
        diemDau.clear();
        diemCuoi.clear();
        int w = getWidth(), h = getHeight();
        if (netViet == null || w <= 0 || h <= 0) return;
        float canh = Math.min(w, h) * 0.86f;
        float ox = (w - canh) / 2f, oy = (h - canh) / 2f;
        for (float[] d : netViet.doan) {
            if (d.length < 4) continue;
            Path p = new Path();
            int n = d.length / 2;
            for (int i = 0; i < n; i++) {
                float x = ox + d[2 * i] * canh, y = oy + d[2 * i + 1] * canh;
                if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
            }
            duong.add(p);
            diemDau.add(new float[]{ox + d[0] * canh, oy + d[1] * canh});

            // Hướng ở cuối nét: lấy điểm lùi lại đủ xa để hướng không bị nhiễu
            float ex = ox + d[2 * (n - 1)] * canh, ey = oy + d[2 * (n - 1) + 1] * canh;
            float dx = 0, dy = 0;
            for (int i = n - 2; i >= 0; i--) {
                dx = ex - (ox + d[2 * i] * canh);
                dy = ey - (oy + d[2 * i + 1] * canh);
                if (Math.hypot(dx, dy) > canh * 0.04f) break;
            }
            double len = Math.hypot(dx, dy);
            if (len == 0) { dx = 1; dy = 0; len = 1; }
            diemCuoi.add(new float[]{ex, ey, (float) (dx / len), (float) (dy / len)});
        }
    }

    /** Tính vị trí vẽ để chữ nằm chính giữa View. */
    private void viTri(Paint p) {
        p.getTextBounds(chu, 0, chu.length(), r);
        pos[0] = getWidth() / 2f - r.exactCenterX();
        pos[1] = getHeight() / 2f - r.exactCenterY();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (netViet != null) {
            veNetMau(canvas);
        } else {
            viTri(guide);
            canvas.drawText(chu, pos[0], pos[1], guide);
            canvas.drawText(chu, pos[0], pos[1], vienChu);
        }
        if (bmNet != null) canvas.drawBitmap(bmNet, 0, 0, null);
    }

    private void veNetMau(Canvas canvas) {
        for (Path p : duong) canvas.drawPath(p, bang);
        for (Path p : duong) canvas.drawPath(p, truc);

        float canh = Math.min(getWidth(), getHeight());
        float bk = canh * 0.04f;                              // bán kính chấm bắt đầu
        // Mũi tên ở cuối mỗi đoạn, chỉ hướng tô
        cham.setColor(Color.parseColor("#9B8FD6"));
        for (float[] e : diemCuoi) {
            float ux = e[2], uy = e[3];
            float vx = -uy, vy = ux;                          // vuông góc với hướng
            float dai = bk * 1.9f, rong = bk * 1.3f;
            Path m = new Path();
            m.moveTo(e[0] + ux * dai * 0.6f, e[1] + uy * dai * 0.6f);
            m.lineTo(e[0] - ux * dai * 0.4f + vx * rong, e[1] - uy * dai * 0.4f + vy * rong);
            m.lineTo(e[0] - ux * dai * 0.4f - vx * rong, e[1] - uy * dai * 0.4f - vy * rong);
            m.close();
            canvas.drawPath(m, cham);
        }
        // Chấm xanh ở đầu mỗi đoạn; nếu có nhiều đoạn thì đánh số thứ tự
        cham.setColor(Color.parseColor("#3FBF6F"));
        for (int i = 0; i < diemDau.size(); i++) {
            float[] s = diemDau.get(i);
            canvas.drawCircle(s[0], s[1], bk, cham);
            if (diemDau.size() > 1) {
                canvas.drawText(String.valueOf(i + 1), s[0], s[1] + so.getTextSize() * 0.35f, so);
            }
        }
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

    /** Vẽ vùng cần tô lên bitmap mặt nạ: chữ mẫu, hoặc lõi của nét (rong = dải rộng để đo độ chính xác). */
    private Bitmap taoMat(boolean rong) {
        int w = getWidth(), h = getHeight();
        Bitmap mask = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(mask);
        if (netViet != null) {
            mat.setStrokeWidth(net.getStrokeWidth() * (rong ? 2.6f : 0.7f));
            for (Path p : duong) cv.drawPath(p, mat);
        } else {
            Paint p = new Paint(guide);
            p.setColor(Color.BLACK);
            viTri(p);
            cv.drawText(chu, pos[0], pos[1], p);
        }
        return mask;
    }

    /** Phần trăm diện tích chữ mẫu (hoặc lõi nét mẫu) đã được bé tô trúng (0..100). */
    public int tinhPhanTram() {
        int w = getWidth(), h = getHeight();
        if (bmNet == null || w <= 0 || h <= 0) return 0;

        Bitmap mask = taoMat(false);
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

    /**
     * Chỉ dùng khi tô nét: phần trăm nét bé vẽ nằm trong dải quanh nét mẫu (0..100).
     * Giúp phân biệt tô theo đường với nguệch ngoạc khắp màn hình. Chế độ tô chữ luôn trả 100.
     */
    public int chinhXac() {
        int w = getWidth(), h = getHeight();
        if (netViet == null) return 100;
        if (bmNet == null || w <= 0 || h <= 0) return 0;

        Bitmap mask = taoMat(true);
        int[] m = new int[w * h], u = new int[w * h];
        mask.getPixels(m, 0, w, 0, 0, w, h);
        bmNet.getPixels(u, 0, w, 0, 0, w, h);
        mask.recycle();

        int muc = 0, trong = 0;
        for (int i = 0; i < u.length; i += 3) {
            if ((u[i] >>> 24) > 0) {                        // điểm bé đã vẽ
                muc++;
                if ((m[i] >>> 24) > 128) trong++;           // và nằm trong dải cho phép
            }
        }
        return muc == 0 ? 0 : trong * 100 / muc;
    }
}
