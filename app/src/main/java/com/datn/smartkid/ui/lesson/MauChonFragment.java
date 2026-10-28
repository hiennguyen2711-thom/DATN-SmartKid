package com.datn.smartkid.ui.lesson;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.databinding.FragmentMauChonBinding;
import com.datn.smartkid.util.ColorData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MauChonFragment extends BaseLessonFragment {
    private static final int SO_CAN_TIM = 3;
    private FragmentMauChonBinding binding;
    private boolean daNap = false;
    private int daTim = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMauChonBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        vm.baiHoc(baiHocId).observe(getViewLifecycleOwner(), bai -> {
            if (bai != null && !daNap) { daNap = true; hienBai(bai); }
        });
    }

    private void hienBai(BaiHoc bai) {
        binding.tvCauHoi.setText(bai.cauHoi);
        binding.btnLoa.setOnClickListener(v -> tts.speak(bai.cauHoi));
        tts.speak(bai.cauHoi);

        String[] dungArr = ColorData.EMOJI.get(bai.dapAn);
        if (dungArr == null) return;
        List<String> dung = new ArrayList<>(Arrays.asList(dungArr));
        Collections.shuffle(dung);
        Set<String> dungSet = new HashSet<>(dung);

        // 3 đồ vật đúng màu + 3 đồ vật khác màu, rồi xáo trộn
        List<String> items = new ArrayList<>(dung.subList(0, SO_CAN_TIM));
        List<String> khac = new ArrayList<>();
        for (Map.Entry<String, String[]> en : ColorData.EMOJI.entrySet()) {
            if (!en.getKey().equals(bai.dapAn)) khac.addAll(Arrays.asList(en.getValue()));
        }
        Collections.shuffle(khac);
        items.addAll(khac.subList(0, 3));
        Collections.shuffle(items);

        for (String e : items) binding.gridVat.addView(taoVat(e, dungSet.contains(e)));
    }

    private TextView taoVat(String emoji, boolean laDung) {
        TextView tv = new TextView(requireContext());
        tv.setText(emoji);
        tv.setTextSize(52);
        tv.setGravity(Gravity.CENTER);
        GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f));
        p.width = 0;
        p.height = dp(120);
        p.setMargins(dp(6), dp(6), dp(6), dp(6));
        tv.setLayoutParams(p);

        tv.setOnClickListener(v -> {
            if (laDung) {
                v.setEnabled(false);
                v.setBackgroundResource(R.drawable.bg_the);        // đồ vật "sáng lên"
                v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(200).start();
                daTim++;
                if (daTim == SO_CAN_TIM) {
                    tts.speak("Bé giỏi quá, tìm đủ rồi!");
                    binding.getRoot().postDelayed(this::ketThuc, 1500);
                } else {
                    tts.speak("Đúng rồi");
                }
            } else {
                vm.saiMot();
                lac(v);
                tts.speak("Không phải màu này");
            }
        });
        return tv;
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}