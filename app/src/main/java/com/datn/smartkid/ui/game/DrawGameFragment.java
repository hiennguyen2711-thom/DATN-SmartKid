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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class DrawGameFragment extends GameBaseFragment {
    private static final int[] MAU = {0xFF33285A, 0xFFFF7B7B, 0xFFFFCB3D, 0xFF5ED68E, 0xFF6FCBFF, 0xFFA58BFF};
    private DrawView ve;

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
        lpVe.setMargins(dp(8), dp(8), dp(8), dp(4));
        cot.addView(ve, lpVe);

        // Hàng chấm màu
        LinearLayout hangMau = new LinearLayout(requireContext());
        hangMau.setGravity(Gravity.CENTER);
        cot.addView(hangMau, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int mau : MAU) {
            View cham = new View(requireContext());
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(mau);
            g.setStroke(dp(3), 0xFF33285A);
            cham.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(44), dp(44));
            lp.setMargins(dp(6), dp(4), dp(6), dp(4));
            hangMau.addView(cham, lp);
            cham.setOnClickListener(v -> ve.setMau(mau));
        }

        // Hàng nút: Tẩy, Xóa, Lưu
        LinearLayout hangNut = new LinearLayout(requireContext());
        cot.addView(hangNut, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        hangNut.addView(nut("Tẩy", R.style.SK_Btn_White, v -> ve.batTay()), lpNut());
        hangNut.addView(nut("Xóa", R.style.SK_Btn_White, v -> ve.xoa()), lpNut());
        hangNut.addView(nut("Lưu", R.style.SK_Btn_Green, v -> luu()), lpNut());
    }

    private TextView nut(String chu, int style, View.OnClickListener l) {
        TextView t = new TextView(requireContext(), null, 0, style);
        t.setText(chu);
        t.setOnClickListener(l);
        return t;
    }

    private LinearLayout.LayoutParams lpNut() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(4), dp(4), dp(4), dp(8));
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