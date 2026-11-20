package com.datn.smartkid.ui.game;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.ui.lesson.ShapeView;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Bắn bong bóng (kế hoạch mục 1). Bong bóng mang chữ / số / màu / hình theo chủ đề; bé chạm đúng cái được yêu cầu.
 *  - Cấp 1: 2 bong bóng cùng lúc, bay chậm, 3 nội dung. Cấp 2: 4 bong bóng, tốc độ vừa, 5 nội dung.
 *    Cấp 3: 5 bong bóng, nhanh, 6 nội dung và có bong bóng "gây nhiễu" gần giống (B-D, P-Q, 6-7...).
 *  - Nội dung lấy từ những gì bé đã/đang học (KhoNoiDung). Yêu cầu đổi sau mỗi 5-7 giây.
 *  - Chạm đúng +10 điểm, 3 lần đúng liên tiếp +5 điểm thưởng; chạm sai chỉ nhấp nháy, KHÔNG trừ điểm.
 *  - 100 điểm = 1 sao (tối thiểu 1 sao khi chơi xong, tối đa 3). Bé không chạm gì 10 giây: nhân vật đồng hành gợi ý.
 */
public class BubbleGameFragment extends GameBaseFragment {
    private static final int DIEM_MOI_SAO = 100;
    private static final long CHO_GOI_Y_MS = 10_000L;
    private static final int[] PASTEL = {0xFFFF7B7B, 0xFFFFCB3D, 0xFFA58BFF, 0xFF5ED68E, 0xFF6FCBFF};

    // Nhóm nội dung dễ nhầm nhau, dùng làm bong bóng gây nhiễu ở cấp 3
    private static final String[][] DE_NHAM = {
            {"B", "D", "DD"}, {"P", "Q"}, {"M", "N"}, {"O", "OO", "OW"}, {"A", "AW", "AA"},
            {"E", "EE"}, {"U", "UW"}, {"I", "L"},
            {"DO", "CAM", "HONG"}, {"XANH_DUONG", "XANH_LA", "TIM"}, {"DEN", "XAM", "NAU"},
            {"TRON", "BAU_DUC"}, {"VUONG", "CHU_NHAT", "THOI"}, {"TAM_GIAC", "SAO"}, {"TIM", "SAO"}};

    private final Random rd = new Random();
    private final List<View> dangBay = new ArrayList<>();
    private final Set<View> daNo = new HashSet<>();
    private final List<String> noiDung = new ArrayList<>();
    private Set<String> trongTam = new HashSet<>();

    private FrameLayout khung;
    private ContentStore cs;
    private String ky, dich;
    private int cap, soBongToiDa, kichThuoc, tongGiay, conLai, diem = 0, trungLienTiep = 0;
    private long bayMs, lanChamCuoi;
    private boolean chay = false;

    @Override protected String cauHuongDan() { return "Chọn chủ đề để bắn bong bóng!"; }
    @Override protected boolean canHoSo() { return true; }

    @Override
    protected void buildGame(FrameLayout k) {
        khung = k;
        cs = ContentStore.get(requireContext());
        chonChuDe(k, this::batDauChoi);
    }

    private void batDauChoi(String kyNang) {
        ky = kyNang;
        cap = hs.cap(ky);
        // Cấp càng cao càng nhiều bong bóng, bay nhanh hơn, nhiều nội dung để chọn (kế hoạch mục 1)
        soBongToiDa = new int[]{2, 4, 5}[cap - 1];
        bayMs = new long[]{7500, 6000, 4800}[cap - 1];
        kichThuoc = dp(new int[]{88, 80, 72}[cap - 1]);
        tongGiay = new int[]{45, 50, 60}[cap - 1];
        int soNoiDung = new int[]{3, 5, 6}[cap - 1];

        List<String> kho = hs.kho.noiDung(ky, soNoiDung);
        if (kho.size() < 2) { thieuNoiDung(); return; }
        // Ưu tiên nội dung bé đang luyện (bài đang học và các bài vừa làm), phần còn lại lấy trong những gì bé đã biết
        trongTam = hs.kho.trongTam(ky);
        List<String> uuTien = new ArrayList<>(), con = new ArrayList<>();
        for (String c : kho) (trongTam.contains(c) ? uuTien : con).add(c);
        Collections.shuffle(uuTien, rd);
        Collections.shuffle(con, rd);
        for (String c : uuTien) if (noiDung.size() < (soNoiDung + 1) / 2) noiDung.add(c);
        for (String c : con) if (noiDung.size() < soNoiDung) noiDung.add(c);
        for (String c : uuTien) if (noiDung.size() < soNoiDung && !noiDung.contains(c)) noiDung.add(c);

        khung.removeAllViews();
        batDauLai();
        conLai = tongGiay;
        chay = true;
        lanChamCuoi = System.currentTimeMillis();
        doiDich(null);
        capNhat();
        handler.postDelayed(demNguoc, 1000);
        handler.postDelayed(thaBong, 500);
        handler.postDelayed(doiYeuCau, 5000 + rd.nextInt(2001));
    }

    // ------------------------------------------------------------------ yêu cầu
    private void doiDich(String khac) {
        String moi;
        do {
            moi = noiDung.get(rd.nextInt(noiDung.size()));
        } while (moi.equals(khac) && noiDung.size() > 1);
        dich = moi;
        if (binding != null) binding.tvHuongDan.setText("Chạm vào " + tenGoi(dich) + " nhé!");
        tts.speak("Chạm vào " + tenDoc(dich));
    }

    /** Cứ 5-7 giây đổi sang yêu cầu mới. */
    private final Runnable doiYeuCau = new Runnable() {
        @Override public void run() {
            if (!chay) return;
            doiDich(dich);
            handler.postDelayed(this, 5000 + rd.nextInt(2001));
        }
    };

    private String tenGoi(String ma) {
        if (Constants.CHU.equals(ky)) { ContentStore.Chu c = chu(ma); return c == null ? ma : "chữ " + c.hoa; }
        if (Constants.SO.equals(ky)) return "số " + ma;
        if (Constants.MAU.equals(ky)) { ContentStore.Mau m = cs.mauTheoMa(ma); return m == null ? ma : "màu " + m.ten; }
        ContentStore.Hinh h = cs.hinhTheoMa(ma);
        return h == null ? ma : h.ten;
    }

    private String tenDoc(String ma) {
        if (Constants.CHU.equals(ky)) { ContentStore.Chu c = chu(ma); return c == null ? ma : "chữ " + c.doc; }
        return tenGoi(ma);
    }

    private ContentStore.Chu chu(String ma) {
        for (ContentStore.Chu c : cs.chu) if (c.ma.equals(ma)) return c;
        return null;
    }

    // -------------------------------------------------------------- vòng lặp game
    private void capNhat() {
        thongTin(String.format(Locale.US, "%d:%02d  ·  %d điểm", conLai / 60, conLai % 60, diem));
    }

    private final Runnable demNguoc = new Runnable() {
        @Override public void run() {
            if (!chay) return;
            conLai--;
            capNhat();
            if (conLai <= 0) { hetGio(); return; }
            // Bé không chạm bong bóng nào 10 giây: nhân vật đồng hành gợi ý nhẹ (không tính là sai)
            if (System.currentTimeMillis() - lanChamCuoi >= CHO_GOI_Y_MS) {
                lanChamCuoi = System.currentTimeMillis();
                goiY();
            }
            handler.postDelayed(this, 1000);
        }
    };

    /** Mỗi 0,4 giây kiểm tra: còn thiếu bong bóng thì thả thêm, để luôn đủ số bong bóng cùng lúc của cấp. */
    private final Runnable thaBong = new Runnable() {
        @Override public void run() {
            if (!chay) return;
            if (dangBay.size() < soBongToiDa) thaMotBong();
            handler.postDelayed(this, 400);
        }
    };

    /** Bay càng lâu càng nhanh: thời gian bay giảm dần tới 70% khi sắp hết giờ. */
    private long thoiGianBay() {
        float troiQua = 1f - conLai / (float) tongGiay;
        return (long) (bayMs * (1f - 0.3f * troiQua)) + rd.nextInt(600);
    }

    private void thaMotBong() {
        int w = rongKhung(khung), h = caoKhung(khung);
        if (w <= 0) return;
        int pl = khung.getPaddingLeft(), pt = khung.getPaddingTop();

        // Luôn có ít nhất một bong bóng đúng trên màn hình, kẻo bé không có gì để chạm
        boolean coDich = false;
        for (View v : dangBay) if (dich.equals(v.getTag())) { coDich = true; break; }
        String ma;
        if (!coDich || rd.nextInt(100) < 30) {
            ma = dich;
        } else if (cap >= 3 && rd.nextInt(100) < 55) {
            ma = giongNhat(dich);                 // bong bóng gây nhiễu: gần giống nội dung cần chạm
        } else {
            do { ma = noiDung.get(rd.nextInt(noiDung.size())); } while (ma.equals(dich) && noiDung.size() > 1);
        }

        View b = veBong(ma);
        b.setTag(ma);
        // chọn vị trí ngang không trùng các bong bóng còn đang ở thấp
        int x = rd.nextInt(Math.max(1, w - kichThuoc));
        for (int lan = 0; lan < 6; lan++) {
            boolean trung = false;
            for (View o : dangBay) {
                if (o.getY() > pt + h * 0.45f && Math.abs(o.getX() - (pl + x)) < kichThuoc * 0.9f) { trung = true; break; }
            }
            if (!trung) break;
            x = rd.nextInt(Math.max(1, w - kichThuoc));
        }
        khung.addView(b, new FrameLayout.LayoutParams(kichThuoc, kichThuoc));
        b.setX(pl + x);
        b.setY(pt + h);
        dangBay.add(b);

        b.animate().translationY(-kichThuoc)
                .setDuration(thoiGianBay())
                .setInterpolator(new LinearInterpolator())
                .withEndAction(() -> {
                    if (daNo.contains(b)) return;        // đã vỡ do bé chạm: phần hoạt ảnh vỡ tự gỡ view
                    dangBay.remove(b);
                    khung.removeView(b);
                }).start();
        b.setOnClickListener(v -> chamBong(v));
    }

    /** Nội dung dễ nhầm với ma và có trong danh sách chơi; không có thì lấy ngẫu nhiên một nội dung khác. */
    private String giongNhat(String ma) {
        for (String[] nhom : DE_NHAM) {
            if (!Arrays.asList(nhom).contains(ma)) continue;
            List<String> ung = new ArrayList<>();
            for (String x : nhom) if (!x.equals(ma) && noiDung.contains(x)) ung.add(x);
            if (!ung.isEmpty()) return ung.get(rd.nextInt(ung.size()));
        }
        if (Constants.SO.equals(ky)) {                    // số liền kề: 6 và 7, 8 và 9...
            try {
                int n = Integer.parseInt(ma);
                String a = String.valueOf(n + 1), b = String.valueOf(n - 1);
                if (noiDung.contains(a) && (rd.nextBoolean() || !noiDung.contains(b))) return a;
                if (noiDung.contains(b)) return b;
            } catch (NumberFormatException ignored) { }
        }
        String x;
        do { x = noiDung.get(rd.nextInt(noiDung.size())); } while (x.equals(ma) && noiDung.size() > 1);
        return x;
    }

    // ---------------------------------------------------------------- bong bóng
    private View veBong(String ma) {
        FrameLayout b = new FrameLayout(requireContext());
        GradientDrawable nen = new GradientDrawable();
        nen.setShape(GradientDrawable.OVAL);
        nen.setStroke(dp(3), 0xFF33285A);
        int pad = dp(8);

        if (Constants.MAU.equals(ky)) {                   // bong bóng chính là màu cần nhận ra
            ContentStore.Mau m = cs.mauTheoMa(ma);
            nen.setColor(m == null ? Color.GRAY : Color.parseColor(m.hex));
        } else if (Constants.HINH.equals(ky)) {           // hình vẽ trên nền trắng
            nen.setColor(Color.WHITE);
            ContentStore.Hinh h = cs.hinhTheoMa(ma);
            ShapeView sv = new ShapeView(requireContext());
            sv.setHinh(ma, h == null ? Color.GRAY : Color.parseColor(h.hex));
            b.addView(sv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            b.setPadding(pad, pad, pad, pad);
        } else {                                          // chữ hoặc số trên bong bóng màu
            nen.setColor(PASTEL[rd.nextInt(PASTEL.length)]);
            String chuHien = ma;
            if (Constants.CHU.equals(ky)) {
                ContentStore.Chu c = chu(ma);
                // Cấp 3: làm quen cả chữ in hoa lẫn in thường
                if (c != null) chuHien = (cap >= 3 && rd.nextBoolean()) ? c.thuong : c.hoa;
            }
            TextView t = new TextView(requireContext());
            t.setText(chuHien);
            t.setTextSize(32);
            t.setTypeface(Fonts.bold(requireContext()));
            t.setIncludeFontPadding(false);
            t.setTextColor(Color.WHITE);
            t.setShadowLayer(1f, 0f, dp(2), 0xFF33285A);
            t.setGravity(Gravity.CENTER);
            b.addView(t, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        b.setBackground(nen);
        b.setClickable(true);
        return b;
    }

    private void chamBong(View v) {
        if (!chay || daNo.contains(v)) return;
        lanChamCuoi = System.currentTimeMillis();
        String ma = (String) v.getTag();
        if (dich.equals(ma)) {
            daNo.add(v);
            dangBay.remove(v);
            v.setClickable(false);
            diem += 10;
            trungLienTiep++;
            if (trungLienTiep % 3 == 0) diem += 5;        // 3 lần đúng liên tiếp: thưởng thêm 5 điểm
            Sfx.dung();
            v.animate().cancel();
            v.animate().scaleX(1.5f).scaleY(1.5f).alpha(0f).setDuration(200)
                    .withEndAction(() -> khung.removeView(v)).start();
        } else {
            trungLienTiep = 0;                            // sai: không trừ điểm, chỉ nhấp nháy rồi bay tiếp
            Sfx.sai();
            ObjectAnimator.ofFloat(v, View.ALPHA, 1f, 0.3f, 1f, 0.3f, 1f).setDuration(450).start();
        }
        capNhat();
    }

    /** Nhân vật đồng hành hiện ra và bong bóng đúng phồng lên vài nhịp. */
    private void goiY() {
        for (View v : dangBay) {
            if (!dich.equals(v.getTag())) continue;
            ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(v,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.3f, 1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.3f, 1f));
            a.setDuration(600);
            a.setRepeatCount(2);
            a.start();
            break;
        }
        tts.speak("Bé nhìn xem, " + tenGoi(dich) + " ở đây nè!");
        ImageView mascot = Ui.icon(requireContext(), R.drawable.mascot);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(72), dp(72), Gravity.BOTTOM | Gravity.START);
        khung.addView(mascot, lp);
        Anim.popIn(mascot, 0);
        handler.postDelayed(() -> { if (binding != null) khung.removeView(mascot); }, 3000);
    }

    private void hetGio() {
        chay = false;
        handler.removeCallbacksAndMessages(null);
        khung.removeAllViews();
        int sao = Math.max(1, Math.min(3, diem / DIEM_MOI_SAO));
        tts.speak("Hết giờ rồi!");
        final int d = diem;
        handler.postDelayed(() -> ketThuc("BONG", d, sao), 900);
    }
}
