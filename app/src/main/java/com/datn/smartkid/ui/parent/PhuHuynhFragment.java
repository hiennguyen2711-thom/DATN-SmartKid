package com.datn.smartkid.ui.parent;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.ui.game.GameBaseFragment;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class PhuHuynhFragment extends GameBaseFragment {
    private final List<HoSoBe> dsBe = new ArrayList<>();
    private final TextView[] nutTab = new TextView[3];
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

        // Hàng chip chọn bé (cuộn ngang nếu nhiều bé)
        HorizontalScrollView cuon = new HorizontalScrollView(requireContext());
        cuon.setHorizontalScrollBarEnabled(false);
        hangBe = new LinearLayout(requireContext());
        hangBe.setPadding(dp(6), dp(8), dp(6), dp(4));
        cuon.addView(hangBe);
        cot.addView(cuon, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        noiDung = new FrameLayout(requireContext());
        cot.addView(noiDung, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Ba nút tab ở dưới cùng
        LinearLayout hangTab = new LinearLayout(requireContext());
        cot.addView(hangTab, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        String[] ten = {"📊 Tổng quan", "🤖 Báo cáo AI", "⚙️ Cài đặt"};
        for (int i = 0; i < 3; i++) {
            int vt = i;
            TextView t = new TextView(requireContext(), null, 0, R.style.SK_Btn_White);
            t.setText(ten[i]);
            t.setTextSize(14);
            t.setPadding(dp(4), dp(8), dp(4), dp(14));
            t.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(4), dp(4), dp(4), dp(8));
            hangTab.addView(t, lp);
            t.setOnClickListener(v -> chonTab(vt));
            nutTab[i] = t;
        }
        taiBe();
    }

    /** Đọc danh sách bé ở luồng nền rồi vẽ lại hàng chip và tab hiện tại. */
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
            TextView c = new TextView(requireContext(), null, 0, R.style.SK_Text_Label);
            int av = Math.max(0, Math.min(b.avatar, Constants.AVATARS.length - 1));
            c.setText(Constants.AVATARS[av] + " " + b.ten);
            c.setTextSize(16);
            c.setBackgroundResource(b.id == beXem ? R.drawable.bg_chunk_amber : R.drawable.bg_chunk_white);
            c.setPadding(dp(16), dp(6), dp(16), dp(14));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), 0, dp(4), 0);
            hangBe.addView(c, lp);
            c.setOnClickListener(v -> { beXem = b.id; veHangBe(); chonTab(tab); });
        }
    }

    private void chonTab(int i) {
        tab = i;
        for (int j = 0; j < 3; j++) nutTab[j].setAlpha(j == i ? 1f : 0.6f);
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
        TextView t = new TextView(requireContext(), null, 0, R.style.SK_Text_Body);
        t.setText("Báo cáo AI sẽ làm ở giai đoạn 9");
        t.setGravity(Gravity.CENTER);
        return t;
    }
}