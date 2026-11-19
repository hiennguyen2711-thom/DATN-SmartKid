package com.datn.smartkid.ui.lesson;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.databinding.FragmentResultBinding;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.LessonRouter;
import com.datn.smartkid.util.NghiNgoi;
import com.datn.smartkid.util.TtsManager;

public class ResultFragment extends Fragment {
    private FragmentResultBinding binding;
    private TtsManager tts;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentResultBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle a = requireArguments();
        int sao = a.getInt("sao"), diem = a.getInt("diem"), baiHocId = a.getInt("baiHocId");
        String loaiBai = a.getString("loaiBai", "");

        String khen = sao == 3 ? "Tuyệt vời!" : (sao == 2 ? "Giỏi lắm!" : "Cố gắng lên nào!");
        binding.tvKhen.setText(khen);
        binding.tvDiem.setText("Điểm: " + diem);
        if ("GAME".equals(loaiBai)) {                  // kết quả của trò chơi: đổi chữ nút cho đúng
            binding.btnDanhSach.setText("Về trò chơi");
            binding.btnLamLai.setText("Chơi lại");
        }
        tts = new TtsManager(requireContext());
        // Sau mỗi 6 bài học (không tính trò chơi) nhắc bé nghỉ mắt một chút
        boolean nghi = !"GAME".equals(loaiBai) && NghiNgoi.ghiNhanBai();
        if (nghi) {
            binding.tvDiem.setText("Điểm: " + diem + "\nBé nghỉ ngơi một chút nhé!");
            tts.speak(khen + " Bé nghỉ ngơi một chút nhé!");
        } else {
            tts.speak(khen);
        }

        // Ba ngôi sao hiện lần lượt: mờ -> rõ, nhỏ -> to; bút chì nhún mừng
        ImageView[] sao3 = {binding.imgSao1, binding.imgSao2, binding.imgSao3};
        for (int i = 0; i < 3; i++) {
            ImageView s = sao3[i];
            s.setImageResource(i < sao ? R.drawable.ic_star : R.drawable.ic_star_off);
            Anim.popIn(s, 300L * i + 200);
        }
        Anim.popIn(binding.tvKhen, 100);
        binding.imgMascot.postDelayed(() -> { if (binding != null) Anim.hop(binding.imgMascot); }, 900);

        NavController nav = NavHostFragment.findNavController(this);
        binding.btnDanhSach.setOnClickListener(v -> nav.popBackStack());
        binding.btnLamLai.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putInt("baiHocId", baiHocId);
            b.putString("loaiBai", loaiBai);
            b.putInt("soLanLam", a.getInt("soLanLam", 0));
            nav.navigate(a.getInt("dich", 0) != 0 ? a.getInt("dich") : LessonRouter.diemDen(loaiBai), b,
                    new NavOptions.Builder().setPopUpTo(R.id.resultFragment, true).build());
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        tts.shutdown();
        binding = null;
    }
}
