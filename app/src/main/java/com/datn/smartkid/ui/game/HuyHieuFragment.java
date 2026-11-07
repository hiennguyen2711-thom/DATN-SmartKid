package com.datn.smartkid.ui.game;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.PhanThuong;
import com.datn.smartkid.util.HuyHieuManager;
import com.datn.smartkid.util.SessionManager;

import java.util.List;

public class HuyHieuFragment extends GameBaseFragment {

    @Override protected String cauHuongDan() { return "Bộ sưu tập thành tích"; }

    @Override
    protected void buildGame(FrameLayout k) {
        Context app = requireContext().getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(app);
        int beId = new SessionManager(app).getCurrentBeId();
        AppDatabase.IO.execute(() -> {
            HuyHieuManager.nap(db);
            List<PhanThuong> moi = HuyHieuManager.kiemTra(db, beId);
            List<HuyHieuManager.Muc> ds = HuyHieuManager.danhSach(db, beId);
            int sao = HuyHieuManager.tienDo(db, beId, HuyHieuManager.TONG_SAO);
            k.post(() -> { if (binding != null) hienThi(k, ds, moi, sao); });
        });
    }

    private void hienThi(FrameLayout k, List<HuyHieuManager.Muc> ds, List<PhanThuong> moi, int sao) {
        k.removeAllViews();
        thongTin("⭐ " + sao);

        ScrollView cuon = new ScrollView(requireContext());
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(8), dp(8), dp(8), dp(8));
        cuon.addView(cot);
        k.addView(cuon, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        for (int i = 0; i < ds.size(); i += 2) {            // mỗi hàng hai ô
            LinearLayout hang = new LinearLayout(requireContext());
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            for (int j = i; j < i + 2; j++) {
                if (j < ds.size()) hang.addView(taoO(ds.get(j)));
                else hang.addView(new Space(requireContext()),
                        new LinearLayout.LayoutParams(0, 1, 1f));
            }
        }
        if (!moi.isEmpty()) {
            tts.speak("Chúc mừng bé! Bé nhận được huy hiệu " + moi.get(0).ten);
        }
    }

    private View taoO(HuyHieuManager.Muc m) {
        LinearLayout o = new LinearLayout(requireContext());
        o.setOrientation(LinearLayout.VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setBackgroundResource(m.dat ? R.drawable.bg_chunk_amber : R.drawable.bg_chunk_white);
        o.setPadding(dp(8), dp(14), dp(8), dp(20));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        o.setLayoutParams(lp);

        TextView icon = new TextView(requireContext());
        icon.setText(m.dat ? m.p.icon : "🔒");
        icon.setTextSize(44);

        TextView ten = new TextView(requireContext(), null, 0, R.style.SK_Text_Label);
        ten.setText(m.p.ten);
        ten.setTextSize(16);
        ten.setGravity(Gravity.CENTER);

        TextView chiTiet = new TextView(requireContext(), null, 0, R.style.SK_Text_Body);
        chiTiet.setTextSize(14);
        chiTiet.setGravity(Gravity.CENTER);
        chiTiet.setText(m.dat ? "Đã đạt!" : m.p.moTa + "\n"
                + Math.min(m.tienDo, m.p.giaTriDieuKien) + "/" + m.p.giaTriDieuKien);

        o.addView(icon);
        o.addView(ten);
        o.addView(chiTiet);
        return o;
    }
}