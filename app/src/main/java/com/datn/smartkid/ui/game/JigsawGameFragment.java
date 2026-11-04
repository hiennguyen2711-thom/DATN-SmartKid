package com.datn.smartkid.ui.game;

import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.ui.lesson.TangramView;

import java.util.List;
import java.util.Random;

public class JigsawGameFragment extends GameBaseFragment {
    private int sai = 0;

    @Override protected String cauHuongDan() { return "Kéo các mảnh vào đúng chỗ"; }

    @Override
    protected void buildGame(FrameLayout k) {
        List<ContentStore.Puzzle> ds = ContentStore.get(requireContext()).puzzle;
        ContentStore.Puzzle p = ds.get(new Random().nextInt(ds.size()));
        binding.tvHuongDan.setText("Ghép " + p.ten);
        tts.speak("Ghép " + p.ten);

        TangramView tg = new TangramView(requireContext(), null);
        k.addView(tg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        tg.setListener(new TangramView.Listener() {
            @Override public void onXong() {
                tts.speak("Bé ghép xong rồi!");
                int sao = sai == 0 ? 3 : (sai <= 2 ? 2 : 1);
                int diem = Math.max(0, 100 - 15 * sai);
                handler.postDelayed(() -> ketThuc("GHEP_HINH", diem, sao), 1500);
            }
            @Override public void onThaSai() {
                sai++;
                tts.speak("Thử chỗ khác nhé");
            }
        });
        tg.setPuzzle(p);
    }
}