package com.datn.smartkid.ui.parent;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.ui.game.GameBaseFragment;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.List;

public class PhuHuynhFragment extends GameBaseFragment {
    private final List<HoSoBe> dsBe = new ArrayList<>();
    private final LinearLayout[] nutTab = new LinearLayout[3];
    private LinearLayout hangBe;
    private FrameLayout noiDung;
    private int beXem;                 // bé đang được xem số liệu
    private int tab = 0;

    @Override protected String cauHuongDan() { return "Khu vực phụ huynh"; }

    @Override
    protected void buildGame(FrameLayout k) {
        beXem = new SessionManager(requireContext()).getCurrentBeId();

        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Hàng viên chọn bé (cuộn ngang nếu nhiều bé)
        HorizontalScrollView cuon = new HorizontalScrollView(requireContext());
        cuon.setHorizontalScrollBarEnabled(false);
        cuon.setOverScrollMode(View.OVER_SCROLL_NEVER);
        hangBe = new LinearLayout(requireContext());
        cuon.addView(hangBe, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        cot.addView(cuon, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        noiDung = new FrameLayout(requireContext());
        LinearLayout.LayoutParams lpND = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        lpND.topMargin = dp(8);
        cot.addView(noiDung, lpND);

        // Ba tab ở dưới cùng: biểu tượng trên, nhãn ngắn dưới nên không bao giờ xuống dòng
        LinearLayout hangTab = new LinearLayout(requireContext());
        LinearLayout.LayoutParams lpHT = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpHT.topMargin = dp(6);
        cot.addView(hangTab, lpHT);
        int[] icon = {R.drawable.ic_stats, R.drawable.ic_sparkle, R.drawable.ic_sliders};
        String[] ten = {"Tổng quan", "Báo cáo AI", "Cài đặt"};
        for (int i = 0; i < 3; i++) {
            int vt = i;
            LinearLayout t = Ui.tab(requireContext(), icon[i], ten[i]);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(68), 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            hangTab.addView(t, lp);
            t.setOnClickListener(v -> chonTab(vt));
            nutTab[i] = t;
        }
        taiBe();
    }

    /** Đọc danh sách bé ở luồng nền rồi vẽ lại hàng viên và tab hiện tại. */
    private void taiBe() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        View goc = binding.khung;
        AppDatabase.IO.execute(() -> {
            List<HoSoBe> ds = db.hoSoBeDao().tatCaSync();
            goc.post(() -> {
                if (binding == null) return;
                dsBe.clear();
                dsBe.addAll(ds);
                boolean con = false;
                for (HoSoBe b : dsBe) if (b.id == beXem) con = true;
                if (!con && !dsBe.isEmpty()) beXem = dsBe.get(0).id;
                veHangBe();
                chonTab(tab);
            });
        });
    }

    private void veHangBe() {
        hangBe.removeAllViews();
        for (HoSoBe b : dsBe) {
            // Ảnh đại diện là hình vẽ riêng, tên là chữ riêng: không trộn emoji vào dòng chữ
            TextView c = Ui.chip(requireContext(), b.ten, b.id == beXem, Constants.avatar(b.avatar));
            c.setMaxWidth(dp(200));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(2), 0, dp(6), 0);
            hangBe.addView(c, lp);
            c.setOnClickListener(v -> { beXem = b.id; veHangBe(); chonTab(tab); });
        }
    }

    private void chonTab(int i) {
        tab = i;
        for (int j = 0; j < 3; j++) Ui.tabChon(nutTab[j], j == i);
        noiDung.removeAllViews();
        View v;
        if (i == 0) v = new TongQuanTab(requireContext(), beXem);
        else if (i == 1) v = taoTabAI();
        else v = new CaiDatTab(requireContext(),
                    NavHostFragment.findNavController(this), this::taiBe);
        noiDung.addView(v, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // Giai đoạn 9 sẽ thay thân hàm này bằng: return new BaoCaoTab(requireContext(), beXem);
    private View taoTabAI() {
        LinearLayout o = new LinearLayout(requireContext());
        o.setOrientation(LinearLayout.VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setPadding(dp(20), dp(16), dp(20), dp(16));

        ImageView hinh = Ui.icon(requireContext(), R.drawable.ic_sparkle);
        o.addView(hinh, new LinearLayout.LayoutParams(dp(76), dp(76)));
        Anim.popIn(hinh, 0);

        TextView t = Ui.chu(requireContext(), "Báo cáo AI", 22, true);
        t.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpT.topMargin = dp(10);
        o.addView(t, lpT);

        TextView m = Ui.chu(requireContext(),
                "Nhận xét tự động về quá trình học của bé sẽ hiện ở đây. Tính năng sắp ra mắt!",
                16, false);
        m.setTextColor(Ui.INK_SOFT);
        m.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpM = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpM.topMargin = dp(6);
        o.addView(m, lpM);
        return o;
    }
}
