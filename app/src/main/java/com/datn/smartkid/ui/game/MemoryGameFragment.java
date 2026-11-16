package com.datn.smartkid.ui.game;

import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryGameFragment extends GameBaseFragment {
    private static final int SO_THE = 16, SO_CAP = 8;
    private static final int UP = 0, NGUA = 1, DUNG = 2;     // trạng thái một thẻ

    private final TextView[] the = new TextView[SO_THE];
    private final String[] ma = new String[SO_THE];    // hai thẻ cùng mã là một cặp
    private final String[] mat = new String[SO_THE];   // chữ in trên thẻ
    private final boolean[] xong = new boolean[SO_THE];
    private int dangMo = -1, daTim = 0, sai = 0;
    private boolean khoa = false;                      // đang chờ úp thẻ sai: chưa cho lật tiếp

    @Override protected String cauHuongDan() { return "Tìm cặp chữ hoa và chữ thường giống nhau"; }

    @Override
    protected void buildGame(FrameLayout k) {
        // Chọn ngẫu nhiên 8 chữ, mỗi chữ hai thẻ (hoa, thường), rồi xáo
        List<ContentStore.Chu> ds = new ArrayList<>(ContentStore.get(requireContext()).chu);
        Collections.shuffle(ds);
        List<String[]> bai = new ArrayList<>();
        for (int i = 0; i < SO_CAP; i++) {
            ContentStore.Chu c = ds.get(i);
            bai.add(new String[]{c.ma, c.hoa});
            bai.add(new String[]{c.ma, c.thuong});
        }
        Collections.shuffle(bai);

        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setClipChildren(false);          // thẻ phình to khi nảy không bị cắt ở mép
        cot.setClipToPadding(false);
        k.setClipChildren(false);
        k.setClipToPadding(false);
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        for (int r = 0; r < 4; r++) {
            LinearLayout hang = new LinearLayout(requireContext());
            hang.setClipChildren(false);
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int col = 0; col < 4; col++) {
                int i = r * 4 + col;
                ma[i] = bai.get(i)[0];
                mat[i] = bai.get(i)[1];
                TextView t = new TextView(requireContext());
                t.setGravity(Gravity.CENTER);
                t.setTextSize(30);
                t.setTypeface(Fonts.bold(requireContext()));
                t.setIncludeFontPadding(false);
                t.setCameraDistance(8000f * getResources().getDisplayMetrics().density);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                hang.addView(t, lp);
                the[i] = t;
                mo(i, UP);
                t.setOnClickListener(v -> lat(i));
            }
        }
        capNhat();
    }

    /** Đặt mặt thẻ: úp (dấu ?), ngửa (chữ) hoặc đã đúng (xanh). Đệm đáy 5dp = bóng của thẻ. */
    private void mo(int i, int trangThai) {
        TextView t = the[i];
        t.setPadding(0, 0, 0, dp(5));
        if (trangThai == UP) {
            t.setBackgroundResource(R.drawable.bg_flip_violet);
            t.setText("?");
            t.setTextColor(Color.WHITE);
            t.setShadowLayer(1f, 0f, dp(2), Ui.INK);
        } else {
            t.setBackgroundResource(trangThai == DUNG ? R.drawable.bg_flip_green : R.drawable.bg_flip_white);
            t.setText(mat[i]);
            t.setTextColor(Ui.INK);
            t.setShadowLayer(0f, 0f, 0f, 0);
        }
        t.setPadding(0, 0, 0, dp(5));
    }

    /** Xoay thẻ 90 độ, đổi mặt, xoay tiếp 90 độ cho giống lật thẻ thật. */
    private void xoay(int i, int trangThai) {
        TextView t = the[i];
        t.animate().cancel();
        t.animate().rotationY(90f).setDuration(110).withEndAction(() -> {
            mo(i, trangThai);
            t.setRotationY(-90f);
            t.animate().rotationY(0f).setDuration(110).start();
        }).start();
    }

    private void capNhat() { thongTin("Cặp: " + daTim + "/" + SO_CAP); }

    private void lat(int i) {
        if (khoa || xong[i] || i == dangMo) return;
        xoay(i, NGUA);
        if (dangMo < 0) { dangMo = i; return; }     // thẻ thứ nhất của lượt

        int a = dangMo;                              // thẻ thứ hai: so sánh với thẻ a
        dangMo = -1;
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
            if (daTim == SO_CAP) {
                int sao = sai <= 6 ? 3 : (sai <= 12 ? 2 : 1);
                int diem = Math.max(0, 100 - 5 * sai);
                tts.speak("Giỏi quá, bé tìm đủ rồi!");
                handler.postDelayed(() -> ketThuc("LAT_THE", diem, sao), 1200);
            }
        } else {
            sai++;
            Sfx.sai();
            khoa = true;
            handler.postDelayed(() -> { xoay(a, UP); xoay(i, UP); }, 800);
            handler.postDelayed(() -> khoa = false, 1050);
        }
    }
}
