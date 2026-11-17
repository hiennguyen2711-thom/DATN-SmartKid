package com.datn.smartkid.ui.game;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.repository.GameRepository;
import com.datn.smartkid.databinding.FragmentGameBinding;
import com.datn.smartkid.util.Sfx;
import com.datn.smartkid.util.TtsManager;

/** Khung chung cho mọi mini game: nút thoát, ô thông tin, bảng câu hướng dẫn, khung chơi. */
public abstract class GameBaseFragment extends Fragment {
    protected FragmentGameBinding binding;
    protected TtsManager tts;
    protected final Handler handler = new Handler(Looper.getMainLooper());
    private boolean daKetThuc = false;
    private long batDau;

    /** Câu hiện trên bảng xanh lúc đầu (game có thể đổi sau). */
    protected abstract String cauHuongDan();

    /** Dựng phần chơi vào khung. Được gọi khi khung đã đo xong kích thước. */
    protected abstract void buildGame(FrameLayout khung);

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
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.tvHuongDan.setText(cauHuongDan());
        // post: chờ khung đo xong, lúc đó getWidth()/getHeight() mới có giá trị
        binding.khung.post(() -> {
            if (binding != null) buildGame(binding.khung);
        });
    }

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