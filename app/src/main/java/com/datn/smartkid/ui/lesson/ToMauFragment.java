package com.datn.smartkid.ui.lesson;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.databinding.FragmentToMauBinding;

import java.util.ArrayList;
import java.util.List;

/** Bài TO_MAU: tô màu tranh lấy từ JSON bằng bảng màu lấy từ JSON. */
public class ToMauFragment extends BaseLessonFragment {
    private FragmentToMauBinding binding;
    private boolean daNap = false;
    private final List<GradientDrawable> chams = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentToMauBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        taoBangMau();

        binding.btnXong.setOnClickListener(v -> {
            int daTo = binding.fillView.daTo(), tong = binding.fillView.tong();
            if (tong > 0 && daTo >= tong) {
                tts.speak("Đẹp quá!");
                binding.getRoot().postDelayed(this::ketThuc, 1500);
            } else {
                tts.speak("Bé tô thêm màu nhé");
                Toast.makeText(requireContext(),
                        "Còn " + (tong - daTo) + " phần chưa tô", Toast.LENGTH_SHORT).show();
            }
        });

        vm.baiHoc(baiHocId).observe(getViewLifecycleOwner(), bai -> {
            if (bai == null || daNap) return;
            daNap = true;
            hienBai(bai);
        });
    }

    private void hienBai(BaiHoc bai) {
        binding.tvCauHoi.setText(bai.cauHoi);
        binding.btnLoa.setOnClickListener(v -> tts.speak(bai.docLen()));
        tts.speak(bai.docLen());
        ContentStore.Tranh t = ContentStore.get(requireContext()).tranhTheoMa(bai.dapAn);
        if (t != null) binding.fillView.setTranh(t);
    }

    /** Bảng màu = tất cả màu trong JSON (trừ màu trắng). Màu đang chọn nhô lên và to hơn. */
    private void taoBangMau() {
        final List<View> dots = new ArrayList<>();
        boolean dau = true;
        for (ContentStore.Mau m : ContentStore.get(requireContext()).mau) {
            if (m.ma.equals("TRANG")) continue;
            final int mau = Color.parseColor(m.hex);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(mau);
            gd.setStroke(dp(3), 0xFF33285A);
            chams.add(gd);
            if (dau) binding.fillView.setMau(mau);

            View cham = new View(requireContext());
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(50), dp(50));
            p.setMargins(dp(6), dp(10), dp(6), dp(6));
            cham.setLayoutParams(p);
            cham.setBackground(gd);
            cham.setContentDescription(m.ten);
            dots.add(cham);
            if (dau) nhoLen(cham, true);
            cham.setOnClickListener(v -> {
                binding.fillView.setMau(mau);
                for (View d : dots) nhoLen(d, d == v);
            });
            binding.layoutBang.addView(cham);
            dau = false;
        }
    }

    private void nhoLen(View v, boolean chon) {
        v.animate().scaleX(chon ? 1.22f : 1f).scaleY(chon ? 1.22f : 1f)
                .translationY(chon ? -dp(6) : 0).setDuration(160).start();
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
