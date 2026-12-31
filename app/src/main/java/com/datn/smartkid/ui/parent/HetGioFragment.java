package com.datn.smartkid.ui.parent;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.ui.game.GameBaseFragment;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Ui;

public class HetGioFragment extends GameBaseFragment {

    @Override protected String cauHuongDan() { return "Hết giờ chơi hôm nay rồi!"; }

    @Override
    protected void buildGame(FrameLayout k) {
        binding.btnThoat.setVisibility(View.INVISIBLE);       // bé không thoát được
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override public void handleOnBackPressed() { /* chặn nút Back */ }
                });

        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setGravity(Gravity.CENTER);
        cot.setPadding(dp(12), dp(8), dp(12), dp(8));
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Mặt trăng nằm trong vòng tròn tím (nền đêm) để nổi bật, canh giữa chính xác
        FrameLayout vong = new FrameLayout(requireContext());
        vong.setBackgroundResource(R.drawable.bg_badge_violet);
        vong.addView(Ui.emoji(requireContext(), "🌙", 60), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        cot.addView(vong, new LinearLayout.LayoutParams(dp(124), dp(124)));
        Anim.popIn(vong, 100);

        TextView loi = Ui.chu(requireContext(), "Bé nghỉ ngơi nhé! Mai mình chơi tiếp.", 24, true);
        loi.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpLoi = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpLoi.setMargins(dp(8), dp(22), dp(8), dp(26));
        cot.addView(loi, lpLoi);

        TextView nut = Ui.nut(requireContext(), "Dành cho phụ huynh", Ui.XANH, 19);
        nut.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.pinFragment));
        LinearLayout.LayoutParams lpNut = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpNut.setMargins(dp(10), 0, dp(10), 0);
        cot.addView(nut, lpNut);

        themNutDoiBe(cot, lpNut);

        tts.speak("Hết giờ chơi rồi, bé nghỉ ngơi nhé");
    }

    /** Có từ 2 bé trở lên thì cho đổi sang bé khác: giờ của mỗi bé được tính riêng. */
    private void themNutDoiBe(LinearLayout cot, LinearLayout.LayoutParams mau) {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        AppDatabase.IO.execute(() -> {
            int soBe = db.hoSoBeDao().tatCaSync().size();
            cot.post(() -> {
                if (soBe < 2 || !isAdded()) return;
                TextView doi = Ui.nut(requireContext(), "Đổi bé khác", Ui.XANH, 19);
                doi.setOnClickListener(v -> {
                    Bundle b = new Bundle();
                    b.putBoolean(PinFragment.DOI_BE, true);
                    NavHostFragment.findNavController(this).navigate(R.id.pinFragment, b);
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(mau);
                lp.topMargin = dp(10);
                cot.addView(doi, lp);
            });
        });
    }

    /** Quay lại từ khu vực phụ huynh: nếu giới hạn đã nới thì tự đóng màn này. */
    @Override
    public void onResume() {
        super.onResume();
        int beId = new SessionManager(requireContext()).getCurrentBeId();
        if (!new AppSettings(requireContext()).daHetGio(beId)) {
            NavHostFragment.findNavController(this).popBackStack();
        }
    }
}
