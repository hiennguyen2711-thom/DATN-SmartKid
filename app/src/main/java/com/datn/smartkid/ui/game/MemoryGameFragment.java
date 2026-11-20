package com.datn.smartkid.ui.game;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.ui.lesson.ShapeView;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Lật thẻ nhớ (kế hoạch mục 3). Chủ đề chọn theo kỹ năng; độ khó theo cấp độ của kỹ năng đó:
 *  - Cấp 1: lưới 2x3 (3 cặp), hai thẻ giống hệt nhau.
 *  - Cấp 2: lưới 3x4 (6 cặp), liên kết đơn giản: số - số chấm, chữ - hình, màu - tên màu, hình - tên hình.
 *  - Cấp 3: lưới 4x4 (8 cặp), liên kết trừu tượng hơn: chữ hoa - chữ thường, phép tính - kết quả,
 *    tên màu / tên hình - đồ vật cùng màu / cùng dạng.
 * Nội dung lấy từ những gì bé đã/đang học. Thẻ sai tự úp lại sau 1 giây. Sao tỉ lệ nghịch với số lượt lật.
 */
public class MemoryGameFragment extends GameBaseFragment {
    private static final int UP = 0, NGUA = 1, DUNG = 2;           // trạng thái một thẻ
    private static final int TEXT = 0, BLOB = 1, SHAPE = 2;        // kiểu mặt thẻ
    private static final long UP_LAI_MS = 1000;                    // kế hoạch: thẻ sai úp lại sau khoảng 1 giây

    /** Mặt của một thẻ. */
    private static final class Mat {
        final int loai;
        final String chu;           // TEXT: chữ/emoji hiển thị
        final float heSo;           // TEXT: cỡ chữ theo cạnh thẻ
        final String ma;            // SHAPE: mã hình
        final int mau;              // BLOB / SHAPE: màu
        Mat(int loai, String chu, float heSo, String ma, int mau) {
            this.loai = loai; this.chu = chu; this.heSo = heSo; this.ma = ma; this.mau = mau;
        }
        static Mat text(String s, float heSo) { return new Mat(TEXT, s, heSo, null, 0); }
        static Mat blob(int mau) { return new Mat(BLOB, null, 0, null, mau); }
        static Mat shape(String ma, int mau) { return new Mat(SHAPE, null, 0, ma, mau); }
    }

    private final Random rd = new Random();
    private FrameLayout khung;
    private ContentStore cs;
    private String ky;
    private int cap, soCap, cot, hang, canh;

    private FrameLayout[] the;
    private TextView[] chuThe;
    private View[] blobThe;
    private ShapeView[] hinhThe;
    private String[] ma;                // hai thẻ cùng mã là một cặp
    private Mat[] mat;
    private boolean[] xong;
    private int dangMo = -1, daTim = 0, luot = 0;
    private boolean khoa = false;       // đang chờ úp thẻ sai: chưa cho lật tiếp

    @Override protected String cauHuongDan() { return "Chọn chủ đề để lật thẻ!"; }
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
        soCap = new int[]{3, 6, 8}[cap - 1];
        cot = new int[]{2, 3, 4}[cap - 1];
        hang = soCap * 2 / cot;

        List<String[]> cacCap = new ArrayList<>();      // mỗi phần tử: {mãCặp}; mặt ở danh sách song song
        List<Mat[]> mats = new ArrayList<>();
        taoCap(cacCap, mats);
        if (mats.size() < 2) { thieuNoiDung(); return; }
        soCap = mats.size();
        hang = (int) Math.ceil(soCap * 2 / (double) cot);

        int n = soCap * 2;
        ma = new String[n];
        mat = new Mat[n];
        List<Integer> thuTu = new ArrayList<>();
        for (int i = 0; i < n; i++) thuTu.add(i);
        Collections.shuffle(thuTu, rd);
        for (int i = 0; i < soCap; i++) {
            ma[thuTu.get(2 * i)] = cacCap.get(i)[0];
            mat[thuTu.get(2 * i)] = mats.get(i)[0];
            ma[thuTu.get(2 * i + 1)] = cacCap.get(i)[0];
            mat[thuTu.get(2 * i + 1)] = mats.get(i)[1];
        }
        xong = new boolean[n];
        the = new FrameLayout[n];
        chuThe = new TextView[n];
        blobThe = new View[n];
        hinhThe = new ShapeView[n];

        khung.removeAllViews();
        binding.tvHuongDan.setText(huongDan());
        tts.speak(huongDan());
        batDauLai();
        dungLuoi(n);
        capNhat();
    }

    private String huongDan() {
        if (cap == 1) return "Tìm hai thẻ giống nhau";
        boolean vua = cap == 2;
        switch (ky) {
            case Constants.CHU:  return vua ? "Ghép chữ với hình" : "Tìm chữ hoa và chữ thường";
            case Constants.SO:   return vua ? "Ghép số với số chấm" : "Ghép phép tính với kết quả";
            case Constants.MAU:  return vua ? "Ghép màu với tên màu" : "Ghép tên màu với đồ vật";
            default:             return vua ? "Ghép hình với tên hình" : "Ghép hình với đồ vật";
        }
    }

    // ------------------------------------------------------------- tạo các cặp thẻ
    /** Lấy đủ soCap nội dung, ưu tiên cái bé đang luyện, rồi tới những cái bé đã biết. */
    private List<String> chonNoiDung(int can) {
        List<String> kho = hs.kho.noiDung(ky, can);
        Set<String> tt = hs.kho.trongTam(ky);
        List<String> uuTien = new ArrayList<>(), con = new ArrayList<>();
        for (String c : kho) (tt.contains(c) ? uuTien : con).add(c);
        Collections.shuffle(uuTien, rd);
        Collections.shuffle(con, rd);
        List<String> kq = new ArrayList<>();
        for (String c : uuTien) if (kq.size() < can) kq.add(c);
        for (String c : con) if (kq.size() < can) kq.add(c);
        return kq;
    }

    private void taoCap(List<String[]> ids, List<Mat[]> mats) {
        if (Constants.CHU.equals(ky)) {
            for (String m : chonNoiDung(soCap)) {
                ContentStore.Chu c = chu(m);
                if (c == null) continue;
                Mat a = Mat.text(c.hoa, 0.5f);
                Mat b = cap == 1 ? Mat.text(c.hoa, 0.5f)
                        : cap == 2 ? Mat.text(c.hinh, 0.5f) : Mat.text(c.thuong, 0.5f);
                them(ids, mats, m, a, b);
            }
        } else if (Constants.SO.equals(ky)) {
            taoCapSo(ids, mats);
        } else if (Constants.MAU.equals(ky)) {
            for (String m : chonNoiDung(soCap)) {
                ContentStore.Mau c = cs.mauTheoMa(m);
                if (c == null) continue;
                int mau = Color.parseColor(c.hex);
                Mat a = cap == 3 ? Mat.text(hoaDau(c.ten), 0.2f) : Mat.blob(mau);
                Mat b = cap == 1 ? Mat.blob(mau)
                        : cap == 2 ? Mat.text(hoaDau(c.ten), 0.2f)
                        : Mat.text(c.vat.get(rd.nextInt(c.vat.size())), 0.5f);
                them(ids, mats, m, a, b);
            }
        } else {
            for (String m : chonNoiDung(soCap)) {
                ContentStore.Hinh h = cs.hinhTheoMa(m);
                if (h == null) continue;
                int mau = Color.parseColor(h.hex);
                Mat a = Mat.shape(m, mau);
                Mat b = cap == 1 ? Mat.shape(m, mau)
                        : cap == 2 ? Mat.text(hoaDau(h.ten), 0.2f)
                        : Mat.text(h.vat.isEmpty() ? "?" : h.vat.get(rd.nextInt(h.vat.size())).e, 0.5f);
                them(ids, mats, m, a, b);
            }
        }
    }

    private void them(List<String[]> ids, List<Mat[]> mats, String id, Mat a, Mat b) {
        ids.add(new String[]{id});
        mats.add(new Mat[]{a, b});
    }

    /** Số: cấp 1 hai thẻ số giống nhau; cấp 2 số - số chấm; cấp 3 phép tính - kết quả. */
    private void taoCapSo(List<String[]> ids, List<Mat[]> mats) {
        Set<Integer> daDung = new HashSet<>();
        if (cap >= 3) {
            // Phép tính lấy từ các bài cộng/trừ bé đã biết; mỗi kết quả chỉ xuất hiện một lần để không bị nhập nhằng
            List<BaiHoc> bai = new ArrayList<>(hs.kho.cauHoiDua(Constants.SO));
            Collections.shuffle(bai, rd);
            for (BaiHoc b : bai) {
                if (ids.size() >= soCap) break;
                if (!"CONG".equals(b.loaiBai) && !"TRU".equals(b.loaiBai)) continue;
                int kq;
                try { kq = Integer.parseInt(b.dapAn); } catch (NumberFormatException e) { continue; }
                if (!daDung.add(kq)) continue;
                String pt = b.cauHoi.replace("= ?", "").replace("-", "−").trim();
                them(ids, mats, "S" + kq, Mat.text(pt, 0.3f), Mat.text(String.valueOf(kq), 0.5f));
            }
        }
        // Chưa đủ cặp (hoặc cấp 1-2): số và số chấm / hai thẻ số giống nhau, dùng các số chưa xuất hiện
        for (String m : chonNoiDung(soCap + daDung.size() + 4)) {
            if (ids.size() >= soCap) break;
            int n;
            try { n = Integer.parseInt(m); } catch (NumberFormatException e) { continue; }
            if (cap >= 2 && n < 1) continue;                    // số chấm của 0 là thẻ trống
            if (!daDung.add(n)) continue;
            Mat a = Mat.text(String.valueOf(n), 0.5f);
            Mat b = cap == 1 ? Mat.text(String.valueOf(n), 0.5f) : chamTron(n);
            them(ids, mats, "S" + n, a, b);
        }
    }

    /** n quả/hình nhỏ xếp thành 1-2 dòng để bé đếm. */
    private Mat chamTron(int n) {
        String vat = cs.soVat.get(n % cs.soVat.size());
        StringBuilder sb = new StringBuilder();
        int dong1 = n > 5 ? (n + 1) / 2 : n;
        for (int i = 0; i < n; i++) {
            if (i == dong1) sb.append('\n');
            sb.append(vat);
        }
        return Mat.text(sb.toString(), n > 5 ? 0.22f : 0.3f);
    }

    private ContentStore.Chu chu(String m) {
        for (ContentStore.Chu c : cs.chu) if (c.ma.equals(m)) return c;
        return null;
    }

    private static String hoaDau(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ------------------------------------------------------------------ dựng lưới
    private void dungLuoi(int n) {
        LinearLayout lop = new LinearLayout(requireContext());
        lop.setOrientation(LinearLayout.VERTICAL);
        lop.setClipChildren(false);          // thẻ phình to khi nảy không bị cắt ở mép
        lop.setClipToPadding(false);
        khung.setClipChildren(false);
        khung.setClipToPadding(false);
        khung.addView(lop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int rongO = rongKhung(khung) / cot - dp(8), caoO = caoKhung(khung) / hang - dp(8);
        canh = Math.max(dp(30), Math.min(rongO, caoO) - dp(10));      // cạnh vùng nội dung trong thẻ

        for (int r = 0; r < hang; r++) {
            LinearLayout h = new LinearLayout(requireContext());
            h.setClipChildren(false);
            lop.addView(h, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int c = 0; c < cot; c++) {
                int i = r * cot + c;
                if (i >= n) {            // ô thừa ở hàng cuối: để trống cho các thẻ còn lại không bị kéo giãn
                    h.addView(new View(requireContext()), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                    continue;
                }
                FrameLayout the1 = new FrameLayout(requireContext());
                the1.setCameraDistance(8000f * getResources().getDisplayMetrics().density);

                TextView t = new TextView(requireContext());
                t.setGravity(Gravity.CENTER);
                t.setTypeface(Fonts.bold(requireContext()));
                t.setIncludeFontPadding(false);
                the1.addView(t, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));

                View blob = new View(requireContext());
                the1.addView(blob, new FrameLayout.LayoutParams(canh * 4 / 5, canh * 4 / 5, Gravity.CENTER));
                ShapeView sv = new ShapeView(requireContext());
                the1.addView(sv, new FrameLayout.LayoutParams(canh * 4 / 5, canh * 4 / 5, Gravity.CENTER));

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                h.addView(the1, lp);
                the[i] = the1; chuThe[i] = t; blobThe[i] = blob; hinhThe[i] = sv;
                mo(i, UP);
                the1.setOnClickListener(v -> lat(i));
            }
        }
    }

    /** Đặt mặt thẻ: úp (dấu ?), ngửa (nội dung) hoặc đã đúng (xanh). Đệm đáy = bóng của thẻ. */
    private void mo(int i, int trangThai) {
        FrameLayout f = the[i];
        f.setBackgroundResource(trangThai == UP ? R.drawable.bg_flip_violet
                : (trangThai == DUNG ? R.drawable.bg_flip_green : R.drawable.bg_flip_white));
        f.setPadding(dp(3), dp(2), dp(3), dp(5 + 2));
        TextView t = chuThe[i];
        View blob = blobThe[i];
        ShapeView sv = hinhThe[i];
        float dpCanh = canh / getResources().getDisplayMetrics().density;
        if (trangThai == UP) {
            t.setVisibility(View.VISIBLE);
            blob.setVisibility(View.GONE);
            sv.setVisibility(View.GONE);
            t.setText("?");
            t.setTextSize(dpCanh * 0.5f);
            t.setTextColor(Color.WHITE);
            t.setShadowLayer(1f, 0f, dp(2), Ui.INK);
            return;
        }
        Mat m = mat[i];
        t.setShadowLayer(0f, 0f, 0f, 0);
        t.setTextColor(Ui.INK);
        t.setVisibility(m.loai == TEXT ? View.VISIBLE : View.GONE);
        blob.setVisibility(m.loai == BLOB ? View.VISIBLE : View.GONE);
        sv.setVisibility(m.loai == SHAPE ? View.VISIBLE : View.GONE);
        if (m.loai == TEXT) {
            t.setText(m.chu);
            t.setTextSize(Math.max(11f, dpCanh * m.heSo));
            t.setMaxLines(2);
        } else if (m.loai == BLOB) {
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(m.mau);
            g.setStroke(dp(3), Ui.INK);
            blob.setBackground(g);
        } else {
            sv.setHinh(m.ma, m.mau);
        }
    }

    /** Xoay thẻ 90 độ, đổi mặt, xoay tiếp 90 độ cho giống lật thẻ thật. */
    private void xoay(int i, int trangThai) {
        View t = the[i];
        t.animate().cancel();
        t.animate().rotationY(90f).setDuration(110).withEndAction(() -> {
            mo(i, trangThai);
            t.setRotationY(-90f);
            t.animate().rotationY(0f).setDuration(110).start();
        }).start();
    }

    private void capNhat() { thongTin("Cặp: " + daTim + "/" + soCap); }

    private void lat(int i) {
        if (khoa || xong[i] || i == dangMo) return;
        xoay(i, NGUA);
        if (dangMo < 0) { dangMo = i; return; }     // thẻ thứ nhất của lượt

        int a = dangMo;                              // thẻ thứ hai: so sánh với thẻ a
        dangMo = -1;
        luot++;
        if (ma[a].equals(ma[i])) {
            xong[a] = xong[i] = true;
            daTim++;
            Sfx.dung();
            khoa = true;                             // đợi thẻ lật xong rồi mới báo đúng
            handler.postDelayed(() -> {
                mo(a, DUNG);
                mo(i, DUNG);
                Anim.pop(the[a]);
                Anim.pop(the[i]);
                khoa = false;
            }, 260);
            capNhat();
            if (daTim == soCap) {
                // Sao tỉ lệ nghịch với số lượt lật: lật càng ít (nhớ tốt) càng nhiều sao
                int sao = luot <= Math.ceil(soCap * 1.75) ? 3 : (luot <= Math.ceil(soCap * 2.75) ? 2 : 1);
                int diem = Math.max(0, 100 - 5 * (luot - soCap));
                tts.speak("Giỏi quá, bé tìm đủ rồi!");
                handler.postDelayed(() -> ketThuc("LAT_THE", diem, sao), 1200);
            }
        } else {
            Sfx.sai();
            khoa = true;
            handler.postDelayed(() -> { xoay(a, UP); xoay(i, UP); }, UP_LAI_MS);
            handler.postDelayed(() -> khoa = false, UP_LAI_MS + 260);
        }
    }
}
