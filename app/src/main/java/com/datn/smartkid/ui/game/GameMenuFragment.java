package com.datn.smartkid.ui.game;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.util.Ui;

public class GameMenuFragment extends GameBaseFragment {

    @Override protected String cauHuongDan() { return "Chọn trò chơi nào!"; }

    @Override
    protected void buildGame(FrameLayout khung) {
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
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

        // Vòng tròn chứa biểu tượng co giãn theo chiều cao ô để máy thấp không bị tràn
        int caoO = caoKhung(khung) / 3 - dp(12);
        int vong = Math.max(dp(44), Math.min(dp(76), caoO - dp(56)));

        for (int r = 0; r < 3; r++) {
            LinearLayout hang = new LinearLayout(requireContext());
            hang.setOrientation(LinearLayout.HORIZONTAL);
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int c = 0; c < 2; c++) {
                int i = r * 2 + c;
                hang.addView(taoO(ds[i][0], ds[i][1], nen[i], dich[i], vong));
            }
        }
    }

    private View taoO(String bieuTuong, String ten, int nenRes, int dich, int vong) {
        LinearLayout o = new LinearLayout(requireContext());
        o.setOrientation(LinearLayout.VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setBackgroundResource(nenRes);
        o.setPadding(dp(4), dp(2), dp(4), dp(2 + 6));        // +6dp bóng đáy: nội dung nằm giữa mặt ô
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        o.setLayoutParams(lp);

        // Biểu tượng nằm trong vòng trắng riêng, tên trò chơi là chữ riêng bên dưới
        FrameLayout hop = new FrameLayout(requireContext());
        hop.setBackgroundResource(R.drawable.bg_ring);
        float coEmoji = vong / requireContext().getResources().getDisplayMetrics().density * 0.5f;
        hop.addView(Ui.emoji(requireContext(), bieuTuong, coEmoji), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        o.addView(hop, new LinearLayout.LayoutParams(vong, vong));

        TextView nhan = Ui.chu(requireContext(), ten, 18, true);
        nhan.setTextColor(Color.WHITE);
        nhan.setShadowLayer(1f, 0f, dp(2), Ui.INK);
        nhan.setGravity(Gravity.CENTER);
        nhan.setMaxLines(1);
        LinearLayout.LayoutParams lpN = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpN.topMargin = dp(6);
        o.addView(nhan, lpN);

        o.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(dich));
        return o;
    }
}
