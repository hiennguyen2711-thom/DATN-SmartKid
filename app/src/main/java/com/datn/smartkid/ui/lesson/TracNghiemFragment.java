package com.datn.smartkid.ui.lesson;

import android.animation.ObjectAnimator;
import android.graphics.Typeface;
import android.view.Gravity;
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

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.util.ChuMau;
import com.datn.smartkid.databinding.FragmentTracNghiemBinding;
import com.datn.smartkid.util.LessonVisuals;
import com.datn.smartkid.R;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Fonts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Dùng cho: TRAC_NGHIEM, DEM, CONG, TRU. */
public class TracNghiemFragment extends BaseLessonFragment {
    private static final int[] NEN_NUT = {R.drawable.bg_chunk_sky, R.drawable.bg_chunk_green,
            R.drawable.bg_chunk_amber, R.drawable.bg_chunk_pink};

    private FragmentTracNghiemBinding binding;
    private boolean daNap = false;
    private int daDem = 0;
    private TextView nutChoXacNhan;                  // nút chữ đã nghe, đang chờ bé chạm lần nữa để chọn

    @Nullable @Override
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
            if (bai != null && !daNap) { daNap = true; hienBai(bai); }
        });
    }

    /**
     * Đáp án là CHỮ (từ/câu như "Rửa tay", "Bên trái", "Đỏ"...) thì bé chưa biết đọc không tự chọn được.
     * Chữ cái (Aa), số, emoji thì bé nhìn là nhận ra nên không tính.
     */
    private static final java.util.regex.Pattern HAI_CHU_LIEN = java.util.regex.Pattern.compile("\\p{L}{2,}");

    private static boolean laDapAnChu(CharSequence nhan) {
        return nhan != null && HAI_CHU_LIEN.matcher(nhan).find();
    }

    private void hienBai(BaiHoc bai) {
        binding.tvCauHoi.setText(bai.cauHoi);

        List<String> ds = new ArrayList<>(Arrays.asList(bai.luaChon.split(",")));
        if (bai.ma == null || !bai.ma.startsWith("SO_SS_")) Collections.shuffle(ds);   // "Bên trái/Bên phải" giữ đúng vị trí

        // Nhãn từng đáp án; đáp án nào là chữ thì bé phải NGHE được trước khi chọn.
        List<CharSequence> nhanDs = new ArrayList<>();
        List<String> chuDoc = new ArrayList<>();                     // các đáp án chữ theo thứ tự trên màn hình
        for (String lc : ds) {
            ContentStore.Chu chu = ContentStore.get(requireContext()).chuTheoHoa(lc);
            // Chữ cái: hiện hoa in đậm + thường viết tay (Aa, Ăă...); còn lại: màu, hình, số, emoji
            CharSequence nhan = chu != null
                    ? ChuMau.capDoi(requireContext(), chu.hoa, chu.thuong)
                    : LessonVisuals.nhan(requireContext(), lc);
            nhanDs.add(nhan);
            if (chu == null && laDapAnChu(nhan)) chuDoc.add(nhan.toString());
        }
        final boolean coDapAnChu = !chuDoc.isEmpty();
        // Loa đọc câu hỏi rồi đọc luôn các đáp án chữ: "Rửa tay. Đi ngủ. Chạy nhảy."
        final String docDayDu = coDapAnChu
                ? bai.docLen() + " ... " + android.text.TextUtils.join(". ", chuDoc)
                : bai.docLen();
        binding.btnLoa.setOnClickListener(v -> tts.speak(docDayDu));

        // Scaffolding (hỗ trợ giảm dần) cho bài "Chữ và hình":
        //   lần 1: hình gợi ý + đọc to; lần 2: chỉ còn âm thanh gợi ý; lần 3+: bé tự làm (chạm loa nếu cần nghe).
        int lan = requireArguments().getInt("soLanLam", 0);
        boolean baiGoiYHinh = bai.ma != null && bai.ma.startsWith("CHU_HINH_");
        if (!baiGoiYHinh || lan <= 1) {
            // Lần đầu gặp bài có đáp án chữ: tự đọc cả đáp án; các lần sau chỉ đọc câu hỏi, bé chạm loa nếu cần.
            tts.speak(coDapAnChu && lan == 0 ? docDayDu : bai.docLen());
        }

        hienHinh(bai);
        if (baiGoiYHinh && lan >= 1) binding.tvHinh.setVisibility(View.GONE);
        if ("DEM".equals(bai.loaiBai)) hienVatDem(bai);
        capNhatTheHinh();

        for (int i = 0; i < ds.size(); i++) {
            String lc = ds.get(i);
            CharSequence nhan = nhanDs.get(i);
            final boolean nutChu = laDapAnChu(nhan) && ContentStore.get(requireContext()).chuTheoHoa(lc) == null;
            TextView btn = new TextView(requireContext());
            btn.setText(nutChu ? "🔊 " + nhan : nhan);               // biểu tượng loa: chạm để nghe
            btn.setTypeface(Fonts.bold(requireContext()));
            btn.setTextSize(nhan.length() > 3 ? 26 : 46);
            btn.setTextColor(0xFF33285A);
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(dp(6), 0, dp(6), dp(6));      // chừa phần bóng ở đáy nút
            btn.setBackgroundResource(NEN_NUT[i % NEN_NUT.length]);
            btn.setClickable(true);
            GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            p.width = 0;
            p.height = dp(112);
            p.setMargins(dp(8), dp(6), dp(8), dp(6));
            btn.setLayoutParams(p);
            if (nutChu) {
                // Bé chưa đọc được chữ: chạm lần 1 = NGHE đáp án, chạm lần 2 (cùng nút) = CHỌN.
                btn.setOnClickListener(v -> {
                    if (nutChoXacNhan == btn) {                      // đã nghe rồi, giờ chọn
                        nutChoXacNhan = null;
                        chon(btn, lc, bai);
                        return;
                    }
                    if (nutChoXacNhan != null) {                     // bỏ dấu "đang chờ" của nút trước
                        nutChoXacNhan.setScaleX(1f);
                        nutChoXacNhan.setScaleY(1f);
                        nutChoXacNhan.setAlpha(1f);
                    }
                    nutChoXacNhan = btn;
                    btn.setScaleX(1.06f);                            // nút vừa nghe phóng to nhẹ
                    btn.setScaleY(1.06f);
                    tts.speak(nhan.toString());
                });
            } else {
                btn.setOnClickListener(v -> chon(btn, lc, bai));
            }
            binding.gridDapAn.addView(btn);
        }
    }

    /** Hình lớn trên câu hỏi: hình vẽ ("shape:MA:#HEX") hoặc dòng emoji. */
    private void hienHinh(BaiHoc bai) {
        if (bai.hinh != null && bai.hinh.startsWith("shape:")) {
            String[] p = bai.hinh.split(":");
            binding.shapeHinh.setVisibility(View.VISIBLE);
            binding.shapeHinh.setHinh(p[1], Color.parseColor(p[2]));
            binding.tvHinh.setVisibility(View.GONE);
            // Đoạn thứ 4 (nếu có): đồ vật thực tế cùng dạng hình, hiện bên dưới hình vẽ
            if (p.length > 3 && !p[3].isEmpty()) {
                binding.tvVatThat.setText("Giống: " + p[3]);
                binding.tvVatThat.setVisibility(View.VISIBLE);
            } else {
                binding.tvVatThat.setVisibility(View.GONE);
            }
        } else {
            String h = LessonVisuals.hinh(bai);
            binding.tvHinh.setText(h);
            binding.tvHinh.setTextSize(h.length() > 14 ? 34 : (h.length() > 8 ? 48 : 72));
            binding.tvHinh.setVisibility(h.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    /** Ẩn thẻ trắng phía trên khi bài không có gì để hiện (vd bài "Chạm vào chữ A"). */
    private void capNhatTheHinh() {
        ViewGroup the = binding.theHinh;
        boolean co = false;
        for (int i = 0; i < the.getChildCount(); i++) {
            if (the.getChildAt(i).getVisibility() == View.VISIBLE) { co = true; break; }
        }
        the.setVisibility(co ? View.VISIBLE : View.GONE);
    }

    /** Bài đếm: bé chạm từng hình để đếm, mỗi lần chạm đọc to số thứ tự. */
    private void hienVatDem(BaiHoc bai) {
        int n;
        try { n = Integer.parseInt(bai.dapAn); } catch (NumberFormatException e) { return; }
        String vat = (bai.hinh == null || bai.hinh.isEmpty()) ? "🍎" : bai.hinh;
        binding.gridVat.setVisibility(View.VISIBLE);
        binding.gridVat.setColumnCount(n > 12 ? 5 : 4);
        for (int i = 0; i < n; i++) {
            TextView tv = new TextView(requireContext());
            tv.setText(vat);
            tv.setTextSize(n > 12 ? 30 : 44);
            tv.setPadding(dp(8), dp(4), dp(8), dp(4));
            tv.setOnClickListener(v -> {
                if (v.getAlpha() < 1f) return;           // hình này đã đếm rồi
                Anim.pop(v);
                v.setAlpha(0.35f);
                daDem++;
                tts.speak(String.valueOf(daDem));
            });
            binding.gridVat.addView(tv);
        }
    }

    private void chon(TextView btn, String lc, BaiHoc bai) {
        btn.setScaleX(1f);
        btn.setScaleY(1f);
        if (lc.equals(bai.dapAn)) {
            btn.setBackgroundResource(R.drawable.bg_chunk_green);
            btn.setTextColor(Color.WHITE);
            Anim.pop(btn);
            for (int i = 0; i < binding.gridDapAn.getChildCount(); i++) {
                View c = binding.gridDapAn.getChildAt(i);
                if (c != btn) { c.setEnabled(false); c.setAlpha(0.5f); }
            }
            tts.speak("Giỏi quá!");
            binding.getRoot().postDelayed(this::ketThuc, 1300);
        } else {
            vm.saiMot();
            btn.setEnabled(false);
            btn.setAlpha(0.35f);                         // đáp án sai mờ đi
            ObjectAnimator.ofFloat(btn, "translationX", 0, 25, -25, 15, -15, 0)
                    .setDuration(400).start();
            tts.speak("Thử lại nào");
        }
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
