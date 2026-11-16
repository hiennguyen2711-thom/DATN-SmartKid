package com.datn.smartkid.ui.game;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.Sfx;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class BubbleGameFragment extends GameBaseFragment {
    private static final int[] MAU = {0xFFFF7B7B, 0xFFFFCB3D, 0xFFA58BFF, 0xFF5ED68E, 0xFF6FCBFF};
    private final Random rd = new Random();
    private final List<ContentStore.Chu> chuCai = new ArrayList<>();
    private FrameLayout khung;
    private ContentStore.Chu dich;
    private int diem = 0, conLai = 45, trung = 0;
    private boolean chay = false;

    @Override protected String cauHuongDan() { return "Chạm vào bong bóng đúng chữ!"; }

    @Override
    protected void buildGame(FrameLayout k) {
        khung = k;
        chuCai.addAll(ContentStore.get(requireContext()).chu);
        chay = true;
        doiDich();
        capNhat();
        handler.postDelayed(demNguoc, 1000);
        handler.postDelayed(thaBong, 500);
    }

    private void doiDich() {
        dich = chuCai.get(rd.nextInt(chuCai.size()));
        if (binding != null) binding.tvHuongDan.setText("Bắn chữ " + dich.hoa);
        tts.speak("Chạm vào chữ " + dich.doc);
    }

    private void capNhat() {
        thongTin(String.format(Locale.US, "%d:%02d  ·  %d điểm", conLai / 60, conLai % 60, diem));
    }

    // Mỗi giây trừ 1; hết giờ thì kết thúc
    private final Runnable demNguoc = new Runnable() {
        @Override public void run() {
            if (!chay) return;
            conLai--;
            capNhat();
            if (conLai <= 0) hetGio(); else handler.postDelayed(this, 1000);
        }
    };

    // Cứ 0,65 giây thả một bong bóng
    private final Runnable thaBong = new Runnable() {
        @Override public void run() {
            if (!chay) return;
            thaMotBong();
            handler.postDelayed(this, 650);
        }
    };

    private void thaMotBong() {
        // Toạ độ tính theo phần trong đệm của khung để bong bóng không đè lên viền thẻ
        int w = rongKhung(khung), h = caoKhung(khung);
        if (w <= 0) return;
        int pl = khung.getPaddingLeft(), pt = khung.getPaddingTop();
        int kichThuoc = dp(76);
        boolean laDich = rd.nextInt(100) < 40;     // 40% bong mang đúng chữ cần bắn
        ContentStore.Chu c = laDich ? dich : chuCai.get(rd.nextInt(chuCai.size()));

        TextView b = new TextView(requireContext());
        b.setText(c.hoa);
        b.setTextSize(30);
        b.setTypeface(Fonts.bold(requireContext()));
        b.setIncludeFontPadding(false);
        b.setTextColor(Color.WHITE);
        b.setShadowLayer(1f, 0f, dp(2), 0xFF33285A);   // chữ trắng có bóng mực: đọc rõ trên cả bóng vàng
        b.setGravity(Gravity.CENTER);
        GradientDrawable nen = new GradientDrawable();
        nen.setShape(GradientDrawable.OVAL);
        nen.setColor(MAU[rd.nextInt(MAU.length)]);
        nen.setStroke(dp(3), 0xFF33285A);
        b.setBackground(nen);
        khung.addView(b, new FrameLayout.LayoutParams(kichThuoc, kichThuoc));
        b.setX(pl + rd.nextInt(Math.max(1, w - kichThuoc)));
        b.setY(pt + h);                             // xuất phát ở đáy phần chơi

        b.animate().translationY(-kichThuoc)        // bay lên khỏi mép trên
                .setDuration(3500 + rd.nextInt(2500))
                .setInterpolator(new LinearInterpolator())
                .withEndAction(() -> khung.removeView(b))
                .start();

        b.setOnClickListener(v -> {
            if (!chay) return;
            v.animate().cancel();
            khung.removeView(v);
            if (c.ma.equals(dich.ma)) {
                diem += 10;
                Sfx.dung();
                if (++trung % 3 == 0) doiDich();
            } else {
                Sfx.sai();
                diem = Math.max(0, diem - 5);
            }
            capNhat();
        });
    }

    private void hetGio() {
        chay = false;
        handler.removeCallbacksAndMessages(null);
        khung.removeAllViews();
        int sao = diem >= 100 ? 3 : (diem >= 50 ? 2 : 1);
        tts.speak("Hết giờ rồi!");
        handler.postDelayed(() -> ketThuc("BONG", diem, sao), 900);
    }
}