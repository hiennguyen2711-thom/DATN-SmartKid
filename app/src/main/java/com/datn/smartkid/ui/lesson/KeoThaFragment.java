package com.datn.smartkid.ui.lesson;

import android.content.ClipData;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.databinding.FragmentKeoThaBinding;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class KeoThaFragment extends BaseLessonFragment {
    private FragmentKeoThaBinding binding;
    private String[] dung;           // chữ đúng của từng ô, theo thứ tự
    private int soDung = 0;
    private boolean daNap = false;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentKeoThaBinding.inflate(inflater, container, false);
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

        // NFC: gộp "O" + dấu huyền thành một ký tự "Ò" để mỗi chữ là 1 ô
        String d = Normalizer.normalize(bai.dapAn, Normalizer.Form.NFC);
        dung = new String[d.length()];
        for (int i = 0; i < d.length(); i++) dung[i] = String.valueOf(d.charAt(i));
        for (int i = 0; i < dung.length; i++) binding.layoutO.addView(taoO(i));

        List<String> the = new ArrayList<>(Arrays.asList(
                Normalizer.normalize(bai.luaChon, Normalizer.Form.NFC).split(",")));
        Collections.shuffle(the);
        for (String t : the) binding.layoutThe.addView(taoThe(t));
    }

    private TextView taoThe(String chu) {
        TextView tv = new TextView(requireContext());
        tv.setText(chu);
        tv.setTextSize(36);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundResource(R.drawable.bg_the);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(76), dp(76));
        p.setMargins(dp(8), dp(8), dp(8), dp(8));
        tv.setLayoutParams(p);
        // Chạm xuống là bắt đầu kéo; thông tin mang theo là chữ trên thẻ
        tv.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                v.performClick(); // Thêm dòng này để hết cảnh báo Accessibility
                ClipData cd = ClipData.newPlainText("chu", chu);
                v.startDragAndDrop(cd, new View.DragShadowBuilder(v), v, 0);
                return true;
            }
            return false;
        });
        return tv;
    }

    private TextView taoO(int idx) {
        TextView tv = new TextView(requireContext());
        tv.setTextSize(36);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackgroundResource(R.drawable.bg_o_trong);
        tv.setTag(idx);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(84), dp(84));
        p.setMargins(dp(8), dp(8), dp(8), dp(8));
        tv.setLayoutParams(p);
        tv.setOnDragListener(this::keoVaoO);
        return tv;
    }

    private boolean keoVaoO(View o, DragEvent e) {
        if (e.getAction() == DragEvent.ACTION_DROP) {
            View the = (View) e.getLocalState();
            String chu = ((TextView) the).getText().toString();
            TextView oTv = (TextView) o;
            int idx = (int) o.getTag();
            if (oTv.getText().length() > 0) return true;       // ô đã có chữ
            if (dung[idx].equals(chu)) {
                oTv.setText(chu);
                oTv.setBackgroundResource(R.drawable.bg_the);
                the.setVisibility(View.INVISIBLE);
                soDung++;
                if (soDung == dung.length) {
                    tts.speak(String.join("", dung));            // đọc cả từ vừa ghép
                    binding.getRoot().postDelayed(this::ketThuc, 1500);
                } else {
                    tts.speak(chu);
                }
            } else {
                vm.saiMot();
                tts.speak("Chưa đúng, thử lại nhé");
            }
        }
        return true; // Phải trả true để nhận các sự kiện kéo
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
