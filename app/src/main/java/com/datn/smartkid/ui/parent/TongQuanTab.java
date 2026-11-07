package com.datn.smartkid.ui.parent;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Ngay;

public class TongQuanTab extends ScrollView {
    private static final int[] MAU = {0xFFFF7B7B, 0xFFFFCB3D, 0xFFA58BFF, 0xFF5ED68E};
    private static final String[] KY = {Constants.CHU, Constants.SO, Constants.MAU, Constants.HINH};
    private final LinearLayout cot;

    public TongQuanTab(Context c, int beId) {
        super(c);
        cot = new LinearLayout(c);
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(10), dp(10), dp(10), dp(10));
        addView(cot);

        AppDatabase db = AppDatabase.getInstance(c);
        long tu = Ngay.dauNgay();
        AppDatabase.IO.execute(() -> {          // truy vấn đồng bộ: phải ở luồng nền
            int bai = db.ketQuaHocDao().soBaiKhacNhau(beId);
            int sao = db.ketQuaHocDao().tongSaoNhanh(beId) + db.ketQuaGameDao().tongSaoNhanh(beId);
            int giay = db.ketQuaHocDao().giayTu(beId, tu) + db.ketQuaGameDao().giayTu(beId, tu);
            int[] phanTram = new int[4];
            for (int i = 0; i < 4; i++) {
                int tong = db.baiHocDao().demTheoKyNang(KY[i]);
                int da = db.ketQuaHocDao().soBaiDaHoc(beId, KY[i]);
                phanTram[i] = tong == 0 ? 0 : da * 100 / tong;
            }
            post(() -> ve(bai, sao, giay, phanTram));
        });
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void ve(int bai, int sao, int giay, int[] phanTram) {
        LinearLayout hang = new LinearLayout(getContext());
        cot.addView(hang, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        hang.addView(the("📚", String.valueOf(bai), "Bài đã học"), lpThe());
        hang.addView(the("⭐", String.valueOf(sao), "Sao đạt được"), lpThe());
        hang.addView(the("⏱", (giay / 60) + " phút", "Hôm nay"), lpThe());

        TextView tieuDe = new TextView(getContext(), null, 0, R.style.SK_Text_Label);
        tieuDe.setText("Tiến độ theo kỹ năng");
        tieuDe.setPadding(dp(6), dp(14), dp(6), dp(6));
        cot.addView(tieuDe);

        for (int i = 0; i < 4; i++) {
            TextView ten = new TextView(getContext(), null, 0, R.style.SK_Text_Body);
            ten.setText(Constants.tenKyNang(KY[i]) + "  " + phanTram[i] + "%");
            ten.setPadding(dp(6), dp(6), dp(6), dp(2));
            cot.addView(ten);

            ProgressBar pb = new ProgressBar(getContext(), null,
                    android.R.attr.progressBarStyleHorizontal);
            pb.setMax(100);
            pb.setProgress(phanTram[i]);
            pb.setProgressTintList(ColorStateList.valueOf(MAU[i]));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(14));
            lp.setMargins(dp(6), 0, dp(6), dp(4));
            cot.addView(pb, lp);
        }
    }

    private View the(String icon, String so, String nhan) {
        LinearLayout o = new LinearLayout(getContext());
        o.setOrientation(LinearLayout.VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setBackgroundResource(R.drawable.bg_card_round);
        o.setPadding(dp(6), dp(12), dp(6), dp(16));
        TextView a = new TextView(getContext());
        a.setText(icon);
        a.setTextSize(26);
        TextView b = new TextView(getContext(), null, 0, R.style.SK_Text_Title);
        b.setText(so);
        b.setTextSize(24);
        TextView c = new TextView(getContext(), null, 0, R.style.SK_Text_Body);
        c.setText(nhan);
        c.setTextSize(13);
        o.addView(a);
        o.addView(b);
        o.addView(c);
        return o;
    }

    private LinearLayout.LayoutParams lpThe() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        return lp;
    }
}