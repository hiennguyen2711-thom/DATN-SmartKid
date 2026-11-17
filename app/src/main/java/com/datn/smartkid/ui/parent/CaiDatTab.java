package com.datn.smartkid.ui.parent;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.local.entity.LichSuHoiThoai;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.PinManager;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Sfx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class CaiDatTab extends ScrollView {
    private final Context ctx;
    private final AppSettings st;
    private final NavController nav;
    private final Runnable khiDoiBe;
    private final int beId;
    private final LinearLayout cot;

    public CaiDatTab(Context c, NavController nav, int beId, Runnable khiDoiBe) {
        super(c);
        this.ctx = c;
        this.st = new AppSettings(c);
        this.beId = beId;
        this.nav = nav;
        this.khiDoiBe = khiDoiBe;
        cot = new LinearLayout(c);
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(10), dp(6), dp(10), dp(10));
        addView(cot);
        build();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void build() {
        cot.removeAllViews();
        tieuDe("⏱ Giới hạn thời gian mỗi ngày");
        hangGioiHan();
        tieuDe("Tính năng");
        congTac("Bật báo cáo AI ", st.aiBaoCao(), st::setAiBaoCao);
        congTac("Trợ lý ảo (câu bé nói sẽ gửi lên máy chủ AI)", st.troLy(), st::setTroLy);
        congTac("Tiếng bíp đúng / sai", st.amThanh(), v -> { st.setAmThanh(v); Sfx.setBat(v); });
        tieuDe("Bảo mật");
        nut("Đổi mã PIN", this::doiPin);
        tieuDe("Trợ lý ảo");
        nut("Xem lịch sử trò chuyện", this::xemLichSu);
        nut("Xóa lịch sử trò chuyện", this::hoiXoaLichSu);
        tieuDe("Hồ sơ bé");
        LinearLayout ds = new LinearLayout(ctx);
        ds.setOrientation(LinearLayout.VERTICAL);
        cot.addView(ds, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        taiDanhSachBe(ds);
    }

    private void tieuDe(String s) {
        TextView t = new TextView(ctx, null, 0, R.style.SK_Text_Label);
        t.setText(s);
        t.setPadding(dp(4), dp(14), dp(4), dp(6));
        cot.addView(t);
    }

    private void hangGioiHan() {
        int[] gt = {15, 30, 45, 60, 0};                  // 0 = không giới hạn
        String[] ten = {"15 phút", "30 phút", "45 phút", "60 phút", "Không giới hạn"};
        HorizontalScrollView cuon = new HorizontalScrollView(ctx);
        cuon.setHorizontalScrollBarEnabled(false);
        LinearLayout hang = new LinearLayout(ctx);
        cuon.addView(hang);
        for (int i = 0; i < gt.length; i++) {
            int g = gt[i];
            TextView c = new TextView(ctx, null, 0, R.style.SK_Text_Label);
            c.setText(ten[i]);
            c.setTextSize(15);
            c.setBackgroundResource(st.gioiHanPhut() == g
                    ? R.drawable.bg_chunk_amber : R.drawable.bg_chunk_white);
            c.setPadding(dp(16), dp(6), dp(16), dp(14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), 0, dp(4), 0);
            hang.addView(c, lp);
            c.setOnClickListener(v -> { st.setGioiHanPhut(g); build(); });
        }
        cot.addView(cuon, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void congTac(String ten, boolean bat, Consumer<Boolean> khiDoi) {
        SwitchCompat sw = new SwitchCompat(ctx);
        sw.setText(ten);
        sw.setTextSize(17);
        sw.setChecked(bat);
        sw.setPadding(dp(8), dp(10), dp(8), dp(10));
        sw.setOnCheckedChangeListener((b, v) -> khiDoi.accept(v));
        cot.addView(sw, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void nut(String ten, Runnable viec) {
        TextView t = new TextView(ctx, null, 0, R.style.SK_Btn_White);
        t.setText(ten);
        t.setTextSize(17);
        t.setOnClickListener(v -> viec.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(2), 0, dp(6));
        cot.addView(t, lp);
    }

    private void doiPin() {
        new AlertDialog.Builder(ctx)
                .setTitle("Đổi mã PIN")
                .setMessage("Mã cũ sẽ bị xóa và bạn tạo mã mới ngay bây giờ.")
                .setPositiveButton("Tiếp tục", (d, w) -> {
                    new PinManager(ctx).xoaPin();
                    nav.navigate(R.id.pinFragment, null,
                            new NavOptions.Builder().setPopUpTo(R.id.phuHuynhFragment, true).build());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void taiDanhSachBe(LinearLayout ds) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        AppDatabase.IO.execute(() -> {
            List<HoSoBe> list = db.hoSoBeDao().tatCaSync();
            post(() -> {
                for (HoSoBe b : list) {
                    LinearLayout hang = new LinearLayout(ctx);
                    hang.setGravity(Gravity.CENTER_VERTICAL);
                    int av = Math.max(0, Math.min(b.avatar, Constants.AVATARS.length - 1));
                    TextView ten = new TextView(ctx, null, 0, R.style.SK_Text_Body);
                    ten.setText(Constants.AVATARS[av] + " " + b.ten);
                    ten.setTextSize(18);
                    hang.addView(ten, new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    TextView xoa = new TextView(ctx, null, 0, R.style.SK_Btn_White);
                    xoa.setText("Xóa");
                    xoa.setTextSize(15);
                    xoa.setOnClickListener(v -> hoiXoa(b));
                    hang.addView(xoa, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    ds.addView(hang, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                }
            });
        });
    }

    private void hoiXoa(HoSoBe b) {
        new AlertDialog.Builder(ctx)
                .setTitle("Xóa hồ sơ " + b.ten + "?")
                .setMessage("Toàn bộ kết quả học, sao và huy hiệu của bé sẽ mất, không khôi phục được.")
                .setPositiveButton("Xóa", (d, w) -> xoa(b))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void xoa(HoSoBe b) {
        SessionManager sm = new SessionManager(ctx);
        boolean laBeHienTai = sm.getCurrentBeId() == b.id;
        AppDatabase db = AppDatabase.getInstance(ctx);
        AppDatabase.IO.execute(() -> {
            db.hoSoBeDao().xoaTheoId(b.id);         // kết quả, huy hiệu, báo cáo... xóa theo (CASCADE)
            post(() -> {
                if (laBeHienTai) {                  // xóa đúng bé đang chơi: quay về chọn hồ sơ
                    sm.setCurrentBeId(-1);
                    nav.navigate(R.id.profileFragment, null,
                            new NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build());
                } else {
                    khiDoiBe.run();
                }
            });
        });
    }
    private void xemLichSu() {
        AppDatabase db = AppDatabase.getInstance(ctx);
        AppDatabase.IO.execute(() -> {
            List<LichSuHoiThoai> ds = db.lichSuHoiThoaiDao().ganNhat(beId, 20);
            Collections.reverse(ds);                      // cũ trước, mới sau
            List<String> dong = new ArrayList<>();
            for (LichSuHoiThoai m : ds) {
                String ai = m.vaiTro.equals("BE") ? "Bé: " : "Trợ lý: ";
                // Nội dung đã bị lọc thì không hiện lại nguyên văn
                dong.add(ai + (m.biLoc ? "[nội dung đã được lọc]" : m.noiDung));
            }
            String sep = System.lineSeparator() + System.lineSeparator();
            String noiDung = dong.isEmpty() ? "Chưa có cuộc trò chuyện nào." : TextUtils.join(sep, dong);
            post(() -> new AlertDialog.Builder(ctx)
                    .setTitle("Lịch sử trò chuyện")
                    .setMessage(noiDung)
                    .setPositiveButton("Đóng", null)
                    .show());
        });
    }

    private void hoiXoaLichSu() {
        new AlertDialog.Builder(ctx)
                .setTitle("Xóa lịch sử trò chuyện?")
                .setMessage("Toàn bộ cuộc trò chuyện của bé với trợ lý sẽ bị xóa.")
                .setPositiveButton("Xóa", (d, w) -> AppDatabase.IO.execute(() ->
                        AppDatabase.getInstance(ctx).lichSuHoiThoaiDao().xoaTheoBe(beId)))
                .setNegativeButton("Hủy", null)
                .show();
    }
}