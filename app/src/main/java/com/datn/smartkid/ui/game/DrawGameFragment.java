package com.datn.smartkid.ui.game;

import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.util.Ui;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class DrawGameFragment extends GameBaseFragment {
    private static final int[] MAU = {0xFF33285A, 0xFFFF7B7B, 0xFFFFCB3D, 0xFF5ED68E, 0xFF6FCBFF, 0xFFA58BFF};
    private DrawView ve;
    private final View[] cham = new View[MAU.length];
    private TextView nutTay;

    @Override protected String cauHuongDan() { return "Vẽ thật đẹp nhé!"; }

    @Override
    protected void buildGame(FrameLayout k) {
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ve = new DrawView(requireContext());
        LinearLayout.LayoutParams lpVe = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lpVe.setMargins(0, 0, 0, dp(8));
        cot.addView(ve, lpVe);

        // Hàng chấm màu: chấm đang chọn to hơn
        LinearLayout hangMau = new LinearLayout(requireContext());
        hangMau.setGravity(Gravity.CENTER);
        cot.addView(hangMau, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < MAU.length; i++) {
            int vt = i;
            View c = new View(requireContext());
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(MAU[i]);
            g.setStroke(dp(3), 0xFF33285A);
            c.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(42), dp(42));
            lp.setMargins(dp(6), dp(6), dp(6), dp(6));
            hangMau.addView(c, lp);
            c.setOnClickListener(v -> chonMau(vt));
            cham[i] = c;
        }
        chonMau(0);

        // Hàng nút: Tẩy, Xóa, Lưu
        LinearLayout hangNut = new LinearLayout(requireContext());
        cot.addView(hangNut, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        nutTay = Ui.nut(requireContext(), "Tẩy", Ui.TRANG, 17);
        nutTay.setOnClickListener(v -> batTay());
        TextView xoa = Ui.nut(requireContext(), "Xóa", Ui.TRANG, 17);
        xoa.setOnClickListener(v -> ve.xoa());
        TextView luu = Ui.nut(requireContext(), "Lưu", Ui.XANH, 17);
        luu.setOnClickListener(v -> luu());
        hangNut.addView(nutTay, lpNut());
        hangNut.addView(xoa, lpNut());
        hangNut.addView(luu, lpNut());
    }

    private void chonMau(int vt) {
        ve.setMau(MAU[vt]);
        for (int i = 0; i < cham.length; i++) {
            cham[i].animate().scaleX(i == vt ? 1.25f : 1f).scaleY(i == vt ? 1.25f : 1f)
                    .setDuration(120).start();
        }
        if (nutTay != null) Ui.doiNen(nutTay, R.drawable.bg_pill_white);
    }

    private void batTay() {
        ve.batTay();
        for (View c : cham) c.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
        Ui.doiNen(nutTay, R.drawable.bg_pill_amber);       // nút Tẩy sáng vàng khi đang tẩy
    }

    private LinearLayout.LayoutParams lpNut() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(4), dp(2), dp(4), dp(2));
        return lp;
    }

    /** Lưu tranh thành file PNG trong bộ nhớ riêng của app, rồi tính một lượt chơi (1 sao). */
    private void luu() {
        if (ve.trong()) {
            Toast.makeText(requireContext(), "Bé vẽ gì đó đã nhé!", Toast.LENGTH_SHORT).show();
            return;
        }
        Bitmap bm = ve.chupAnh();
        File thuMuc = new File(requireContext().getFilesDir(), "tranh");
        thuMuc.mkdirs();
        File f = new File(thuMuc, "ve_" + System.currentTimeMillis() + ".png");
        AppDatabase.IO.execute(() -> {               // ghi file ở luồng nền
            try (FileOutputStream o = new FileOutputStream(f)) {
                bm.compress(Bitmap.CompressFormat.PNG, 100, o);
            } catch (IOException ignored) { }
        });
        tts.speak("Tranh đẹp quá!");
        handler.postDelayed(() -> ketThuc("VE", 100, 1), 1200);
    }
}
