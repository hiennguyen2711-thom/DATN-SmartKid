package com.datn.smartkid.ui.game;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;

public class GameMenuFragment extends GameBaseFragment {

    @Override protected String cauHuongDan() { return "Chọn trò chơi nào!"; }

    @Override
    protected void buildGame(FrameLayout khung) {
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(6), dp(6), dp(6), dp(10));
        khung.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        String[][] ds = {
                {"🎈", "Bắn bong bóng"}, {"🧩", "Ghép hình"},
                {"🃏", "Lật thẻ nhớ"}, {"🏁", "Đua con vật"},
                {"🎨", "Vẽ sáng tạo"}, {"⭐", "Nhiệm vụ"}};
        int[] dich = {R.id.bubbleGameFragment, R.id.jigsawGameFragment,
                R.id.memoryGameFragment, R.id.raceGameFragment,
                R.id.drawGameFragment, R.id.questFragment};
        int[] nen = {R.drawable.bg_chunk_coral, R.drawable.bg_chunk_green,
                R.drawable.bg_chunk_violet, R.drawable.bg_chunk_amber,
                R.drawable.bg_chunk_sky, R.drawable.bg_chunk_orange};

        for (int r = 0; r < 3; r++) {
            LinearLayout hang = new LinearLayout(requireContext());
            hang.setOrientation(LinearLayout.HORIZONTAL);
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int c = 0; c < 2; c++) {
                int i = r * 2 + c;
                hang.addView(taoO(ds[i][0], ds[i][1], nen[i], dich[i]));
            }
        }
    }

    private View taoO(String bieuTuong, String ten, int nenRes, int dich) {
        LinearLayout o = new LinearLayout(requireContext());
        o.setOrientation(LinearLayout.VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setBackgroundResource(nenRes);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        o.setLayoutParams(lp);

        TextView icon = new TextView(requireContext());
        icon.setText(bieuTuong);
        icon.setTextSize(40);
        TextView nhan = new TextView(requireContext(), null, 0, R.style.SK_Tile_Label);
        nhan.setText(ten);
        nhan.setTextSize(19);
        o.addView(icon);
        o.addView(nhan);

        o.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(dich));
        return o;
    }
}