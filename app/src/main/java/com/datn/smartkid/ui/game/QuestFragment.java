package com.datn.smartkid.ui.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.repository.GameRepository;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;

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
        cot.setPadding(dp(14), dp(14), dp(14), dp(14));
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int[] hienCo = {chu, game, sao};
        int[] canDat = {2, 1, 5};
        String[] ten = {"Học 2 bài chữ cái", "Chơi 1 mini game", "Đạt 5 sao trong ngày"};
        boolean tatCa = true;
        for (int i = 0; i < 3; i++) {
            boolean ok = hienCo[i] >= canDat[i];
            tatCa &= ok;
            TextView t = new TextView(requireContext(), null, 0, R.style.SK_Text_Label);
            t.setText((ok ? "✅ " : "⬜ ") + ten[i] + "   "
                    + Math.min(hienCo[i], canDat[i]) + "/" + canDat[i]);
            t.setBackgroundResource(R.drawable.bg_card_round);
            t.setPadding(dp(18), dp(10), dp(18), dp(16));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dp(12));
            cot.addView(t, lp);
        }
        if (!tatCa) return;

        SharedPreferences sp = requireContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
        String khoaNhan = "quest_" + beId + "_"
                + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        boolean daNhan = sp.getBoolean(khoaNhan, false);

        TextView nhan = new TextView(requireContext(), null, 0, R.style.SK_Btn_Green);
        nhan.setText(daNhan ? "Hôm nay bé đã nhận thưởng rồi" : "Nhận 5 sao ⭐");
        nhan.setEnabled(!daNhan);
        nhan.setOnClickListener(v -> {
            sp.edit().putBoolean(khoaNhan, true).apply();
            new GameRepository(requireActivity().getApplication()).luu("QUEST", 0, 5, 0);
            nhan.setEnabled(false);
            nhan.setText("Đã nhận 5 sao!");
            tts.speak("Bé nhận được năm sao!");
        });
        cot.addView(nhan, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}