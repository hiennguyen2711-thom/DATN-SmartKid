package com.datn.smartkid.ui.lesson;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.databinding.FragmentToChuBinding;

public class ToChuFragment extends BaseLessonFragment {
    private FragmentToChuBinding binding;
    private boolean daNap = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentToChuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.btnXoa.setOnClickListener(v -> binding.tracing.xoa());
        binding.btnXong.setOnClickListener(v -> kiemTra());

        vm.baiHoc(baiHocId).observe(getViewLifecycleOwner(), bai -> {
            if (bai == null || daNap) return;
            daNap = true;
            binding.tvCauHoi.setText(bai.cauHoi);
            binding.tracing.setChu(bai.dapAn);          // chữ cần tô nằm ở cột dapAn
            binding.btnLoa.setOnClickListener(v -> tts.speak(bai.docLen()));
            tts.speak(bai.docLen());
        });
    }

    private void kiemTra() {
        int pct = binding.tracing.tinhPhanTram();
        if (pct >= 60) {                                // ngưỡng đạt: 60% diện tích chữ
            tts.speak("Bé tô đẹp quá!");
            binding.getRoot().postDelayed(this::ketThuc, 1400);
        } else {
            vm.saiMot();
            tts.speak("Bé tô thêm nữa nhé");
            Toast.makeText(requireContext(), "Mới tô được " + pct + "%", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
