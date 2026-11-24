package com.datn.smartkid.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Chia nhỏ các mảnh ghép để tăng số mảnh theo cấp độ (kế hoạch: Ghép hình cấp 2 = 6 mảnh, cấp 3 = 8-9 mảnh)
 * mà không cần vẽ thêm hình mới trong noi_dung.json. Mỗi lần chia là cắt đôi mảnh có diện tích lớn nhất:
 *  - hình chữ nhật: cắt đôi theo chiều dài hơn;
 *  - tam giác: cắt theo đường trung tuyến từ đỉnh đối diện cạnh dài nhất;
 *  - tứ giác khác: cắt theo đường chéo dài hơn.
 * Hai nửa cùng màu gốc nhưng nửa sau đậm hơn một chút để bé còn phân biệt được bằng màu sắc.
 */
public final class ChiaManh {
    private ChiaManh() {}

    /** Một mảnh: các đỉnh đã chuẩn hóa 0..1 (x0,y0,x1,y1,...) và màu "#RRGGBB". */
    public static final class Mot {
        public final float[] p;
        public final String mau;
        public Mot(float[] p, String mau) { this.p = p; this.mau = mau; }
    }

    /** Mảnh nhỏ hơn mức này (tính trên hình vuông 1x1) thì không chia nữa để bé còn thấy rõ. */
    private static final float DIEN_TICH_TOI_THIEU = 0.004f;

    /** Chia dần cho tới khi đủ soManh mảnh (hoặc không còn mảnh nào chia được). Không sửa danh sách gốc. */
    public static List<Mot> chiaDen(List<Mot> goc, int soManh) {
        List<Mot> ds = new ArrayList<>(goc);
        for (int lan = 0; lan < 32 && ds.size() < soManh; lan++) {
            int vt = -1;
            float lon = DIEN_TICH_TOI_THIEU;
            for (int i = 0; i < ds.size(); i++) {
                float dt = dienTich(ds.get(i).p);
                if (dt > lon) { lon = dt; vt = i; }
            }
            if (vt < 0) break;
            Mot[] hai = chia(ds.remove(vt));
            ds.add(vt, hai[0]);
            ds.add(vt + 1, hai[1]);
        }
        return ds;
    }

    public static float dienTich(float[] p) {
        int n = p.length / 2;
        double s = 0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            s += (double) p[2 * i] * p[2 * j + 1] - (double) p[2 * j] * p[2 * i + 1];
        }
        return (float) Math.abs(s / 2);
    }

    private static Mot[] chia(Mot m) {
        float[] p = m.p;
        int n = p.length / 2;
        String sang = m.mau, toi = doSang(m.mau, 0.82f);

        if (n == 3) {
            int i = canhDaiNhat(p, n);
            int j = (i + 1) % 3, k = (i + 2) % 3;
            float mx = (p[2 * i] + p[2 * j]) / 2f, my = (p[2 * i + 1] + p[2 * j + 1]) / 2f;
            return new Mot[]{
                    new Mot(new float[]{p[2 * i], p[2 * i + 1], mx, my, p[2 * k], p[2 * k + 1]}, sang),
                    new Mot(new float[]{mx, my, p[2 * j], p[2 * j + 1], p[2 * k], p[2 * k + 1]}, toi)};
        }

        if (n == 4) {
            float minX = p[0], maxX = p[0], minY = p[1], maxY = p[1];
            for (int i = 1; i < 4; i++) {
                minX = Math.min(minX, p[2 * i]); maxX = Math.max(maxX, p[2 * i]);
                minY = Math.min(minY, p[2 * i + 1]); maxY = Math.max(maxY, p[2 * i + 1]);
            }
            if (laChuNhat(p, minX, maxX, minY, maxY)) {
                if (maxX - minX >= maxY - minY) {
                    float g = (minX + maxX) / 2f;
                    return new Mot[]{
                            new Mot(chuNhat(minX, minY, g, maxY), sang),
                            new Mot(chuNhat(g, minY, maxX, maxY), toi)};
                }
                float g = (minY + maxY) / 2f;
                return new Mot[]{
                        new Mot(chuNhat(minX, minY, maxX, g), sang),
                        new Mot(chuNhat(minX, g, maxX, maxY), toi)};
            }
            // tứ giác bất kỳ: cắt theo đường chéo dài hơn
            float d02 = kc(p, 0, 2), d13 = kc(p, 1, 3);
            if (d02 >= d13) {
                return new Mot[]{
                        new Mot(new float[]{p[0], p[1], p[2], p[3], p[4], p[5]}, sang),
                        new Mot(new float[]{p[0], p[1], p[4], p[5], p[6], p[7]}, toi)};
            }
            return new Mot[]{
                    new Mot(new float[]{p[2], p[3], p[4], p[5], p[6], p[7]}, sang),
                    new Mot(new float[]{p[2], p[3], p[6], p[7], p[0], p[1]}, toi)};
        }

        // đa giác lồi nhiều đỉnh: cắt theo đường chéo từ đỉnh 0 tới đỉnh giữa
        int mid = n / 2;
        float[] a = new float[2 * (mid + 1)];
        for (int i = 0; i <= mid; i++) { a[2 * i] = p[2 * i]; a[2 * i + 1] = p[2 * i + 1]; }
        int soB = n - mid + 1;
        float[] b = new float[2 * soB];
        for (int i = 0; i < soB - 1; i++) { b[2 * i] = p[2 * (mid + i)]; b[2 * i + 1] = p[2 * (mid + i) + 1]; }
        b[2 * (soB - 1)] = p[0];
        b[2 * (soB - 1) + 1] = p[1];
        return new Mot[]{new Mot(a, sang), new Mot(b, toi)};
    }

    private static float[] chuNhat(float x0, float y0, float x1, float y1) {
        return new float[]{x0, y0, x1, y0, x1, y1, x0, y1};
    }

    private static boolean laChuNhat(float[] p, float minX, float maxX, float minY, float maxY) {
        final float e = 1e-4f;
        for (int i = 0; i < 4; i++) {
            float x = p[2 * i], y = p[2 * i + 1];
            boolean xOk = Math.abs(x - minX) < e || Math.abs(x - maxX) < e;
            boolean yOk = Math.abs(y - minY) < e || Math.abs(y - maxY) < e;
            if (!xOk || !yOk) return false;
        }
        return true;
    }

    private static int canhDaiNhat(float[] p, int n) {
        int best = 0;
        float lon = -1;
        for (int i = 0; i < n; i++) {
            float d = kc(p, i, (i + 1) % n);
            if (d > lon) { lon = d; best = i; }
        }
        return best;
    }

    private static float kc(float[] p, int a, int b) {
        return (float) Math.hypot(p[2 * a] - p[2 * b], p[2 * a + 1] - p[2 * b + 1]);
    }

    /** Nhân sáng/tối của màu "#RRGGBB" (f < 1 là tối đi). */
    public static String doSang(String hex, float f) {
        try {
            int c = Integer.parseInt(hex.substring(1), 16);
            int r = Math.min(255, Math.round(((c >> 16) & 0xFF) * f));
            int g = Math.min(255, Math.round(((c >> 8) & 0xFF) * f));
            int b = Math.min(255, Math.round((c & 0xFF) * f));
            return String.format(Locale.US, "#%02X%02X%02X", r, g, b);
        } catch (RuntimeException e) {
            return hex;
        }
    }
}
