package com.datn.smartkid.ui.assistant;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.datn.smartkid.R;
import com.datn.smartkid.data.repository.AiRepository;
import com.datn.smartkid.ui.game.GameBaseFragment;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.SessionManager;

import java.util.ArrayList;

public class TroLyFragment extends GameBaseFragment {
    private AiRepository repo;
    private int beId;
    private TextView tvTraLoi;
    private boolean dangHoi = false;

    // Hộp thoại nhận giọng nói của hệ thống: bé nói xong thì trả về danh sách câu nhận ra được
    private final ActivityResultLauncher<Intent> mic = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), r -> {
                if (r.getResultCode() != Activity.RESULT_OK || r.getData() == null) return;
                ArrayList<String> kq = r.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (kq != null && !kq.isEmpty()) hoi(kq.get(0));
            });

    @Override protected String cauHuongDan() { return "Mình là trợ lý của bé!"; }

    @Override
    protected void buildGame(FrameLayout k) {
        repo = new AiRepository(requireContext());
        beId = new SessionManager(requireContext()).getCurrentBeId();

        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(10), dp(10), dp(10), dp(10));
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Khung lời của trợ lý
        ScrollView cuon = new ScrollView(requireContext());
        tvTraLoi = new TextView(requireContext(), null, 0, R.style.SK_Text_Title);
        tvTraLoi.setTextSize(22);
        tvTraLoi.setGravity(Gravity.CENTER);
        tvTraLoi.setBackgroundResource(R.drawable.bg_card);   // bo 24dp: câu trả lời dài không bị góc tròn cắt
        tvTraLoi.setPadding(dp(20), dp(20), dp(20), dp(20 + 5));
        cuon.addView(tvTraLoi);
        cot.addView(cuon, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (!new AppSettings(requireContext()).troLy()) {
            tvTraLoi.setText("Nhờ bố mẹ bật Trợ lý ảo trong Khu vực phụ huynh nhé!");
            return;
        }
        String chao = "Xin chào! Bé muốn nghe kể chuyện, chơi đố vui hay học chữ nào?";
        tvTraLoi.setText(chao);
        tts.speak(chao);

        // Các gợi ý: nhãn hiện trên nút và câu thật sự gửi cho trợ lý
        String[][] goiY = {
                {"📖 Kể chuyện", "Kể cho bé nghe một câu chuyện ngắn nhé"},
                {"❓ Đố vui", "Đố bé một câu đố vui nhé"},
                {"🔤 Học chữ", "Dạy bé một chữ cái mới nhé"},
                {"🔢 Học số", "Dạy bé đếm số nhé"}};
        HorizontalScrollView cuonChip = new HorizontalScrollView(requireContext());
        cuonChip.setHorizontalScrollBarEnabled(false);
        LinearLayout hang = new LinearLayout(requireContext());
        cuonChip.addView(hang);
        for (String[] g : goiY) {
            TextView chip = new TextView(requireContext(), null, 0, R.style.SK_Btn_White);
            chip.setText(g[0]);
            chip.setTextSize(17);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(dp(4), dp(8), dp(4), dp(4));
            hang.addView(chip, lp);
            chip.setOnClickListener(v -> hoi(g[1]));
        }
        cot.addView(cuonChip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView nutMic = new TextView(requireContext(), null, 0, R.style.SK_Btn_Green);
        nutMic.setText("🎤 Bé nói");
        nutMic.setOnClickListener(v -> moMic());
        cot.addView(nutMic, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void moMic() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bé nói đi nào");
        try {
            mic.launch(i);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(),
                    "Máy chưa hỗ trợ nghe giọng nói, bé chạm vào các gợi ý nhé", Toast.LENGTH_LONG).show();
        }
    }

    private void hoi(String tin) {
        if (dangHoi) return;                       // đang chờ AI thì bỏ qua lần chạm tiếp
        dangHoi = true;
        tvTraLoi.setText("Để mình nghĩ một chút nhé...");
        repo.hoi(beId, tin, new AiRepository.KetQuaTroLy() {
            @Override public void xong(String traLoi, boolean biLoc) {
                dangHoi = false;
                if (binding == null) return;       // bé đã thoát màn hình
                tvTraLoi.setText(traLoi);
                tts.speak(traLoi);
            }
            @Override public void loi(String thongBao) {
                dangHoi = false;
                if (binding == null) return;
                tvTraLoi.setText(thongBao);
            }
        });
    }
}