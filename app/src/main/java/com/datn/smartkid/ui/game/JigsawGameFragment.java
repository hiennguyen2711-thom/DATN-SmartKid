package com.datn.smartkid.ui.game;

import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.ui.lesson.TangramView;
import com.datn.smartkid.util.ChiaManh;
import com.datn.smartkid.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Ghép hình (kế hoạch mục 2). Độ khó theo cấp Hình khối của bé:
 *  - Cấp 1: 3-4 mảnh, chỗ trống có viền màu gợi ý. Cấp 2: 6 mảnh, bớt gợi ý.
 *  - Cấp 3: 8 mảnh, chỉ còn hình bóng, bé tự suy luận theo hình dạng và màu sắc.
 * Hình ghép lấy từ các bài Ghép hình bé đã/đang học ở đúng cấp; các hình cùng cấp trong noi_dung.json được cắt nhỏ
 * thêm (ChiaManh) cho đủ số mảnh. Thả sai mảnh tự bật về khay; sao theo số lần thả sai: 0-1 lần 3 sao, 2-4 lần 2 sao,
 * nhiều hơn 1 sao. Không giới hạn thời gian.
 */
public class JigsawGameFragment extends GameBaseFragment {
    private int sai = 0;

    @Override protected String cauHuongDan() { return "Kéo các mảnh vào đúng chỗ"; }
    @Override protected boolean canHoSo() { return true; }

    @Override
    protected void buildGame(FrameLayout k) {
        int cap = hs.cap(Constants.HINH);
        ContentStore.Puzzle goc = chonHinh(cap);
        if (goc == null) { thieuNoiDung(); return; }
        ContentStore.Puzzle p = chiaTheoCap(goc, cap);

        binding.tvHuongDan.setText("Ghép " + p.ten);
        tts.speak("Ghép " + p.ten);
        batDauLai();

        TangramView tg = new TangramView(requireContext(), null);
        tg.setCheDo(cap);
        k.addView(tg, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        tg.setListener(new TangramView.Listener() {
            @Override public void onXong() {
                tts.speak("Giỏi quá! Bé ghép được " + p.ten + " rồi!");   // đọc tên hình vừa ghép
                int sao = sai <= 1 ? 3 : (sai <= 4 ? 2 : 1);
                int diem = Math.max(0, 100 - 10 * sai);
                handler.postDelayed(() -> ketThuc("GHEP_HINH", diem, sao), 1800);
            }
            @Override public void onThaSai() {
                sai++;
                tts.speak("Thử chỗ khác nhé");
            }
        });
        tg.setPuzzle(p);
    }

    /** Hình cùng cấp với bé; ưu tiên hình bé đã làm hoặc đang học, rồi mới tới hình còn lại của cấp. */
    private ContentStore.Puzzle chonHinh(int cap) {
        List<ContentStore.Puzzle> tatCa = ContentStore.get(requireContext()).puzzle;
        List<ContentStore.Puzzle> uuTien = new ArrayList<>(), conLai = new ArrayList<>();
        for (ContentStore.Puzzle p : tatCa) {
            if (p.capDo != cap) continue;
            boolean daBiet = false;
            for (com.datn.smartkid.data.local.entity.BaiHoc b : hs.kho.bai(Constants.HINH)) {
                if (("HINH_GHEP_" + p.ma).equals(b.ma) && (hs.kho.daHocBai(b) || b == hs.kho.baiDangHoc(Constants.HINH))) {
                    daBiet = true;
                    break;
                }
            }
            (daBiet ? uuTien : conLai).add(p);
        }
        List<ContentStore.Puzzle> nguon = uuTien.isEmpty() ? conLai : uuTien;
        if (nguon.isEmpty()) {                     // cấp này không có hình riêng: lấy hình cấp gần nhất thấp hơn
            for (ContentStore.Puzzle p : tatCa) if (p.capDo <= cap) nguon.add(p);
        }
        if (nguon.isEmpty()) return null;
        return nguon.get(new Random().nextInt(nguon.size()));
    }

    /** Số mảnh theo cấp: 3-4 / 6 / 8. Hình gốc ít mảnh hơn thì cắt nhỏ thêm. */
    private ContentStore.Puzzle chiaTheoCap(ContentStore.Puzzle goc, int cap) {
        int muc = cap == 1 ? 4 : (cap == 2 ? 6 : 8);
        if (cap == 1 && goc.manh.size() >= 3) muc = goc.manh.size();       // cấp 1 giữ nguyên 3-4 mảnh
        List<ChiaManh.Mot> in = new ArrayList<>();
        for (ContentStore.Manh m : goc.manh) in.add(new ChiaManh.Mot(m.p, m.mau));
        List<ChiaManh.Mot> ra = ChiaManh.chiaDen(in, muc);

        ContentStore.Puzzle p = new ContentStore.Puzzle();
        p.ma = goc.ma + "_" + ra.size();
        p.ten = goc.ten;
        p.capDo = goc.capDo;
        for (ChiaManh.Mot m : ra) {
            ContentStore.Manh mm = new ContentStore.Manh();
            mm.mau = m.mau;
            mm.p = m.p;
            p.manh.add(mm);
        }
        return p;
    }
}
