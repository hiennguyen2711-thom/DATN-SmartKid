package com.datn.smartkid.ui.parent;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.sync.SyncManager;
import com.datn.smartkid.ui.widget.PillBar;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Ngay;
import com.datn.smartkid.util.Ui;

public class TongQuanTab extends ScrollView {
    private static final String[] KY = {Constants.CHU, Constants.NET, Constants.SO,
            Constants.MAU, Constants.HINH, Constants.SONG};
    private static final int[] MAU = {0xFFFF7B7B, 0xFF5BC0FF, 0xFFFFCB3D, 0xFFA58BFF, 0xFF5ED68E, 0xFFFF8FB1};
    private final LinearLayout cot;

    public TongQuanTab(Context c, int beId) {
        super(c);
        setVerticalScrollBarEnabled(false);
        setOverScrollMode(OVER_SCROLL_NEVER);
        cot = new LinearLayout(c);
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(2), dp(2), dp(2), dp(8));
        addView(cot);

        AppDatabase db = AppDatabase.getInstance(c);
        long tu = Ngay.dauNgay();
        AppDatabase.IO.execute(() -> {          // truy vấn đồng bộ: phải ở luồng nền
            int bai = db.ketQuaHocDao().soBaiKhacNhau(beId);
            int sao = db.ketQuaHocDao().tongSaoNhanh(beId) + db.ketQuaGameDao().tongSaoNhanh(beId);
            int giay = db.ketQuaHocDao().giayTu(beId, tu) + db.ketQuaGameDao().giayTu(beId, tu);
            int[] phanTram = new int[KY.length];
            for (int i = 0; i < KY.length; i++) {
                int tong = db.baiHocDao().demTheoKyNang(KY[i]);
                int da = db.ketQuaHocDao().soBaiDaHoc(beId, KY[i]);
                phanTram[i] = tong == 0 ? 0 : da * 100 / tong;
            }
            post(() -> ve(bai, sao, giay, phanTram));
        });
    }

    private int dp(int v) {
        return Ui.dp(getContext(), v);
    }

    private void ve(int bai, int sao, int giay, int[] phanTram) {
        Context c = getContext();
        if (c == null) return;

        // Chưa đăng nhập: nhắc phụ huynh sao lưu
        if (!SyncManager.daDangNhap()) {
            LinearLayout nhac = Ui.panel(c);
            TextView tn = Ui.chu(c, "Tiến độ của bé mới chỉ lưu trên máy này. "
                    + "Vào tab Cài đặt để đăng nhập hoặc tạo tài khoản và sao lưu.", 14.5f, false);
            tn.setTextColor(Ui.INK_SOFT);
            nhac.addView(tn, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams lpN = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpN.bottomMargin = dp(10);
            cot.addView(nhac, lpN);
        }

        // Ba ô số liệu
        LinearLayout hang = new LinearLayout(c);
        cot.addView(hang, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        hang.addView(the(R.drawable.ic_pencil, 0xFFECE6FF, String.valueOf(bai), "Bài đã học"), lpThe(0));
        hang.addView(the(R.drawable.ic_star_pill, 0xFFFFF1BF, String.valueOf(sao), "Sao đạt được"), lpThe(1));
        hang.addView(the(R.drawable.ic_clock, 0xFFDDF3FF, String.valueOf(giay / 60), "Phút hôm nay"), lpThe(2));

        // Tiến độ từng kỹ năng
        TextView tieuDe = Ui.chu(c, "Tiến độ theo kỹ năng", 18, true);
        LinearLayout.LayoutParams lpTD = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTD.setMargins(dp(4), dp(18), 0, dp(8));
        cot.addView(tieuDe, lpTD);

        LinearLayout panel = Ui.panel(c);
        cot.addView(panel, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < KY.length; i++) {
            LinearLayout dong = new LinearLayout(c);
            dong.setGravity(Gravity.CENTER_VERTICAL);

            View cham = new View(c);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(MAU[i]);
            g.setStroke(dp(2), Ui.INK);
            cham.setBackground(g);
            dong.addView(cham, new LinearLayout.LayoutParams(dp(16), dp(16)));

            TextView ten = Ui.chu(c, Constants.tenKyNang(KY[i]), 16, true);
            LinearLayout.LayoutParams lpTen = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpTen.leftMargin = dp(8);
            dong.addView(ten, lpTen);

            dong.addView(Ui.chu(c, phanTram[i] + "%", 16, true), new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            panel.addView(dong, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            PillBar pb = new PillBar(c);
            pb.setMau(MAU[i]);
            pb.chayToi(phanTram[i]);
            LinearLayout.LayoutParams lpPb = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(18));
            lpPb.topMargin = dp(6);
            lpPb.bottomMargin = i == KY.length - 1 ? 0 : dp(14);
            panel.addView(pb, lpPb);
        }
    }

    /** Ô số liệu: biểu tượng trong vòng tròn nhạt, số to, nhãn nhỏ bên dưới. */
    private View the(@DrawableRes int icon, int mauNen, String so, String nhan) {
        Context c = getContext();
        LinearLayout o = new LinearLayout(c);
        o.setOrientation(LinearLayout.VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setBackgroundResource(R.drawable.bg_chunk_white);
        o.setPadding(dp(4), dp(12), dp(4), dp(12 + 6));        // +6dp bóng đáy của thẻ

        ImageView hinh = Ui.icon(c, icon);
        GradientDrawable nen = new GradientDrawable();
        nen.setShape(GradientDrawable.OVAL);
        nen.setColor(mauNen);
        hinh.setBackground(nen);
        hinh.setPadding(dp(9), dp(9), dp(9), dp(9));
        o.addView(hinh, new LinearLayout.LayoutParams(dp(46), dp(46)));

        TextView b = Ui.chu(c, so, 24, true);
        b.setGravity(Gravity.CENTER);
        b.setMaxLines(1);
        LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpB.topMargin = dp(6);
        o.addView(b, lpB);

        TextView n = Ui.chu(c, nhan, 12.5f, false);
        n.setTextColor(Ui.INK_SOFT);
        n.setGravity(Gravity.CENTER);
        n.setMaxLines(1);
        o.addView(n, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return o;
    }

    private LinearLayout.LayoutParams lpThe(int vt) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(vt == 0 ? 0 : dp(4), 0, vt == 2 ? 0 : dp(4), 0);
        return lp;
    }
}
