package com.datn.smartkid.ui.lesson;

import android.content.ClipData;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.databinding.FragmentKeoThaBinding;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Dùng cho: KEO_THA (ghép từ bằng thẻ chữ) và PHAN_LOAI (kéo đúng hình vào ô). */
public class KeoThaFragment extends BaseLessonFragment {
    private FragmentKeoThaBinding binding;
    private String[] dung;            // mã đúng của từng ô, theo thứ tự
    private int soDung = 0;
    private int cardDp = 76;
    private boolean laHinh = false;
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
        laHinh = "PHAN_LOAI".equals(bai.loaiBai);
        binding.tvCauHoi.setText(bai.cauHoi);
        binding.btnLoa.setOnClickListener(v -> tts.speak(bai.docLen()));
        tts.speak(bai.docLen());

        // NFC: gộp chữ + dấu thành một ký tự để mỗi chữ là đúng một ô
        String d = Normalizer.normalize(bai.dapAn, Normalizer.Form.NFC);
        if (laHinh) {
            dung = new String[]{d};
        } else {
            dung = new String[d.length()];
            for (int i = 0; i < d.length(); i++) dung[i] = String.valueOf(d.charAt(i));
        }

        List<String> the = new ArrayList<>(Arrays.asList(
                Normalizer.normalize(bai.luaChon, Normalizer.Form.NFC).split(",")));
        Collections.shuffle(the);

        // Thẻ nhỏ lại khi có nhiều thẻ để vừa một hàng
        float rongDp = getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density;
        cardDp = Math.max(48, Math.min(76, (int) ((rongDp - 40) / the.size()) - 14));

        for (int i = 0; i < dung.length; i++) binding.layoutO.addView(taoO(i));
        for (String t : the) binding.layoutThe.addView(taoThe(t));
    }

    private int mauHinh(String ma) {
        ContentStore.Hinh h = ContentStore.get(requireContext()).hinhTheoMa(ma);
        return h != null ? Color.parseColor(h.hex) : Color.GRAY;
    }

    /** View hiển thị một mã: hình vẽ hoặc chữ. */
    private View taoHienThi(String ma) {
        if (laHinh) {
            ShapeView sv = new ShapeView(requireContext());
            sv.setHinh(ma, mauHinh(ma));
            return sv;
        }
        TextView tv = new TextView(requireContext());
        tv.setText(ma);
        tv.setTextSize(cardDp >= 60 ? 38 : 30);
        tv.setTypeface(Fonts.chuHoc(requireContext()));       // chữ kiểu sách tập đọc
        tv.setTextColor(0xFF33285A);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, 0, 0, dp(3));
        return tv;
    }

    private View taoThe(String ma) {
        View v = taoHienThi(ma);
        v.setTag(ma);                                   // mã thật nằm ở tag
        if (!laHinh) v.setBackgroundResource(R.drawable.bg_the);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(cardDp), dp(cardDp));
        p.setMargins(dp(6), dp(6), dp(6), dp(6));
        v.setLayoutParams(p);
        v.setOnTouchListener((view, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                view.startDragAndDrop(ClipData.newPlainText("ma", ma),
                        new View.DragShadowBuilder(view), view, 0);
                return true;
            }
            return false;
        });
        return v;
    }

    private FrameLayout taoO(int idx) {
        FrameLayout f = new FrameLayout(requireContext());
        f.setBackgroundResource(R.drawable.bg_o_trong);
        f.setTag(idx);
        int kt = laHinh ? 96 : Math.max(60, cardDp + 8);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(kt), dp(kt));
        p.setMargins(dp(8), dp(8), dp(8), dp(8));
        f.setLayoutParams(p);
        f.setOnDragListener(this::keoVaoO);
        return f;
    }

    private boolean keoVaoO(View o, DragEvent e) {
        switch (e.getAction()) {
            case DragEvent.ACTION_DROP:
                View the = (View) e.getLocalState();
                String ma = (String) the.getTag();
                FrameLayout o2 = (FrameLayout) o;
                int idx = (int) o.getTag();
                if (o2.getChildCount() > 0) return true;           // ô đã có thẻ
                if (dung[idx].equals(ma)) {
                    View hien = taoHienThi(ma);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                    lp.setMargins(dp(8), dp(8), dp(8), dp(8));
                    o2.addView(hien, lp);
                    o2.setBackgroundResource(R.drawable.bg_the);
                    Anim.pop(o2);
                    the.setVisibility(View.INVISIBLE);
                    soDung++;
                    if (soDung == dung.length) {
                        tts.speak(laHinh ? tenHinh(ma)
                                : TextUtils.join("", dung).toLowerCase(new Locale("vi", "VN")));
                        binding.getRoot().postDelayed(this::ketThuc, 1500);
                    } else {
                        tts.speak("Đúng rồi");
                    }
                } else {
                    vm.saiMot();
                    tts.speak("Chưa đúng, thử lại nhé");
                }
                return true;
            default:
                return true;     // DRAG_STARTED phải trả true thì ô mới nhận được DROP
        }
    }

    private String tenHinh(String ma) {
        String t = ContentStore.get(requireContext()).nhan(ma);
        return t == null ? ma : t.toLowerCase(new Locale("vi", "VN"));
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
