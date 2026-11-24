package com.datn.smartkid.ui.game;

import android.graphics.Color;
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
import com.datn.smartkid.util.CapDo;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.LessonVisuals;
import com.datn.smartkid.util.RaceEngine;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Cuộc đua con vật (kế hoạch mục 4 - Quiz Race).
 *  - Con vật của bé chính là avatar bé đã chọn; ba bạn còn lại do máy điều khiển.
 *  - Câu hỏi lấy từ chính các bài bé đã/đang học ở cả 4 kỹ năng, đúng cấp độ của từng kỹ năng:
 *    cấp 1 nhận diện (2-3 lựa chọn), cấp 2 thêm đếm/so sánh (3-4 lựa chọn), cấp 3 thêm cộng/trừ và tìm quy luật.
 *  - Luật chạy nằm trong RaceEngine: bé đúng thì tiến, sai thì đứng yên; ai chạm đích trước thì thắng và ván kết thúc
 *    ngay; các bạn máy được cân bằng động theo độ chính xác của bé.
 *  - Mọi bé đều nhận 1 sao tham gia; về nhất thưởng thêm. Trả lời sai không bị phạt, chỉ hiện đáp án đúng.
 */
public class RaceGameFragment extends GameBaseFragment {
    private static final int CON_DP = 46, DICH_DP = 40;
    private static final String[] BAN = {"🐻", "🐱", "🦆", "🐰", "🦊", "🐵", "🐧", "🐘", "🐶", "🐼"};
    private static final int[] NEN_NUT = {R.drawable.bg_chunk_sky, R.drawable.bg_chunk_green,
            R.drawable.bg_chunk_amber, R.drawable.bg_chunk_pink};
    private static final String[] MAU_QUY_LUAT = {"🔴", "🔵", "🟡", "🟢", "🟣", "🟠"};

    /** Một câu hỏi đã sẵn sàng hiển thị. */
    private static final class Cau {
        String ky;                 // kỹ năng để dịch nhãn đáp án; null = đáp án là emoji
        String cauHoi, doc;
        String hinh = "";          // dòng emoji phía trên
        String shapeMa;            // có hình vẽ thì khác null
        int shapeMau;
        final List<String> chon = new ArrayList<>();
        String dapAn;
        boolean giuThuTu;          // "Bên trái / Bên phải" giữ nguyên vị trí
    }

    private final Random rd = new Random();
    private final FrameLayout[] duong = new FrameLayout[RaceEngine.SO_THU];
    private final TextView[] thu = new TextView[RaceEngine.SO_THU];
    private LinearLayout hopDapAn;
    private FrameLayout hopHinh;
    private TextView tvHinh;
    private ShapeView shapeHinh;

    private RaceEngine engine;
    private ContentStore cs;
    private String tenBe;
    private Cau cauHienTai;
    private boolean khoa = false;

    private final List<BaiHoc> kho = new ArrayList<>();              // toàn bộ câu hỏi có thể ra
    private final Set<String> daHoi = new HashSet<>();

    @Override protected String cauHuongDan() { return "Trả lời đúng để chạy nhanh nhé!"; }
    @Override protected boolean canHoSo() { return true; }

    @Override
    protected void buildGame(FrameLayout k) {
        cs = ContentStore.get(requireContext());
        for (String ky : CapDo.KY_NANG) kho.addAll(hs.kho.cauHoiDua(ky));
        if (kho.isEmpty()) { thieuNoiDung(); return; }

        int cap = CapDo.kep(hs.capChung);
        engine = new RaceEngine(cap, hs.chinhXac, rd);

        // Con của bé = avatar bé đã chọn; ba bạn là ba con khác
        int av = Math.max(0, Math.min(hs.avatar, Constants.AVATARS.length - 1));
        String conBe = Constants.AVATARS[av];
        tenBe = Constants.AVATAR_TEN[av];
        List<String> ban = new ArrayList<>(Arrays.asList(BAN));
        ban.remove(conBe);
        Collections.shuffle(ban, rd);
        String[] con = {conBe, ban.get(0), ban.get(1), ban.get(2)};

        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Bốn đường đua; cờ đích ở cuối đường
        for (int i = 0; i < RaceEngine.SO_THU; i++) {
            FrameLayout d = new FrameLayout(requireContext());
            d.setBackgroundResource(R.drawable.bg_lane);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            lp.setMargins(0, dp(3), 0, dp(3));
            cot.addView(d, lp);

            TextView co = Ui.emoji(requireContext(), "🏁", 22);
            d.addView(co, new FrameLayout.LayoutParams(dp(DICH_DP), ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.END));
            TextView v = Ui.emoji(requireContext(), con[i], i == 0 ? 32 : 26);   // con của bé to hơn một chút
            d.addView(v, new FrameLayout.LayoutParams(dp(CON_DP), ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.START));
            duong[i] = d;
            thu[i] = v;
        }

        // Hình minh hoạ của câu hỏi (emoji hoặc hình vẽ)
        hopHinh = new FrameLayout(requireContext());
        cot.addView(hopHinh, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tvHinh = Ui.emoji(requireContext(), "", 34);
        hopHinh.addView(tvHinh, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52), Gravity.CENTER));
        shapeHinh = new ShapeView(requireContext());
        hopHinh.addView(shapeHinh, new FrameLayout.LayoutParams(dp(52), dp(52), Gravity.CENTER));

        // Các nút đáp án (dựng lại mỗi câu)
        hopDapAn = new LinearLayout(requireContext());
        hopDapAn.setOrientation(LinearLayout.VERTICAL);
        cot.addView(hopDapAn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tts.speak("Bé là bạn " + tenBe + ". Trả lời đúng để " + tenBe + " chạy nhanh nhé!");
        handler.postDelayed(this::cauMoi, 1800);
        thongTin("Sẵn sàng!");
    }

    // ----------------------------------------------------------------- ra câu hỏi
    private void cauMoi() {
        if (binding == null) return;
        cauHienTai = taoCau();
        hien(cauHienTai);
        khoa = false;
        thongTin(tenBe + "  ·  Câu " + (engine.soCau + 1));
    }

    /** Chọn một câu: kỹ năng bé đang luyện và bài ở đúng cấp được ưu tiên; không lặp lại cho tới khi hết câu. */
    private Cau taoCau() {
        if (CapDo.kep(hs.capChung) >= 3 && rd.nextInt(6) == 0) return cauQuyLuat();

        List<BaiHoc> con = new ArrayList<>();
        for (BaiHoc b : kho) if (!daHoi.contains(b.ma)) con.add(b);
        if (con.isEmpty()) { daHoi.clear(); con.addAll(kho); }

        int tong = 0;
        int[] w = new int[con.size()];
        for (int i = 0; i < con.size(); i++) {
            BaiHoc b = con.get(i);
            w[i] = (b.kyNang.equals(hs.kyDangLuyen) ? 2 : 1) * (b.capDo == hs.cap(b.kyNang) ? 3 : 1);
            tong += w[i];
        }
        int r = rd.nextInt(tong);
        BaiHoc chon = con.get(0);
        for (int i = 0; i < con.size(); i++) {
            r -= w[i];
            if (r < 0) { chon = con.get(i); break; }
        }
        daHoi.add(chon.ma);
        return tuBai(chon);
    }

    private Cau tuBai(BaiHoc b) {
        Cau c = new Cau();
        c.ky = b.kyNang;
        c.cauHoi = b.cauHoi;
        c.doc = b.docLen();
        c.dapAn = b.dapAn;

        if (b.hinh != null && b.hinh.startsWith("shape:")) {
            String[] p = b.hinh.split(":");
            c.shapeMa = p[1];
            c.shapeMau = Color.parseColor(p[2]);
        } else if ("DEM".equals(b.loaiBai)) {
            String vat = (b.hinh == null || b.hinh.isEmpty()) ? "🍎" : b.hinh;
            StringBuilder sb = new StringBuilder();
            try {
                int n = Integer.parseInt(b.dapAn);
                for (int i = 0; i < n; i++) sb.append(vat);
            } catch (NumberFormatException ignored) { }
            c.hinh = sb.toString();
        } else {
            c.hinh = LessonVisuals.hinh(b);
        }

        // Số lựa chọn theo cấp của kỹ năng: cấp 1 có 3, cấp 2-3 có 4 (kế hoạch: cấp 1 chọn 2-3, cấp 2-3 chọn 3-4)
        int can = hs.cap(b.kyNang) <= 1 ? 3 : 4;
        List<String> goc = new ArrayList<>(Arrays.asList(b.luaChon.split(",")));
        c.giuThuTu = b.ma != null && b.ma.startsWith("SO_SS_");
        if (c.giuThuTu) {
            c.chon.addAll(goc);
            return c;
        }
        List<String> nhieu = nhieuTuKho(b);
        if (nhieu == null || nhieu.size() < can - 1) {
            nhieu = new ArrayList<>(goc);
            nhieu.remove(b.dapAn);
            Collections.shuffle(nhieu, rd);
        }
        c.chon.add(b.dapAn);
        for (String x : nhieu) {
            if (c.chon.size() >= can) break;
            if (!c.chon.contains(x)) c.chon.add(x);
        }
        Collections.shuffle(c.chon, rd);
        return c;
    }

    /**
     * Đáp án gây nhiễu lấy trong những gì bé đã biết (bé chưa học chữ Y thì không hiện chữ Y làm đáp án).
     * Chỉ áp dụng cho bài nhận biết chữ / màu / hình; null nếu không áp dụng.
     */
    private List<String> nhieuTuKho(BaiHoc b) {
        String ma = b.ma == null ? "" : b.ma;
        boolean chu = ma.startsWith("CHU_NB_") || ma.startsWith("CHU_HINH_");
        boolean mau = ma.startsWith("MAU_NHAN_");
        boolean hinh = ma.startsWith("HINH_NHAN_");
        if (!chu && !mau && !hinh) return null;

        List<String> biet = hs.kho.noiDung(b.kyNang, 6);
        List<String> r = new ArrayList<>();
        for (String m : biet) {
            String code = m;
            if (chu) {
                code = null;
                for (ContentStore.Chu c : cs.chu) if (c.ma.equals(m)) { code = c.hoa; break; }
            }
            if (code != null && !code.equals(b.dapAn)) r.add(code);
        }
        Collections.shuffle(r, rd);
        return r;
    }

    /** Cấp 3: tìm quy luật, ví dụ 🔴🔵🔴🔵🔴🔵 ❓ → 🔴. */
    private Cau cauQuyLuat() {
        List<String> m = new ArrayList<>(Arrays.asList(MAU_QUY_LUAT));
        Collections.shuffle(m, rd);
        String a = m.get(0), b = m.get(1);
        String[][] mau = {{a, b}, {a, a, b}, {a, b, b}};
        String[] don = mau[rd.nextInt(mau.length)];
        StringBuilder sb = new StringBuilder();
        String dap = "";
        for (int i = 0; i < 7; i++) {
            String s = don[i % don.length];
            if (i < 6) sb.append(s); else dap = s;
        }
        Cau c = new Cau();
        c.ky = null;
        c.cauHoi = "Hình nào đi tiếp?";
        c.doc = "Hình nào sẽ đi tiếp theo?";
        c.hinh = sb + " ❓";
        c.dapAn = dap;
        c.chon.add(dap);
        for (int i = 0; c.chon.size() < 3 && i < m.size(); i++) if (!c.chon.contains(m.get(i))) c.chon.add(m.get(i));
        Collections.shuffle(c.chon, rd);
        return c;
    }

    // ------------------------------------------------------------------ hiển thị
    private void hien(Cau c) {
        binding.tvHuongDan.setText(c.cauHoi);
        tts.speak(c.doc);

        boolean coShape = c.shapeMa != null;
        boolean coHinh = !c.hinh.isEmpty();
        hopHinh.setVisibility(coShape || coHinh ? View.VISIBLE : View.GONE);
        shapeHinh.setVisibility(coShape ? View.VISIBLE : View.GONE);
        tvHinh.setVisibility(coHinh ? View.VISIBLE : View.GONE);
        if (coShape) shapeHinh.setHinh(c.shapeMa, c.shapeMau);
        if (coHinh) {
            tvHinh.setText(c.hinh);
            tvHinh.setTextSize(c.hinh.length() > 14 ? 24 : 34);
        }

        hopDapAn.removeAllViews();
        int n = c.chon.size();
        boolean ngan = true;
        for (String o : c.chon) if (nhan(c, o).length() > 4) ngan = false;
        int soCot = (n <= 3 || ngan) ? n : 2;
        int cao = dp(soCot == n ? 76 : 60);
        LinearLayout hang = null;
        for (int i = 0; i < n; i++) {
            if (i % soCot == 0) {
                hang = new LinearLayout(requireContext());
                hopDapAn.addView(hang, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            String o = c.chon.get(i);
            CharSequence nh = nhan(c, o);
            TextView btn = new TextView(requireContext());
            btn.setText(nh);
            btn.setTypeface(Fonts.bold(requireContext()));
            btn.setTextSize(nh.length() <= 2 ? 36 : (nh.length() <= 6 ? 26 : 17));
            btn.setTextColor(Ui.INK);
            btn.setGravity(Gravity.CENTER);
            btn.setMaxLines(2);
            btn.setPadding(dp(6), 0, dp(6), dp(6));         // chừa phần bóng đáy nút
            btn.setBackgroundResource(NEN_NUT[i % NEN_NUT.length]);
            btn.setClickable(true);
            btn.setTag(o);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, cao, 1f);
            lp.setMargins(dp(4), dp(2), dp(4), dp(2));
            hang.addView(btn, lp);
            btn.setOnClickListener(v -> tra((TextView) v));
        }
    }

    private CharSequence nhan(Cau c, String code) {
        return c.ky == null ? code : LessonVisuals.nhanNut(requireContext(), c.ky, code);
    }

    // ------------------------------------------------------------------- trả lời
    private void tra(TextView v) {
        if (khoa) return;
        khoa = true;
        boolean dung = cauHienTai.dapAn.equals(v.getTag());

        // Đáp án đúng luôn được tô xanh: bé trả lời sai thì thấy ngay đáp án đúng (không bị phạt)
        for (int i = 0; i < hopDapAn.getChildCount(); i++) {
            LinearLayout hang = (LinearLayout) hopDapAn.getChildAt(i);
            for (int j = 0; j < hang.getChildCount(); j++) {
                TextView b = (TextView) hang.getChildAt(j);
                if (cauHienTai.dapAn.equals(b.getTag())) {
                    b.setBackgroundResource(R.drawable.bg_chunk_green);
                    b.setPadding(dp(6), 0, dp(6), dp(6));
                    b.setTextColor(Color.WHITE);
                } else {
                    b.setAlpha(0.45f);
                }
            }
        }
        if (dung) {
            Sfx.dung();
            Anim.pop(v);
            tts.speak("Đúng rồi!");
        } else {
            Sfx.sai();
            tts.speak("Mình cùng xem đáp án nhé!");
        }

        RaceEngine.Luot l = engine.tra(dung);
        chay(l);
        if (l.xong) handler.postDelayed(this::veDich, 1900);
        else handler.postDelayed(this::cauMoi, dung ? 1500 : 2100);
    }

    /** Con của bé chạy trước, rồi ba bạn mới chạy: vị trí = số bước / số bước tới đích × quãng đường. */
    private void chay(RaceEngine.Luot l) {
        for (int i = 0; i < RaceEngine.SO_THU; i++) {
            float quang = Math.max(0, duong[i].getWidth() - thu[i].getWidth() - dp(DICH_DP));
            thu[i].animate().translationX(quang * engine.buoc[i] / engine.dich)
                    .setStartDelay(i == 0 ? 0 : 350).setDuration(600).start();
        }
    }

    private void veDich() {
        int hang = engine.hangCuaBe();
        tts.speak(hang == 1 ? tenBe + " về nhất!" : tenBe + " về hạng " + hang);
        for (int i = 0; i < RaceEngine.SO_THU; i++) {
            if (engine.buoc[i] >= engine.dich) Anim.hop(thu[i]);
        }
        final int sao = engine.sao(), diem = engine.diem();
        handler.postDelayed(() -> ketThuc("DUA", diem, sao), 1100);
    }
}
