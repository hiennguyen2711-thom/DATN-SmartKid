package com.datn.smartkid.ui.lesson;

import android.animation.ObjectAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.databinding.FragmentTracNghiemBinding;
import com.datn.smartkid.util.LessonVisuals;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TracNghiemFragment extends BaseLessonFragment {
    private FragmentTracNghiemBinding binding;
    private boolean daNap = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTracNghiemBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        vm.baiHoc(baiHocId).observe(getViewLifecycleOwner(), bai -> {
            if (bai != null && !daNap) { daNap = true; hienBai(bai); }   // chỉ nạp 1 lần
        });
    }
    private int daDem = 0;

    /** Bé chạm từng quả táo để đếm; mỗi lần chạm đọc to số thứ tự. */
    private void hienVatDem(BaiHoc bai) {
        int n;
        try { n = Integer.parseInt(bai.dapAn); } catch (NumberFormatException e) { return; }
        binding.gridVat.setVisibility(View.VISIBLE);
        for (int i = 0; i < n; i++) {
            TextView tv = new TextView(requireContext());
            tv.setText("🍎");
            tv.setTextSize(44);
            tv.setPadding(dp(8), dp(4), dp(8), dp(4));
            tv.setOnClickListener(v -> {
                if (v.getAlpha() < 1f) return;        // quả này đã đếm rồi
                v.setAlpha(0.35f);
                daDem++;
                tts.speak(String.valueOf(daDem));
            });
            binding.gridVat.addView(tv);
        }
    }

    private void hienBai(BaiHoc bai) {
        if ("DEM".equals(bai.loaiBai)) hienVatDem(bai);
        binding.tvCauHoi.setText(bai.cauHoi);
        binding.tvHinh.setText(LessonVisuals.hinh(bai));
        binding.btnLoa.setOnClickListener(v -> tts.speak(bai.cauHoi));
        tts.speak(bai.cauHoi);

        List<String> ds = new ArrayList<>(Arrays.asList(bai.luaChon.split(",")));
        Collections.shuffle(ds);                       // đảo vị trí đáp án mỗi lần
        for (String lc : ds) {
            MaterialButton btn = new MaterialButton(requireContext());
            btn.setText(LessonVisuals.nhan(lc));
            btn.setTextSize(36);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            p.width = 0;
            p.height = dp(110);
            p.setMargins(dp(8), dp(8), dp(8), dp(8));
            btn.setLayoutParams(p);
            btn.setOnClickListener(v -> chon(btn, lc, bai));
            binding.gridDapAn.addView(btn);
        }
    }

    private void chon(MaterialButton btn, String lc, BaiHoc bai) {
        if (lc.equals(bai.dapAn)) {
            btn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            for (int i = 0; i < binding.gridDapAn.getChildCount(); i++) {
                View c = binding.gridDapAn.getChildAt(i);
                if (c != btn) c.setEnabled(false);
            }
            tts.speak("Giỏi quá!");
            binding.getRoot().postDelayed(this::ketThuc, 1300);
        } else {
            vm.saiMot();
            btn.setEnabled(false);                     // đáp án sai bị mờ đi
            ObjectAnimator.ofFloat(btn, "translationX", 0, 25, -25, 15, -15, 0)
                    .setDuration(400).start();         // lắc nhẹ, không phạt
            tts.speak("Thử lại nào");
        }
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
