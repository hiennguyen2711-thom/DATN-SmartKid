package com.datn.smartkid.ui.game;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.repository.GameRepository;
import com.datn.smartkid.databinding.FragmentGameBinding;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.HoSoGame;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.TtsManager;
import com.datn.smartkid.util.Ui;

import java.util.function.Consumer;

/** Khung chung cho mọi mini game: nút thoát, ô thông tin, bảng câu hướng dẫn, khung chơi. */
public abstract class GameBaseFragment extends Fragment {
    protected FragmentGameBinding binding;
    protected TtsManager tts;
    /** Hồ sơ của bé (cấp độ, bài đã học...). Chỉ có khi game bật canHoSo(); đã nạp xong lúc buildGame chạy. */
    protected HoSoGame hs;
    protected final Handler handler = new Handler(Looper.getMainLooper());
    private boolean daKetThuc = false;
    private long batDau;

    /** Câu hiện trên bảng xanh lúc đầu (game có thể đổi sau). */
    protected abstract String cauHuongDan();

    /** Dựng phần chơi vào khung. Được gọi khi khung đã đo xong kích thước. */
    protected abstract void buildGame(FrameLayout khung);

    /** Game cần biết cấp độ/bài đã học của bé thì trả về true: khung sẽ nạp hồ sơ ở luồng nền rồi mới buildGame. */
    protected boolean canHoSo() { return false; }

    /** Bé bấm nút thoát hoặc nút Back. Game có dữ liệu chưa lưu thì ghi đè để hỏi lại. */
    protected void khiThoat() {
        NavHostFragment.findNavController(this).popBackStack();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TtsManager(requireContext());
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentGameBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        batDau = System.currentTimeMillis();
        binding.btnThoat.setOnClickListener(v -> khiThoat());
        binding.tvHuongDan.setText(cauHuongDan());
        if (!canHoSo()) {
            // post: chờ khung đo xong, lúc đó getWidth()/getHeight() mới có giá trị
            binding.khung.post(() -> {
                if (binding != null) buildGame(binding.khung);
            });
            return;
        }
        // Nạp hồ sơ bé ở luồng nền (đọc Room), xong mới dựng game trên luồng giao diện
        final Context app = requireContext().getApplicationContext();
        final FrameLayout khungView = binding.khung;
        AppDatabase.IO.execute(() -> {
            HoSoGame h;
            try {
                h = HoSoGame.nap(app);
            } catch (RuntimeException e) {
                h = HoSoGame.macDinh();
            }
            final HoSoGame xong = h;
            khungView.post(() -> {
                if (binding == null || !isAdded()) return;
                hs = xong;
                buildGame(binding.khung);
            });
        });
    }

    /** Chưa có nội dung nào để chơi (ví dụ nội dung bài học chưa nạp xong): báo nhẹ rồi quay lại. */
    protected void thieuNoiDung() {
        if (!isAdded()) return;
        Toast.makeText(requireContext(), "Bé học vài bài trước rồi quay lại chơi nhé!", Toast.LENGTH_LONG).show();
        NavHostFragment.findNavController(this).popBackStack();
    }

    /**
     * Màn chọn chủ đề (kế hoạch: Bắn bong bóng, Lật thẻ nhớ "chọn chủ đề hoặc hệ thống chọn theo kỹ năng đang luyện").
     * Kỹ năng bé đang luyện được tô nổi bật và gắn nhãn "Bé đang học".
     */
    protected void chonChuDe(FrameLayout k, Consumer<String> sau) {
        binding.tvHuongDan.setText("Bé chọn chủ đề nhé!");
        tts.speak("Bé muốn chơi chủ đề nào?");
        k.removeAllViews();
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        String[] ky = {Constants.CHU, Constants.SO, Constants.MAU, Constants.HINH};
        String[] bieuTuong = {"🔤", "🔢", "🎨", "🔷"};
        int caoO = caoKhung(k) / 2 - dp(12);
        int vong = Math.max(dp(44), Math.min(dp(72), caoO - dp(60)));
        for (int r = 0; r < 2; r++) {
            LinearLayout hang = new LinearLayout(requireContext());
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int c = 0; c < 2; c++) {
                int i = r * 2 + c;
                hang.addView(oChuDe(ky[i], bieuTuong[i], vong, ky[i].equals(hs.kyDangLuyen), sau));
            }
        }
    }

    private View oChuDe(String ky, String bieuTuong, int vong, boolean dangHoc, Consumer<String> sau) {
        LinearLayout o = new LinearLayout(requireContext());
        o.setOrientation(LinearLayout.VERTICAL);
        o.setGravity(Gravity.CENTER);
        o.setBackgroundResource(Constants.ruyBangRes(ky));
        o.setPadding(dp(4), dp(2), dp(4), dp(2 + 6));            // +6dp bóng đáy
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        o.setLayoutParams(lp);

        FrameLayout hop = new FrameLayout(requireContext());
        hop.setBackgroundResource(R.drawable.bg_ring);
        hop.addView(Ui.emoji(requireContext(), bieuTuong,
                vong / getResources().getDisplayMetrics().density * 0.5f),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
        o.addView(hop, new LinearLayout.LayoutParams(vong, vong));

        TextView ten = Ui.chu(requireContext(), Constants.tenKyNang(ky), 18, true);
        ten.setTextColor(Color.WHITE);
        ten.setShadowLayer(1f, 0f, dp(2), Ui.INK);
        ten.setGravity(Gravity.CENTER);
        ten.setMaxLines(1);
        LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpT.topMargin = dp(6);
        o.addView(ten, lpT);

        if (dangHoc) {
            TextView nhan = Ui.chu(requireContext(), "Bé đang học", 13, true);
            nhan.setTextColor(Color.WHITE);
            nhan.setShadowLayer(1f, 0f, dp(1), Ui.INK);
            nhan.setGravity(Gravity.CENTER);
            o.addView(nhan, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        o.setOnClickListener(v -> sau.accept(ky));
        return o;
    }

    /** Tính lại giờ chơi từ lúc này (sau khi bé đã chọn xong chủ đề). */
    protected void batDauLai() { batDau = System.currentTimeMillis(); }

    protected void thongTin(String s) {
        if (binding == null) return;
        binding.tvThongTin.setVisibility(View.VISIBLE);
        binding.tvThongTin.setText(s);
    }

    protected int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    /** Bề rộng dùng được bên trong khung chơi (đã trừ đệm). */
    protected int rongKhung(FrameLayout k) {
        return k.getWidth() - k.getPaddingLeft() - k.getPaddingRight();
    }

    /** Chiều cao dùng được bên trong khung chơi (đã trừ đệm). */
    protected int caoKhung(FrameLayout k) {
        return k.getHeight() - k.getPaddingTop() - k.getPaddingBottom();
    }

    /** Lưu kết quả rồi mở màn Kết quả (dùng lại ResultFragment của bài học). */
    protected void ketThuc(String maGame, int diem, int sao) {
        if (daKetThuc || !isAdded()) return;
        daKetThuc = true;
        handler.removeCallbacksAndMessages(null);
        int giay = (int) ((System.currentTimeMillis() - batDau) / 1000);
        new GameRepository(requireActivity().getApplication()).luu(maGame, diem, sao, giay);

        NavController nav = NavHostFragment.findNavController(this);
        int hienTai = nav.getCurrentDestination().getId();
        Bundle b = new Bundle();
        b.putInt("sao", sao);
        b.putInt("diem", diem);
        b.putInt("baiHocId", -1);
        b.putString("loaiBai", "GAME");
        b.putInt("dich", hienTai);   // nút Làm lại sẽ quay về đúng game này
        nav.navigate(R.id.resultFragment, b,
                new NavOptions.Builder().setPopUpTo(hienTai, true).build());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);   // dừng mọi bộ đếm giờ đang chờ
        binding = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Sfx.giaiPhong();
        tts.shutdown();
    }
}