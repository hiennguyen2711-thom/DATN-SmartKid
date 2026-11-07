package com.datn.smartkid.ui.game;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Sfx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MemoryGameFragment extends GameBaseFragment {
    private static final int SO_THE = 16, SO_CAP = 8;
    private static final int TIM = 0xFFA58BFF, TRANG = 0xFFFFFFFF, XANH = 0xFF5ED68E;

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
        cot.setPadding(dp(6), dp(6), dp(6), dp(6));
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        for (int r = 0; r < 4; r++) {
            LinearLayout hang = new LinearLayout(requireContext());
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int col = 0; col < 4; col++) {
                int i = r * 4 + col;
                ma[i] = bai.get(i)[0];
                mat[i] = bai.get(i)[1];
                TextView t = new TextView(requireContext());
                t.setGravity(Gravity.CENTER);
                t.setTextSize(30);
                t.setTypeface(t.getTypeface(), Typeface.BOLD);
                t.setTextColor(0xFF33285A);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(4), dp(4), dp(4), dp(4));
                hang.addView(t, lp);
                the[i] = t;
                mo(i, false);
                t.setOnClickListener(v -> lat(i));
            }
        }
        capNhat();
    }

    private void sac(TextView t, int mauNen) {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(dp(16));
        g.setColor(mauNen);
        g.setStroke(dp(3), 0xFF33285A);
        t.setBackground(g);
    }

    /** ngua = true: hiện chữ; false: úp thẻ (dấu ?). */
    private void mo(int i, boolean ngua) {
        the[i].setText(ngua ? mat[i] : "?");
        sac(the[i], ngua ? TRANG : TIM);
    }

    private void capNhat() { thongTin("Cặp: " + daTim + "/" + SO_CAP); }

    private void lat(int i) {
        if (khoa || xong[i] || i == dangMo) return;
        mo(i, true);
        if (dangMo < 0) { dangMo = i; return; }     // thẻ thứ nhất của lượt

        int a = dangMo;                              // thẻ thứ hai: so sánh với thẻ a
        dangMo = -1;
        if (ma[a].equals(ma[i])) {
            xong[a] = xong[i] = true;
            daTim++;
            Sfx.dung();
            sac(the[a], XANH);
            sac(the[i], XANH);
            Anim.pop(the[a]);
            Anim.pop(the[i]);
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
            handler.postDelayed(() -> { mo(a, false); mo(i, false); khoa = false; }, 800);
        }
    }
}