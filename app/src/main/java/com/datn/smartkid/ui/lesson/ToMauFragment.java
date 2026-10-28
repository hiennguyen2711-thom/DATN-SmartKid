package com.datn.smartkid.ui.lesson;

import android.graphics.Bitmap;
import android.graphics.Canvas;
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

import com.datn.smartkid.databinding.FragmentToMauBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ToMauFragment extends BaseLessonFragment {
    private static final String[] BANG_MAU = {
            "#F44336", "#FFEB3B", "#4CAF50", "#2196F3", "#FF9800", "#9C27B0"};

    private FragmentToMauBinding binding;
    private boolean daNap = false;
    private final List<GradientDrawable> chams = new ArrayList<>();

    @Nullable
    @Override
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
            if (daTo >= tong) {
                tts.speak("Chú gà đẹp quá!");
                Bitmap bm = Bitmap.createBitmap(
                        binding.fillView.getWidth(),
                        binding.fillView.getHeight(),
                        Bitmap.Config.ARGB_8888
                );
                binding.fillView.draw(new Canvas(bm));
                try (FileOutputStream out = new FileOutputStream(
                        new File(requireContext().getFilesDir(), "tranh_" + System.currentTimeMillis() + ".png"))) {
                    bm.compress(Bitmap.CompressFormat.PNG, 100, out);
                } catch (IOException ignored) {}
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
            binding.tvCauHoi.setText(bai.cauHoi);
            binding.btnLoa.setOnClickListener(v -> tts.speak(bai.cauHoi));
            tts.speak(bai.cauHoi);
        });
    }

    private void taoBangMau() {
        for (int i = 0; i < BANG_MAU.length; i++) {
            final int mau = Color.parseColor(BANG_MAU[i]);
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(mau);
            gd.setStroke(dp(4), i == 0 ? Color.BLACK : Color.TRANSPARENT);   // ô đầu được chọn sẵn
            chams.add(gd);

            View cham = new View(requireContext());
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(48), dp(48));
            p.setMargins(dp(6), dp(6), dp(6), dp(6));
            cham.setLayoutParams(p);
            cham.setBackground(gd);
            final int vt = i;
            cham.setOnClickListener(v -> {
                binding.fillView.setMau(mau);
                for (int k = 0; k < chams.size(); k++)
                    chams.get(k).setStroke(dp(4), k == vt ? Color.BLACK : Color.TRANSPARENT);
            });
            binding.layoutBang.addView(cham);
        }
        binding.fillView.setMau(Color.parseColor(BANG_MAU[0]));
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
