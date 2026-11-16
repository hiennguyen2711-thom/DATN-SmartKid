package com.datn.smartkid.ui.game;

import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RaceGameFragment extends GameBaseFragment {
    private static final int SO_CAU = 8;
    private static final int CON_DP = 46, DICH_DP = 40;   // bề rộng hộp con vật và hộp cờ đích
    private static final String[] CON = {"🐰", "🐻", "🐱", "🦆"};   // con đầu tiên là của bé

    private final Random rd = new Random();
    private final FrameLayout[] duong = new FrameLayout[4];
    private final TextView[] thu = new TextView[4];
    private final int[] buoc = new int[4];              // mỗi con đã chạy mấy bước
    private final TextView[] nut = new TextView[3];
    private TextView tvPhepTinh;
    private int cau = 0, dung = 0, dapAn;
    private boolean khoa = false;

    @Override protected String cauHuongDan() { return "Trả lời đúng để Thỏ chạy nhanh nhé!"; }

    @Override
    protected void buildGame(FrameLayout k) {
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Bốn đường đua, mỗi con ở một hộp riêng; cờ đích ở cuối đường
        for (int i = 0; i < 4; i++) {
            FrameLayout d = new FrameLayout(requireContext());
            d.setBackgroundResource(R.drawable.bg_lane);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
            lp.setMargins(0, dp(3), 0, dp(3));
            cot.addView(d, lp);

            TextView co = Ui.emoji(requireContext(), "🏁", 22);
            d.addView(co, new FrameLayout.LayoutParams(dp(DICH_DP), ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.END));

            TextView con = Ui.emoji(requireContext(), CON[i], 28);
            d.addView(con, new FrameLayout.LayoutParams(dp(CON_DP), ViewGroup.LayoutParams.MATCH_PARENT,
                    Gravity.START));
            duong[i] = d;
            thu[i] = con;
        }

        // Phép tính
        tvPhepTinh = Ui.chu(requireContext(), "", 34, true);
        tvPhepTinh.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpPT = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpPT.setMargins(0, dp(6), 0, dp(4));
        cot.addView(tvPhepTinh, lpPT);

        // Ba nút đáp án
        LinearLayout hang = new LinearLayout(requireContext());
        cot.addView(hang, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int j = 0; j < 3; j++) {
            TextView n = Ui.nut(requireContext(), "", Ui.TRANG, 28);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(76), 1f);
            lp.setMargins(dp(4), dp(2), dp(4), dp(2));
            hang.addView(n, lp);
            n.setOnClickListener(v -> chon((TextView) v));
            nut[j] = n;
        }
        cauMoi();
    }

    private void cauMoi() {
        cau++;
        thongTin("Câu " + cau + "/" + SO_CAU);
        int a = 1 + rd.nextInt(9), b = 1 + rd.nextInt(9);
        boolean cong = rd.nextBoolean();
        if (!cong && a < b) { int t = a; a = b; b = t; }   // phép trừ không ra số âm
        dapAn = cong ? a + b : a - b;
        tvPhepTinh.setText(a + (cong ? " + " : " − ") + b + " = ?");
        tts.speak(a + (cong ? " cộng " : " trừ ") + b + " bằng mấy?");

        // Đáp án đúng + hai đáp án gây nhiễu khác nhau, không âm
        List<Integer> ds = new ArrayList<>();
        ds.add(dapAn);
        while (ds.size() < 3) {
            int x = dapAn + rd.nextInt(7) - 3;
            if (x >= 0 && !ds.contains(x)) ds.add(x);
        }
        Collections.shuffle(ds);
        for (int j = 0; j < 3; j++) nut[j].setText(String.valueOf(ds.get(j)));
        khoa = false;
    }

    private void chon(TextView v) {
        if (khoa) return;
        khoa = true;
        if (v.getText().toString().equals(String.valueOf(dapAn))) {
            dung++;
            Sfx.dung();
            buoc[0]++;
            Anim.pop(v);
            tts.speak("Đúng rồi!");
        } else {
            Sfx.sai();
            tts.speak("Chưa đúng, đáp án là " + dapAn);
        }
        for (int i = 1; i < 4; i++) if (rd.nextInt(100) < 55) buoc[i]++;   // ba bạn kia chạy ngẫu nhiên
        chay();
        if (cau >= SO_CAU) handler.postDelayed(this::veDich, 1300);
        else handler.postDelayed(this::cauMoi, 1100);
    }

    /** Trượt từng con tới vị trí mới = (số bước / tổng số câu) × quãng đường. */
    private void chay() {
        for (int i = 0; i < 4; i++) {
            float quangDuong = Math.max(0, duong[i].getWidth() - thu[i].getWidth() - dp(DICH_DP));
            thu[i].animate().translationX(quangDuong * buoc[i] / SO_CAU).setDuration(600).start();
        }
    }

    private void veDich() {
        int hang = 1;
        for (int i = 1; i < 4; i++) if (buoc[i] > buoc[0]) hang++;   // hạng = 1 + số bạn chạy xa hơn
        int sao = hang == 1 ? 3 : (hang == 2 ? 2 : 1);
        int diem = Math.min(100, dung * 12 + (hang == 1 ? 4 : 0));
        tts.speak(hang == 1 ? "Thỏ về nhất!" : "Thỏ về hạng " + hang);
        ketThuc("DUA", diem, sao);
    }
}