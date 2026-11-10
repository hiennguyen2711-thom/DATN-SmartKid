package com.datn.smartkid.ui.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.repository.GameRepository;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Ui;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class QuestFragment extends GameBaseFragment {

    @Override protected String cauHuongDan() { return "Hoàn thành để nhận thưởng!"; }

    @Override
    protected void buildGame(FrameLayout k) {
        Context app = requireContext().getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(app);
        int beId = new SessionManager(app).getCurrentBeId();
        long tu = dauNgay();
        // Truy vấn đồng bộ nên phải ở luồng nền, xong mới quay về luồng giao diện để vẽ
        AppDatabase.IO.execute(() -> {
            int chu = db.ketQuaHocDao().soBaiTu(beId, Constants.CHU, tu);
            int game = db.ketQuaGameDao().soLuotTu(beId, tu);
            int sao = db.ketQuaHocDao().saoTu(beId, tu) + db.ketQuaGameDao().saoTu(beId, tu);
            k.post(() -> { if (binding != null) hienThi(k, beId, chu, game, sao); });
        });
    }

    private long dauNgay() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private void hienThi(FrameLayout k, int beId, int chu, int game, int sao) {
        k.removeAllViews();
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(4), dp(4), dp(4), dp(4));
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int[] hienCo = {chu, game, sao};
        int[] canDat = {2, 1, 5};
        String[] ten = {"Học 2 bài chữ cái", "Chơi 1 mini game", "Đạt 5 sao trong ngày"};
        boolean tatCa = true;
        for (int i = 0; i < 3; i++) {
            boolean ok = hienCo[i] >= canDat[i];
            tatCa &= ok;

            // Mỗi nhiệm vụ một dòng: dấu tích (hình vẽ), tên, tiến độ — mỗi thứ một view riêng
            LinearLayout dong = new LinearLayout(requireContext());
            dong.setGravity(Gravity.CENTER_VERTICAL);
            dong.setBackgroundResource(R.drawable.bg_panel);
            dong.setPadding(dp(14), dp(12), dp(14), dp(12));
            dong.addView(Ui.icon(requireContext(), ok ? R.drawable.ic_check : R.drawable.ic_check_off),
                    new LinearLayout.LayoutParams(dp(32), dp(32)));

            TextView t = Ui.chu(requireContext(), ten[i], 17, true);
            t.setMaxLines(2);
            t.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpT.setMargins(dp(12), 0, dp(8), 0);
            dong.addView(t, lpT);

            TextView dem = Ui.chu(requireContext(),
                    Math.min(hienCo[i], canDat[i]) + "/" + canDat[i], 17, true);
            if (!ok) dem.setTextColor(Ui.INK_SOFT);
            dong.addView(dem, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(10));
            cot.addView(dong, lp);
        }
        if (!tatCa) return;

        SharedPreferences sp = requireContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
        String khoaNhan = "quest_" + beId + "_"
                + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        boolean daNhan = sp.getBoolean(khoaNhan, false);

        LinearLayout nhan = Ui.nutIcon(requireContext(), daNhan ? "Hôm nay bé đã nhận thưởng rồi" : "Nhận 5 sao",
                Ui.XANH, 18, R.drawable.ic_star_pill);
        TextView chuNhan = (TextView) nhan.getChildAt(1);
        chuNhan.setMaxLines(2);
        nhan.setEnabled(!daNhan);
        nhan.setAlpha(daNhan ? 0.55f : 1f);
        nhan.setOnClickListener(v -> {
            sp.edit().putBoolean(khoaNhan, true).apply();
            new GameRepository(requireActivity().getApplication()).luu("QUEST", 0, 5, 0);
            nhan.setEnabled(false);
            nhan.setAlpha(0.55f);
            chuNhan.setText("Đã nhận 5 sao!");
            tts.speak("Bé nhận được năm sao!");
        });
        LinearLayout.LayoutParams lpN = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpN.topMargin = dp(6);
        cot.addView(nhan, lpN);
    }
}
