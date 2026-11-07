package com.datn.smartkid.ui.parent;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.ui.game.GameBaseFragment;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.SessionManager;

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
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView trang = new TextView(requireContext());
        trang.setText("🌙");
        trang.setTextSize(80);
        trang.setGravity(Gravity.CENTER);
        cot.addView(trang);

        TextView loi = new TextView(requireContext(), null, 0, R.style.SK_Text_Title);
        loi.setText("Bé nghỉ ngơi nhé! Mai mình chơi tiếp.");
        loi.setGravity(Gravity.CENTER);
        loi.setPadding(dp(16), dp(8), dp(16), dp(16));
        cot.addView(loi);

        TextView nut = new TextView(requireContext(), null, 0, R.style.SK_Btn_Green);
        nut.setText("Dành cho phụ huynh");
        nut.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.pinFragment));
        cot.addView(nut);

        tts.speak("Hết giờ chơi rồi, bé nghỉ ngơi nhé");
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