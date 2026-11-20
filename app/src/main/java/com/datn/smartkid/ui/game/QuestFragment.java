package com.datn.smartkid.ui.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.repository.GameRepository;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Ngay;
import com.datn.smartkid.util.Ui;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Nhiệm vụ hàng ngày (kế hoạch mục 6).
 *  - Mỗi ngày chọn ngẫu nhiên 3 nhiệm vụ từ ngân hàng nhiệm vụ; ngưỡng theo cấp độ của bé
 *    (cấp 1: học 1 bài, đạt 3 sao...; cấp 2: học 2 bài, đạt 5 sao; cấp 3: học 3 bài, đạt 8 sao, chơi 2 game).
 *  - Danh sách của ngày được lưu lại nên mở lại app trong ngày vẫn là 3 nhiệm vụ đó; qua 0 giờ tự làm mới,
 *    nhiệm vụ chưa xong không cộng dồn và không có thông báo tiêu cực.
 *  - Xong một nhiệm vụ: bé bấm "Nhận" để lấy 1 sao vàng đặc biệt (loại SAO_VANG, tách khỏi sao thường,
 *    dùng để mở huy hiệu hiếm trong màn Huy hiệu).
 *  - Nhận đủ cả 3 nhiệm vụ: mở thêm một hình dán mới cho Xưởng vẽ.
 */
public class QuestFragment extends GameBaseFragment {
    private static final String BAT_KY = "HOC_BAT_KY", CHOI = "CHOI_GAME", SAO = "DAT_SAO";
    private static final String[] NGAN_HANG = {BAT_KY, "HOC_" + Constants.CHU, "HOC_" + Constants.SO,
            "HOC_" + Constants.MAU, "HOC_" + Constants.HINH, CHOI, SAO};

    private SharedPreferences sp;
    private String ngay;
    private int beId, vang;
    private final String[] loai = new String[3];
    private final int[] can = new int[3], co = new int[3];
    private final boolean[] daNhan = new boolean[3];
    private boolean daNhanThuong;
    private String danMoi = null;                      // hình dán vừa mở trong phiên này

    @Override protected String cauHuongDan() { return "Hoàn thành để nhận sao vàng!"; }
    @Override protected boolean canHoSo() { return true; }

    @Override
    protected void buildGame(FrameLayout k) {
        final Context app = requireContext().getApplicationContext();
        sp = app.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
        beId = hs.beId;
        ngay = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        final int cap = Math.max(1, Math.min(3, hs.capChung));
        taoNhiemVuHomNay(cap);

        final AppDatabase db = AppDatabase.getInstance(app);
        final long tu = Ngay.dauNgay();
        // Truy vấn đồng bộ nên phải ở luồng nền, xong mới quay về luồng giao diện để vẽ
        AppDatabase.IO.execute(() -> {
            int[] dem = new int[3];
            for (int i = 0; i < 3; i++) dem[i] = tienDo(db, loai[i], tu);
            int tongVang = db.ketQuaGameDao().tongSaoVang(beId);
            k.post(() -> {
                if (binding == null) return;
                System.arraycopy(dem, 0, co, 0, 3);
                vang = tongVang;
                hienThi(k);
            });
        });
    }

    // ------------------------------------------------------------ chọn nhiệm vụ
    /** Đọc danh sách của hôm nay; chưa có thì bốc ngẫu nhiên 3 nhiệm vụ và lưu lại. */
    private void taoNhiemVuHomNay(int cap) {
        String khoa = "quest_" + beId + "_" + ngay;
        String luu = sp.getString(khoa, null);
        if (luu == null || luu.split(",").length != 3) {
            Random rd = new Random(Long.parseLong(ngay) * 1_000_003L + beId);
            List<String> bank = new ArrayList<>();
            Collections.addAll(bank, NGAN_HANG);
            Collections.shuffle(bank, rd);
            List<String> chon = new ArrayList<>();
            boolean coHocKyNang = false, coBatKy = false;
            for (String l : bank) {
                if (chon.size() == 3) break;
                boolean hocKy = l.startsWith("HOC_") && !l.equals(BAT_KY);
                if ((hocKy && coBatKy) || (l.equals(BAT_KY) && coHocKyNang)) continue;   // tránh hai nhiệm vụ học trùng ý
                chon.add(l);
                coHocKyNang |= hocKy;
                coBatKy |= l.equals(BAT_KY);
            }
            StringBuilder sb = new StringBuilder();
            for (String l : chon) sb.append(sb.length() == 0 ? "" : ",").append(l).append(':').append(nguong(l, cap));
            luu = sb.toString();
            sp.edit().putString(khoa, luu).apply();
        }
        String[] p = luu.split(",");
        for (int i = 0; i < 3; i++) {
            String[] kv = p[i].split(":");
            loai[i] = kv[0];
            can[i] = Integer.parseInt(kv[1]);
            daNhan[i] = sp.getBoolean(khoa + "_" + i, false);
        }
        daNhanThuong = sp.getBoolean(khoa + "_thuong", false);
    }

    /** Ngưỡng theo cấp (kế hoạch): cấp 1 thấp, cấp 3 cao hơn một chút nhưng vẫn làm được trong một buổi học ngắn. */
    private static int nguong(String loai, int cap) {
        if (loai.equals(CHOI)) return new int[]{1, 1, 2}[cap - 1];
        if (loai.equals(SAO)) return new int[]{3, 5, 8}[cap - 1];
        return new int[]{1, 2, 3}[cap - 1];             // học bài (bất kỳ hoặc theo kỹ năng)
    }

    private int tienDo(AppDatabase db, String l, long tu) {
        if (l.equals(BAT_KY)) return db.ketQuaHocDao().soLuotTu(beId, tu);
        if (l.equals(CHOI)) return db.ketQuaGameDao().soLuotTu(beId, tu);
        if (l.equals(SAO)) return db.ketQuaHocDao().saoTu(beId, tu) + db.ketQuaGameDao().saoTu(beId, tu);
        return db.ketQuaHocDao().soBaiTu(beId, l.substring("HOC_".length()), tu);
    }

    private String ten(int i) {
        String l = loai[i];
        int n = can[i];
        if (l.equals(BAT_KY)) return "Học " + n + " bài bất kỳ";
        if (l.equals(CHOI)) return "Chơi " + n + " mini game";
        if (l.equals(SAO)) return "Đạt " + n + " sao trong ngày";
        String ky = l.substring("HOC_".length());
        return "Học " + n + " bài " + Constants.tenKyNang(ky).toLowerCase(new Locale("vi", "VN"));
    }

    // ---------------------------------------------------------------- hiển thị
    private void hienThi(FrameLayout k) {
        k.removeAllViews();
        thongTin(vang + " sao vàng");
        ScrollView cuon = new ScrollView(requireContext());
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(4), dp(4), dp(4), dp(4));
        cuon.addView(cot);
        k.addView(cuon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        for (int i = 0; i < 3; i++) cot.addView(dongNhiemVu(i));

        boolean xongCa3 = daNhan[0] && daNhan[1] && daNhan[2];
        String thongBao;
        if (xongCa3) {
            thongBao = danMoi != null || daNhanThuong
                    ? "Bé hoàn thành cả 3 nhiệm vụ! Có hình dán mới trong Xưởng vẽ."
                    : "Bé hoàn thành cả 3 nhiệm vụ!";
        } else {
            thongBao = "Nhận đủ cả 3 nhiệm vụ để mở hình dán mới cho Xưởng vẽ nhé!";
        }
        LinearLayout hop = Ui.panel(requireContext());
        hop.setGravity(Gravity.CENTER_HORIZONTAL);
        if (danMoi != null) {
            hop.addView(Ui.emoji(requireContext(), danMoi, 44), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        TextView tb = Ui.chu(requireContext(), thongBao, 16, true);
        tb.setGravity(Gravity.CENTER);
        hop.addView(tb, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(4);
        cot.addView(hop, lp);
    }

    private View dongNhiemVu(int i) {
        boolean xong = co[i] >= can[i];
        LinearLayout dong = new LinearLayout(requireContext());
        dong.setGravity(Gravity.CENTER_VERTICAL);
        dong.setBackgroundResource(R.drawable.bg_panel);
        dong.setPadding(dp(14), dp(12), dp(14), dp(12));
        dong.addView(Ui.icon(requireContext(), xong ? R.drawable.ic_check : R.drawable.ic_check_off),
                new LinearLayout.LayoutParams(dp(32), dp(32)));

        TextView t = Ui.chu(requireContext(), ten(i), 17, true);
        t.setMaxLines(2);
        t.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpT.setMargins(dp(12), 0, dp(8), 0);
        dong.addView(t, lpT);

        if (xong && !daNhan[i]) {
            TextView nhan = Ui.nut(requireContext(), "Nhận sao", Ui.XANH, 15);
            nhan.setMinHeight(dp(48));
            nhan.setPadding(dp(12), 0, dp(12), dp(6));
            nhan.setOnClickListener(v -> nhanThuong(i));
            dong.addView(nhan, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            TextView dem = Ui.chu(requireContext(),
                    daNhan[i] ? "Đã nhận" : Math.min(co[i], can[i]) + "/" + can[i], 17, true);
            if (!xong) dem.setTextColor(Ui.INK_SOFT);
            dong.addView(dem, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        dong.setLayoutParams(lp);
        return dong;
    }

    // ------------------------------------------------------------------- nhận thưởng
    private void nhanThuong(int i) {
        if (daNhan[i] || co[i] < can[i]) return;
        String khoa = "quest_" + beId + "_" + ngay;
        daNhan[i] = true;
        sp.edit().putBoolean(khoa + "_" + i, true).apply();
        new GameRepository(requireActivity().getApplication()).luu("SAO_VANG", 0, 1, 0);
        vang++;

        String loi = "Bé nhận được một sao vàng!";
        if (daNhan[0] && daNhan[1] && daNhan[2] && !daNhanThuong) {
            // Đủ cả 3 nhiệm vụ trong ngày: mở thêm một hình dán cho Xưởng vẽ
            daNhanThuong = true;
            int mo = sp.getInt(DrawGameFragment.KHOA_DAN + beId, 0);
            String[] ds = DrawGameFragment.HINH_DAN_THUONG;
            if (mo < ds.length) {
                danMoi = ds[mo];
                sp.edit().putInt(DrawGameFragment.KHOA_DAN + beId, mo + 1).apply();
            }
            sp.edit().putBoolean(khoa + "_thuong", true).apply();
            loi = "Giỏi quá! Bé xong cả ba nhiệm vụ, bé có hình dán mới!";
        }
        tts.speak(loi);
        if (binding != null) hienThi(binding.khung);
    }
}
