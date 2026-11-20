package com.datn.smartkid.ui.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.repository.GameRepository;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Ui;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Xưởng vẽ sáng tạo (kế hoạch mục 5). Không chấm đúng/sai. Công cụ mở khóa theo cấp độ chung của bé:
 *  - Cấp 1: 6 màu cơ bản, 1 cỡ bút. Cấp 2: thêm 4 màu pha và cỡ bút thứ hai.
 *  - Cấp 3: bảng màu đầy đủ (16 màu) và hình dán trang trí.
 *  - Hình dán đặc biệt nhận từ Nhiệm vụ hàng ngày dùng được ở mọi cấp.
 * Lưu tranh vào Bộ sưu tập của bé (xem lại bằng nút "Tranh"); mỗi ngày chỉ 1 sao khích lệ cho lần lưu đầu tiên.
 * Lưu xong vẫn ở lại vẽ tiếp; thoát khi chưa lưu thì hỏi lại để khỏi mất tranh.
 */
public class DrawGameFragment extends GameBaseFragment {
    private static final int[] CO_BAN = {0xFF33285A, 0xFFFF7B7B, 0xFFFFCB3D, 0xFF5ED68E, 0xFF6FCBFF, 0xFFA58BFF};
    private static final int[] PHA = {0xFFFF9800, 0xFFF48FB1, 0xFF795548, 0xFF9E9E9E};
    private static final int[] DAY_DU = {0xFFD32F2F, 0xFF1976D2, 0xFF2E7D32, 0xFFCDDC39, 0xFF7B1FA2, 0xFF26C6DA};
    public static final String[] HINH_DAN = {"⭐", "❤️", "🌈", "🌸", "🐱", "🐶", "🦋", "☀️"};
    /** Hình dán đặc biệt: mỗi ngày hoàn thành đủ 3 nhiệm vụ mở thêm một hình (xem QuestFragment). */
    public static final String[] HINH_DAN_THUONG = {"🦄", "🐉", "🚀", "👑", "🧁", "🎈", "🦕", "🐳"};
    public static final String KHOA_DAN = "sticker_thuong_";

    private final List<Integer> mau = new ArrayList<>();
    private final List<String> dan = new ArrayList<>();
    private final List<View> chamMau = new ArrayList<>();
    private final List<TextView> chamDan = new ArrayList<>();
    private DrawView ve;
    private TextView nutTay, nutBut;
    private FrameLayout khung;
    private int cap, soNetDaLuu = 0;
    private boolean butTo = false;
    private View lopBoSuuTap;

    @Override protected String cauHuongDan() { return "Vẽ thật đẹp nhé!"; }
    @Override protected boolean canHoSo() { return true; }

    @Override
    protected void khiThoat() {
        if (lopBoSuuTap != null) { dongBoSuuTap(); return; }
        if (ve != null && ve.soNet() > soNetDaLuu) {
            Ui.xacNhan(requireContext(), "Thoát khỏi xưởng vẽ?",
                    "Tranh chưa lưu sẽ bị mất đó. Bé muốn thoát thật không?", "Thoát", true,
                    () -> NavHostFragment.findNavController(this).popBackStack());
        } else {
            NavHostFragment.findNavController(this).popBackStack();
        }
    }

    @Override
    protected void buildGame(FrameLayout k) {
        khung = k;
        cap = Math.max(1, Math.min(3, hs.capChung));
        // nút Back của máy cũng phải hỏi lại khi chưa lưu
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override public void handleOnBackPressed() { khiThoat(); }
                });

        for (int c : CO_BAN) mau.add(c);
        if (cap >= 2) for (int c : PHA) mau.add(c);
        if (cap >= 3) {
            for (int c : DAY_DU) mau.add(c);
            dan.addAll(Arrays.asList(HINH_DAN));
        }
        int moKhoa = requireContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE)
                .getInt(KHOA_DAN + hs.beId, 0);
        for (int i = 0; i < Math.min(moKhoa, HINH_DAN_THUONG.length); i++) dan.add(HINH_DAN_THUONG[i]);

        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ve = new DrawView(requireContext());
        LinearLayout.LayoutParams lpVe = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lpVe.setMargins(0, 0, 0, dp(6));
        cot.addView(ve, lpVe);

        cot.addView(hangCuon(taoHangMau()));
        if (!dan.isEmpty()) cot.addView(hangCuon(taoHangDan()));

        // Hàng nút: Tẩy, Xóa, (Bút), Lưu, Tranh
        LinearLayout hangNut = new LinearLayout(requireContext());
        cot.addView(hangNut, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        nutTay = nut("Tẩy", Ui.TRANG);
        nutTay.setOnClickListener(v -> batTay());
        TextView xoa = nut("Xóa", Ui.TRANG);
        xoa.setOnClickListener(v -> { ve.xoa(); soNetDaLuu = 0; });
        TextView luu = nut("Lưu", Ui.XANH);
        luu.setOnClickListener(v -> luu());
        TextView tranh = nut("Tranh", Ui.VANG);
        tranh.setOnClickListener(v -> moBoSuuTap());
        hangNut.addView(nutTay, lpNut());
        hangNut.addView(xoa, lpNut());
        if (cap >= 2) {                                    // cỡ bút thứ hai mở từ cấp 2
            nutBut = nut("Bút to", Ui.TRANG);
            nutBut.setOnClickListener(v -> doiCoBut());
            hangNut.addView(nutBut, lpNut());
        }
        hangNut.addView(luu, lpNut());
        hangNut.addView(tranh, lpNut());

        chonMau(0);
        thongTin("Xưởng vẽ");
    }

    private HorizontalScrollView hangCuon(LinearLayout noiDung) {
        HorizontalScrollView h = new HorizontalScrollView(requireContext());
        h.setHorizontalScrollBarEnabled(false);
        h.setFillViewport(true);                            // ít chấm thì vẫn canh giữa
        h.addView(noiDung, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return h;
    }

    private LinearLayout taoHangMau() {
        LinearLayout hang = new LinearLayout(requireContext());
        hang.setGravity(Gravity.CENTER);
        for (int i = 0; i < mau.size(); i++) {
            int vt = i;
            View c = new View(requireContext());
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(mau.get(i));
            g.setStroke(dp(3), 0xFF33285A);
            c.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(40), dp(40));
            lp.setMargins(dp(6), dp(5), dp(6), dp(5));
            hang.addView(c, lp);
            c.setOnClickListener(v -> chonMau(vt));
            chamMau.add(c);
        }
        return hang;
    }

    private LinearLayout taoHangDan() {
        LinearLayout hang = new LinearLayout(requireContext());
        hang.setGravity(Gravity.CENTER);
        for (int i = 0; i < dan.size(); i++) {
            int vt = i;
            TextView t = Ui.emoji(requireContext(), dan.get(i), 28);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
            lp.setMargins(dp(2), 0, dp(2), 0);
            hang.addView(t, lp);
            t.setOnClickListener(v -> chonDan(vt));
            chamDan.add(t);
        }
        return hang;
    }

    private TextView nut(String chu, int loai) {
        TextView n = Ui.nut(requireContext(), chu, loai, 15);
        n.setPadding(dp(4), 0, dp(4), dp(6));              // nút hẹp để đủ chỗ cho 4-5 nút trên một hàng
        return n;
    }

    private LinearLayout.LayoutParams lpNut() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(3), dp(2), dp(3), dp(2));
        return lp;
    }

    private void chonMau(int vt) {
        ve.setMau(mau.get(vt));
        for (int i = 0; i < chamMau.size(); i++) {
            chamMau.get(i).animate().scaleX(i == vt ? 1.25f : 1f).scaleY(i == vt ? 1.25f : 1f)
                    .setDuration(120).start();
        }
        tatDan();
        if (nutTay != null) Ui.doiNen(nutTay, R.drawable.bg_pill_white);
    }

    private void chonDan(int vt) {
        ve.chonHinhDan(dan.get(vt));
        for (int i = 0; i < chamDan.size(); i++) {
            chamDan.get(i).animate().scaleX(i == vt ? 1.3f : 1f).scaleY(i == vt ? 1.3f : 1f)
                    .setDuration(120).start();
        }
        for (View c : chamMau) c.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
        Ui.doiNen(nutTay, R.drawable.bg_pill_white);
    }

    private void tatDan() {
        for (TextView t : chamDan) t.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
    }

    private void batTay() {
        ve.batTay();
        for (View c : chamMau) c.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
        tatDan();
        Ui.doiNen(nutTay, R.drawable.bg_pill_amber);       // nút Tẩy sáng vàng khi đang tẩy
    }

    private void doiCoBut() {
        butTo = !butTo;
        ve.setCoBut(butTo ? 18 : 8);
        nutBut.setText(butTo ? "Bút nhỏ" : "Bút to");
    }

    // ------------------------------------------------------------------ lưu tranh
    /** Lưu tranh thành file PNG của riêng bé; lần lưu đầu tiên trong ngày được 1 sao khích lệ. */
    private void luu() {
        if (ve.trong()) {
            Toast.makeText(requireContext(), "Bé vẽ gì đó đã nhé!", Toast.LENGTH_SHORT).show();
            return;
        }
        Bitmap bm = ve.chupAnh();
        File thuMuc = new File(requireContext().getFilesDir(), "tranh");
        thuMuc.mkdirs();
        File f = new File(thuMuc, tienTo() + System.currentTimeMillis() + ".png");
        AppDatabase.IO.execute(() -> {                      // ghi file ở luồng nền
            try (FileOutputStream o = new FileOutputStream(f)) {
                bm.compress(Bitmap.CompressFormat.PNG, 100, o);
            } catch (IOException ignored) { }
        });
        soNetDaLuu = ve.soNet();

        // Giới hạn 1 sao/ngày để bé không lưu liên tục thay vì vẽ
        SharedPreferences sp = requireContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
        String khoaNgay = "ve_sao_" + hs.beId + "_" + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        boolean coSao = !sp.getBoolean(khoaNgay, false);
        if (coSao) sp.edit().putBoolean(khoaNgay, true).apply();
        new GameRepository(requireActivity().getApplication()).luu("VE", 0, coSao ? 1 : 0, 0);
        tts.speak(coSao ? "Tranh đẹp quá! Bé được một sao!" : "Tranh đẹp quá!");
        thongTin(coSao ? "Đã lưu · +1 sao" : "Đã lưu!");
    }

    private String tienTo() { return "ve_" + hs.beId + "_"; }

    // -------------------------------------------------------------- bộ sưu tập
    private void moBoSuuTap() {
        if (lopBoSuuTap != null) return;
        LinearLayout lop = new LinearLayout(requireContext());
        lop.setOrientation(LinearLayout.VERTICAL);
        lop.setBackgroundResource(R.drawable.bg_card);
        lop.setClickable(true);                             // chặn chạm xuyên xuống bảng vẽ
        lop.setPadding(dp(8), dp(8), dp(8), dp(8 + 5));
        TextView td = Ui.chu(requireContext(), "Tranh của bé", 20, true);
        td.setGravity(Gravity.CENTER);
        lop.addView(td, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView cuon = new ScrollView(requireContext());
        GridLayout luoi = new GridLayout(requireContext());
        luoi.setColumnCount(2);
        cuon.addView(luoi);
        lop.addView(cuon, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView dong = Ui.nut(requireContext(), "Quay lại vẽ", Ui.XANH, 17);
        dong.setOnClickListener(v -> dongBoSuuTap());
        lop.addView(dong, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        khung.addView(lop, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        lopBoSuuTap = lop;

        // Đọc ảnh ở luồng nền (thu nhỏ cho nhẹ), xong mới vẽ lên màn hình
        final File thuMuc = new File(requireContext().getFilesDir(), "tranh");
        final String tien = tienTo();
        final int rongO = (rongKhung(khung) - dp(40)) / 2;
        AppDatabase.IO.execute(() -> {
            File[] ds = thuMuc.listFiles((d, ten) -> ten.startsWith(tien) && ten.endsWith(".png"));
            List<Bitmap> anh = new ArrayList<>();
            if (ds != null) {
                Arrays.sort(ds);
                List<File> moiNhat = new ArrayList<>(Arrays.asList(ds));
                Collections.reverse(moiNhat);
                for (File f : moiNhat) {
                    if (anh.size() >= 30) break;
                    BitmapFactory.Options o = new BitmapFactory.Options();
                    o.inSampleSize = 4;
                    Bitmap b = BitmapFactory.decodeFile(f.getAbsolutePath(), o);
                    if (b != null) anh.add(b);
                }
            }
            khung.post(() -> {
                if (binding == null || lopBoSuuTap != lop) return;
                if (anh.isEmpty()) {
                    TextView trong = Ui.chu(requireContext(), "Bé chưa lưu tranh nào.\nVẽ rồi bấm Lưu nhé!", 17, false);
                    trong.setGravity(Gravity.CENTER);
                    luoi.setColumnCount(1);
                    luoi.addView(trong, new GridLayout.LayoutParams());
                    return;
                }
                for (Bitmap b : anh) {
                    ImageView iv = new ImageView(requireContext());
                    iv.setImageBitmap(b);
                    iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    iv.setBackgroundColor(0xFFFFFFFF);
                    GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                    lp.width = rongO;
                    lp.height = rongO;
                    lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                    luoi.addView(iv, lp);
                }
            });
        });
    }

    private void dongBoSuuTap() {
        if (lopBoSuuTap != null) { khung.removeView(lopBoSuuTap); lopBoSuuTap = null; }
    }
}
