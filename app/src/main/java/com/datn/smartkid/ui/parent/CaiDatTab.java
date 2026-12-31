package com.datn.smartkid.ui.parent;

import android.content.Context;
import android.speech.tts.Voice;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.local.entity.LichSuHoiThoai;
import com.datn.smartkid.data.sync.SyncManager;
import com.datn.smartkid.data.repository.KetQuaRepository;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.CapDo;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.PinManager;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.TtsManager;
import com.datn.smartkid.util.Ui;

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
    private TtsManager tts;                          // chỉ dùng để nghe thử giọng; tạo khi màn hiện, hủy khi màn ẩn
    private List<Voice> giongs = new ArrayList<>();
    private TextView tvGiong;

    public CaiDatTab(Context c, NavController nav, int beId, Runnable khiDoiBe) {
        super(c);
        this.ctx = c;
        this.st = new AppSettings(c);
        this.beId = beId;
        this.nav = nav;
        this.khiDoiBe = khiDoiBe;
        setVerticalScrollBarEnabled(false);
        setOverScrollMode(OVER_SCROLL_NEVER);
        cot = new LinearLayout(c);
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(2), 0, dp(2), dp(8));
        addView(cot);
        build();
    }

    private int dp(int v) {
        return Ui.dp(ctx, v);
    }

    /** Tạo bộ đọc khi cần. Trả về null nếu máy không khởi tạo được: màn Cài đặt vẫn dùng bình thường. */
    private TtsManager tts() {
        if (tts == null) {
            try {
                TtsManager t = new TtsManager(ctx);
                tts = t;
                t.khiSanSang(() -> { giongs = t.giongVi(); capNhatTenGiong(); });
            } catch (Exception e) {
                tts = null;
            }
        }
        return tts;
    }

    /** Đọc câu mẫu; apDung = true khi vừa đổi tốc độ hoặc giọng. */
    private void phat(boolean apDung) {
        TtsManager t = tts();
        if (t == null) return;
        if (apDung) t.apDung();
        t.speak(TtsManager.MAU);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        tts();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (tts != null) { tts.shutdown(); tts = null; giongs = new ArrayList<>(); }
    }

    private LinearLayout.LayoutParams rong() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    private void nut(String ten, Runnable viec) {
        TextView n = Ui.nut(ctx, ten, Ui.TRANG, 16);
        LinearLayout.LayoutParams lp = rong();
        lp.bottomMargin = dp(8);
        cot.addView(n, lp);
        n.setOnClickListener(v -> viec.run());
    }

    /**
     * Cấp độ mở sẵn của từng kỹ năng (mặc định theo tuổi; bé học xong cấp trước thì cấp sau tự mở);
     * phụ huynh chạm để mở tay: Dễ -> Vừa -> Khó -> Dễ.
     */
    private void capDoBe() {
        LinearLayout p = Ui.panel(ctx);
        cot.addView(p, rong());
        AppDatabase.IO.execute(() -> {
            final HoSoBe be = AppDatabase.getInstance(ctx).hoSoBeDao().theoIdSync(beId);
            if (be == null) return;
            post(() -> {
                for (String ky : CapDo.KY_NANG) {
                    TextView n = Ui.nut(ctx, "", Ui.TRANG, 16);
                    nhanCap(n, ky, be.capHienTai(ky));
                    LinearLayout.LayoutParams lp = rong();
                    lp.bottomMargin = dp(8);
                    p.addView(n, lp);
                    n.setOnClickListener(v -> {
                        int moi = be.capHienTai(ky) % CapDo.KHO + 1;
                        be.datCap(ky, moi);
                        be.capNhat = System.currentTimeMillis();
                        nhanCap(n, ky, moi);
                        ctx.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE).edit()
                                .putLong(KetQuaRepository.CAP_DOI + beId + "_" + ky, be.capNhat).apply();
                        AppDatabase.IO.execute(() -> {
                            AppDatabase.getInstance(ctx).hoSoBeDao().update(be);
                            SyncManager.lenLich(ctx);
                        });
                    });
                }
            });
        });
    }

    /** Giải thích 3 giai đoạn học để phụ huynh biết cấp nào dành cho độ tuổi nào. */
    private void loTrinhTheoTuoi() {
        LinearLayout p = Ui.panel(ctx);
        cot.addView(p, rong());
        for (int cap = CapDo.DE; cap <= CapDo.KHO; cap++) {
            TextView ten = Ui.chu(ctx, CapDo.tuoiCuaCap(cap) + " · " + CapDo.loTrinh(cap), 16, true);
            p.addView(ten, rong());
            TextView mo = Ui.chu(ctx, CapDo.moTaLoTrinh(cap), 14.5f, false);
            mo.setTextColor(Ui.INK_SOFT);
            LinearLayout.LayoutParams lp = rong();
            lp.topMargin = dp(2);
            lp.bottomMargin = cap == CapDo.KHO ? 0 : dp(12);
            p.addView(mo, lp);
        }
    }

    private void nhanCap(TextView n, String ky, int cap) {
        n.setText(Constants.tenKyNang(ky) + ": Cấp " + cap + " – " + CapDo.ten(cap)
                + " (" + CapDo.tuoiCuaCap(cap) + ")");
    }

    private void build() {
        cot.removeAllViews();
        tieuDe("Giới hạn mỗi ngày (riêng bé đang chọn)");
        luoiGioiHan();

        tieuDe("Lộ trình theo độ tuổi");
        loTrinhTheoTuoi();

        tieuDe("Cấp độ học của bé");
        capDoBe();

        tieuDe("Giọng đọc");
        giongDoc();

        tieuDe("Tính năng");
        LinearLayout tinhNang = Ui.panel(ctx);
        cot.addView(tinhNang, rong());
        congTac(tinhNang, "Bật báo cáo AI", null, st.aiBaoCao(), st::setAiBaoCao, false);
        congTac(tinhNang, "Trợ lý ảo", "Câu bé nói sẽ được gửi lên máy chủ AI",
                st.troLy(), st::setTroLy, true);
        congTac(tinhNang, "Tiếng bíp đúng / sai", null, st.amThanh(),
                v -> { st.setAmThanh(v); Sfx.setBat(v); }, true);

        tieuDe("Tài khoản & sao lưu");
        veDongBo();

        tieuDe("Bảo mật");
        nut("Đổi mã PIN", this::doiPin);
        tieuDe("Trợ lý ảo");
        nut("Xem lịch sử trò chuyện", this::xemLichSu);
        nut("Xóa lịch sử trò chuyện", this::hoiXoaLichSu);
        tieuDe("Hồ sơ bé");
        LinearLayout ds = Ui.panel(ctx);
        cot.addView(ds, rong());
        taiDanhSachBe(ds);
    }

    private void tieuDe(String s) {
        TextView t = Ui.chu(ctx, s, 18, true);
        LinearLayout.LayoutParams lp = rong();
        lp.setMargins(dp(4), dp(16), 0, dp(8));
        cot.addView(t, lp);
    }

    /** Năm mức giới hạn xếp thành lưới 3 cột: hàng trên 3 ô, hàng dưới 1 ô + 1 ô rộng gấp đôi. */
    private void luoiGioiHan() {
        int[] gt = {15, 30, 45, 60, 0};                  // 0 = không giới hạn
        String[] ten = {"15 phút", "30 phút", "45 phút", "60 phút", "Không giới hạn"};
        float[] trongSo = {1, 1, 1, 1, 2};
        LinearLayout[] dong = {new LinearLayout(ctx), new LinearLayout(ctx)};
        for (int i = 0; i < gt.length; i++) {
            int g = gt[i];
            TextView c = Ui.chip(ctx, ten[i], st.gioiHanPhut(beId) == g, 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, trongSo[i]);
            lp.setMargins(dp(3), 0, dp(3), 0);
            dong[i < 3 ? 0 : 1].addView(c, lp);
            c.setOnClickListener(v -> { luuGioiHan(g); build(); });
        }
        for (LinearLayout d : dong) {
            LinearLayout.LayoutParams lp = rong();
            lp.bottomMargin = dp(2);
            cot.addView(d, lp);
        }
    }

    /** Lưu giới hạn cho bé đang chọn, đánh dấu hồ sơ vừa sửa để đồng bộ sang máy khác. */
    private void luuGioiHan(int phut) {
        st.setGioiHanPhut(beId, phut);
        AppDatabase db = AppDatabase.getInstance(ctx);
        AppDatabase.IO.execute(() -> {
            HoSoBe b = db.hoSoBeDao().theoIdSync(beId);
            if (b == null) return;
            b.capNhat = System.currentTimeMillis();
            db.hoSoBeDao().update(b);
            SyncManager.lenLich(ctx);
        });
    }

    /** Giọng đọc: 3 mức tốc độ, nút đổi giọng (bấm là đổi và nghe luôn), nút nghe thử. */
    private void giongDoc() {
        float[] gt = {0.7f, 0.85f, 1.0f};
        String[] ten = {"Nói chậm", "Vừa", "Nói nhanh"};
        LinearLayout dong = new LinearLayout(ctx);
        for (int i = 0; i < gt.length; i++) {
            float g = gt[i];
            TextView c = Ui.chip(ctx, ten[i], Math.abs(st.tocDoDoc() - g) < 0.01f, 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            dong.addView(c, lp);
            c.setOnClickListener(v -> {
                st.setTocDoDoc(g);
                phat(true);                        // nghe ngay ở tốc độ mới
                build();
            });
        }
        LinearLayout.LayoutParams lpDong = rong();
        lpDong.bottomMargin = dp(8);
        cot.addView(dong, lpDong);

        LinearLayout g = Ui.panel(ctx);
        cot.addView(g, rong());
        tvGiong = Ui.chu(ctx, "Đang tải giọng…", 17, true);
        g.addView(tvGiong, rong());
        TextView goiY = Ui.chu(ctx,
                "Muốn có thêm giọng: Cài đặt điện thoại → Chuyển văn bản thành giọng nói.", 13.5f, false);
        goiY.setTextColor(Ui.INK_SOFT);
        LinearLayout.LayoutParams lpY = rong();
        lpY.topMargin = dp(4);
        g.addView(goiY, lpY);

        LinearLayout hang = new LinearLayout(ctx);
        TextView doi = Ui.nut(ctx, "Đổi giọng", Ui.XANH, 16);
        TextView thu = Ui.nut(ctx, "Nghe thử", Ui.TRANG, 16);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = dp(6);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l2.leftMargin = dp(6);
        hang.addView(doi, l1);
        hang.addView(thu, l2);
        LinearLayout.LayoutParams lpH = rong();
        lpH.topMargin = dp(10);
        g.addView(hang, lpH);

        doi.setOnClickListener(v -> doiGiong());
        thu.setOnClickListener(v -> phat(false));
        capNhatTenGiong();
    }

    private int chiSoGiong() {
        String t = st.giongDoc();
        for (int i = 0; i < giongs.size(); i++) if (giongs.get(i).getName().equals(t)) return i;
        return 0;                                      // chưa chọn = giọng đứng đầu danh sách
    }

    private void capNhatTenGiong() {
        if (tvGiong == null) return;
        if (giongs.isEmpty()) { tvGiong.setText("Giọng mặc định của máy"); return; }
        int i = chiSoGiong();
        tvGiong.setText("Giọng " + (i + 1) + "/" + giongs.size()
                + (giongs.get(i).isNetworkConnectionRequired() ? " · cần mạng" : ""));
    }

    private void doiGiong() {
        if (giongs.size() < 2) {
            Toast.makeText(ctx, "Máy chỉ có 1 giọng tiếng Việt. Bạn có thể cài thêm trong cài đặt điện thoại.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        int i = (chiSoGiong() + 1) % giongs.size();
        st.setGiongDoc(giongs.get(i).getName());
        phat(true);
        capNhatTenGiong();
    }

    /** Một dòng công tắc: tên (và chú thích) bên trái, công tắc bên phải; chạm cả dòng để bật/tắt. */
    private void congTac(LinearLayout nhom, String ten, String phu, boolean bat,
                         Consumer<Boolean> khiDoi, boolean coKe) {
        if (coKe) {
            View ke = new View(ctx);
            ke.setBackgroundColor(0xFFDCD6F4);
            nhom.addView(ke, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));
        }
        LinearLayout hang = new LinearLayout(ctx);
        hang.setGravity(Gravity.CENTER_VERTICAL);
        hang.setPadding(0, dp(10), 0, dp(10));

        LinearLayout chu = new LinearLayout(ctx);
        chu.setOrientation(LinearLayout.VERTICAL);
        chu.addView(Ui.chu(ctx, ten, 17, true));
        if (phu != null) {
            TextView p = Ui.chu(ctx, phu, 13.5f, false);
            p.setTextColor(Ui.INK_SOFT);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(2);
            chu.addView(p, lp);
        }
        hang.addView(chu, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // defStyleAttr = 0: không nhận kiểu mặc định của Material, giữ đúng màu công tắc của app
        SwitchCompat sw = new SwitchCompat(ctx, null, 0);
        // Không có kiểu mặc định nên textOn/textOff là null; SwitchCompat.onMeasure vẫn dựng chữ từ chúng và bị NPE.
        // Đặt chuỗi rỗng để đo được bình thường (công tắc không hiện chữ vì showText mặc định là false).
        sw.setTextOn("");
        sw.setTextOff("");
        sw.setThumbResource(R.drawable.sk_switch_thumb);
        sw.setTrackResource(R.drawable.sk_switch_track);
        sw.setChecked(bat);
        sw.setOnCheckedChangeListener((b, v) -> khiDoi.accept(v));
        LinearLayout.LayoutParams lpSw = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSw.leftMargin = dp(12);
        hang.addView(sw, lpSw);

        hang.setOnClickListener(v -> sw.toggle());
        nhom.addView(hang, rong());
    }

    // ------------------------------------------------------------------ tài khoản & đồng bộ
    private boolean dangXuLy = false;

    private void veDongBo() {
        LinearLayout p = Ui.panel(ctx);
        cot.addView(p, rong());
        if (!SyncManager.daDangNhap()) {
            TextView m = Ui.chu(ctx, "Tiến độ của bé hiện chỉ nằm trên máy này. "
                    + "Đăng nhập hoặc tạo tài khoản để sao lưu; đổi sang điện thoại khác, "
                    + "đăng nhập cùng email là có lại toàn bộ.", 15, false);
            m.setTextColor(Ui.INK_SOFT);
            p.addView(m, rong());
            TextView dn = Ui.nut(ctx, "Đăng nhập / Đăng ký", Ui.XANH, 16);
            LinearLayout.LayoutParams lp = rong();
            lp.topMargin = dp(12);
            p.addView(dn, lp);
            dn.setOnClickListener(v ->
                    DangNhapDialog.show(ctx, true, false, this::lamMoiSauDongBo));
            return;
        }
        TextView email = Ui.chu(ctx, SyncManager.email(), 17, true);
        email.setMaxLines(1);
        email.setEllipsize(TextUtils.TruncateAt.END);
        p.addView(email, rong());

        long lan = SyncManager.lanDongBoCuoi(ctx);
        String when = lan == 0 ? "Chưa đồng bộ lần nào"
                : "Đồng bộ lần cuối: " + new java.text.SimpleDateFormat("HH:mm dd/MM/yyyy",
                java.util.Locale.getDefault()).format(new java.util.Date(lan));
        TextView tt = Ui.chu(ctx, when, 13.5f, false);
        tt.setTextColor(Ui.INK_SOFT);
        LinearLayout.LayoutParams lpTt = rong();
        lpTt.topMargin = dp(2);
        p.addView(tt, lpTt);

        LinearLayout hang = new LinearLayout(ctx);
        TextView dongBo = Ui.nut(ctx, "Đồng bộ ngay", Ui.XANH, 16);
        TextView thoat = Ui.nut(ctx, "Đăng xuất", Ui.TRANG, 16);
        LinearLayout.LayoutParams l1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l1.rightMargin = dp(6);
        LinearLayout.LayoutParams l2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        l2.leftMargin = dp(6);
        hang.addView(dongBo, l1);
        hang.addView(thoat, l2);
        LinearLayout.LayoutParams lpH = rong();
        lpH.topMargin = dp(12);
        p.addView(hang, lpH);

        dongBo.setOnClickListener(v -> {
            if (dangXuLy) return;
            dangXuLy = true;
            Toast.makeText(ctx, "Đang đồng bộ…", Toast.LENGTH_SHORT).show();
            SyncManager.dongBo(ctx, (ok, tb) -> {
                dangXuLy = false;
                Toast.makeText(ctx, tb, Toast.LENGTH_LONG).show();
                lamMoiSauDongBo();
            });
        });
        thoat.setOnClickListener(v -> Ui.xacNhan(ctx, "Đăng xuất?",
                "Dữ liệu các bé sẽ được lưu lên tài khoản rồi xóa khỏi máy này. "
                        + "Đăng nhập lại bằng email này là có lại đầy đủ.",
                "Đăng xuất", true, () -> {
                    if (dangXuLy) return;
                    dangXuLy = true;
                    Toast.makeText(ctx, "Đang lưu lần cuối…", Toast.LENGTH_SHORT).show();
                    SyncManager.dangXuat(ctx, (ok, tb) -> {
                        dangXuLy = false;
                        Toast.makeText(ctx, tb, Toast.LENGTH_LONG).show();
                        if (!ok) return;
                        try {                               // máy đã sạch: quay về chọn hồ sơ
                            nav.navigate(R.id.profileFragment, null,
                                    new NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build());
                        } catch (IllegalArgumentException ignored) { }
                    });
                }));
    }

    /** Dữ liệu có thể vừa được kéo về (bé mới, kết quả mới): vẽ lại màn Cài đặt và danh sách bé. */
    private void lamMoiSauDongBo() {
        if (!isAttachedToWindow()) return;
        build();
        khiDoiBe.run();
    }

    private void doiPin() {
        Ui.xacNhan(ctx, "Đổi mã PIN", "Mã cũ sẽ bị xóa và bạn tạo mã mới ngay bây giờ.",
                "Tiếp tục", false, () -> {
                    new PinManager(ctx).xoaPin();
                    nav.navigate(R.id.pinFragment, null,
                            new NavOptions.Builder().setPopUpTo(R.id.phuHuynhFragment, true).build());
                });
    }

    private void taiDanhSachBe(LinearLayout ds) {
        AppDatabase db = AppDatabase.getInstance(ctx);
        AppDatabase.IO.execute(() -> {
            List<HoSoBe> list = db.hoSoBeDao().tatCaSync();
            post(() -> {
                for (int i = 0; i < list.size(); i++) {
                    HoSoBe b = list.get(i);
                    LinearLayout hang = new LinearLayout(ctx);
                    hang.setGravity(Gravity.CENTER_VERTICAL);

                    ImageView av = Ui.icon(ctx, Constants.avatar(b.avatar));
                    hang.addView(av, new LinearLayout.LayoutParams(dp(46), dp(46)));

                    TextView ten = Ui.chu(ctx, b.ten, 18, true);
                    ten.setMaxLines(1);
                    ten.setEllipsize(TextUtils.TruncateAt.END);
                    LinearLayout.LayoutParams lpTen = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    lpTen.setMargins(dp(12), 0, dp(8), 0);
                    hang.addView(ten, lpTen);

                    TextView xoa = Ui.nut(ctx, "Xóa", Ui.DO, 15);
                    xoa.setMinHeight(dp(46));
                    xoa.setPadding(dp(18), 0, dp(18), dp(6));
                    xoa.setOnClickListener(v -> hoiXoa(b));
                    hang.addView(xoa, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                    LinearLayout.LayoutParams lp = rong();
                    lp.bottomMargin = i == list.size() - 1 ? 0 : dp(6);
                    ds.addView(hang, lp);
                }
            });
        });
    }

    private void hoiXoa(HoSoBe b) {
        Ui.xacNhan(ctx, "Xóa hồ sơ " + b.ten + "?",
                "Toàn bộ kết quả học, sao và huy hiệu của bé sẽ mất, không khôi phục được.",
                "Xóa", true, () -> xoa(b));
    }

    private void xoa(HoSoBe b) {
        SessionManager sm = new SessionManager(ctx);
        boolean laBeHienTai = sm.getCurrentBeId() == b.id;
        AppDatabase db = AppDatabase.getInstance(ctx);
        SyncManager.xoaBe(ctx, b.uid);              // máy khác cũng sẽ xóa bé này khi đồng bộ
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
