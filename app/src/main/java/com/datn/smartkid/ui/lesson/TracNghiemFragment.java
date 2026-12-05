package com.datn.smartkid.ui.lesson;

import android.animation.ObjectAnimator;
import android.graphics.Typeface;
import android.view.Gravity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.util.TypedValue;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.TextViewCompat;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.util.ChuMau;
import com.datn.smartkid.databinding.FragmentTracNghiemBinding;
import com.datn.smartkid.util.LessonVisuals;
import com.datn.smartkid.R;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.ManHinh;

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
    private final List<TextView> nutDs = new ArrayList<>();
    private TextView nutChoXacNhan;                  // nút chữ đã nghe, đang chờ bé chạm lần nữa để chọn

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTracNghiemBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        canKhung();
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        vm.baiHoc(baiHocId).observe(getViewLifecycleOwner(), bai -> {
            if (bai != null && !daNap) { daNap = true; hienBai(bai); }
        });
    }

    private boolean manNho() { return ManHinh.manNho(requireContext()); }

    /** Giới hạn bề rộng nội dung và căn giữa: máy tính bảng không bị kéo giãn, điện thoại vẫn đầy màn. */
    private void canKhung() {
        ViewGroup.LayoutParams lp = binding.khungNoiDung.getLayoutParams();
        int toiDa = dp(ManHinh.RONG_TOI_DA_DP);
        lp.width = Math.min(ManHinh.rongPx(requireContext()), toiDa);
        ((android.widget.FrameLayout.LayoutParams) lp).gravity = Gravity.CENTER_HORIZONTAL;
        binding.khungNoiDung.setLayoutParams(lp);
        // Màn thấp: thu nhỏ hình minh họa để đáp án không bị đẩy ra khỏi tầm nhìn
        if (ManHinh.manNho(requireContext())) {
            ViewGroup.LayoutParams sp = binding.shapeHinh.getLayoutParams();
            sp.width = dp(110);
            sp.height = dp(110);
            binding.shapeHinh.setLayoutParams(sp);
        }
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

        // Bố cục ô đáp án: đáp án là từ/câu dài -> 1 cột (chữ đủ rộng, dễ đọc); còn lại (emoji, chữ cái, số, từ ngắn) -> 2 cột.
        boolean daiMot = false;
        for (CharSequence n : nhanDs) if (n.length() > 8) daiMot = true;
        final int cot = daiMot ? 1 : 2;
        final int hang = (ds.size() + cot - 1) / cot;
        final int le = dp(8);
        final int caoToiThieu = dp(daiMot ? 76 : 100);
        final int caoToiDa = dp(daiMot ? 112 : 180);
        binding.gridDapAn.setMinimumHeight(hang * (caoToiThieu + dp(12)));
        capChieuCao(hang * (caoToiDa + dp(12)));
        nutDs.clear();

        LinearLayout dongHienTai = null;
        for (int i = 0; i < ds.size(); i++) {
            String lc = ds.get(i);
            CharSequence nhan = nhanDs.get(i);
            final boolean nutChu = laDapAnChu(nhan) && ContentStore.get(requireContext()).chuTheoHoa(lc) == null;
            TextView btn = new TextView(requireContext());
            btn.setText(nhan);
            btn.setTypeface(Fonts.bold(requireContext()));
            final boolean ngan = nhan.length() <= 3;      // chữ cái / số / emoji: to hết cỡ; từ dài: tự co để vừa khung
            btn.setMaxLines(ngan ? 1 : 2);
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                    btn, 16, ngan ? 80 : (daiMot ? 28 : 34), 1, TypedValue.COMPLEX_UNIT_SP);
            btn.setTextColor(0xFF33285A);
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(dp(16), dp(4), dp(16), dp(12));   // đệm rộng để chữ không dính viền; đáy chừa phần bóng
            if (nutChu) {                                     // biểu tượng loa (hình riêng): chạm để nghe
                android.graphics.drawable.Drawable loa = androidx.appcompat.content.res.AppCompatResources
                        .getDrawable(requireContext(), R.drawable.ic_speaker);
                if (loa != null) {
                    loa.setBounds(0, 0, dp(30), dp(30));
                    btn.setCompoundDrawablesRelative(loa, null, null, null);
                    btn.setCompoundDrawablePadding(dp(10));
                }
            }
            btn.setBackgroundResource(NEN_NUT[i % NEN_NUT.length]);
            btn.setClickable(true);

            if (i % cot == 0) {                               // mở hàng mới, các hàng chia đều chiều cao
                dongHienTai = new LinearLayout(requireContext());
                dongHienTai.setOrientation(LinearLayout.HORIZONTAL);
                dongHienTai.setGravity(Gravity.CENTER);
                binding.gridDapAn.addView(dongHienTai, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            }
            boolean oLe = cot == 2 && i == ds.size() - 1 && ds.size() % 2 == 1;   // ô lẻ cuối nằm giữa hàng
            if (oLe) dongHienTai.addView(new android.widget.Space(requireContext()),
                    new LinearLayout.LayoutParams(0, 1, 0.5f));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            p.setMargins(le, dp(6), le, dp(6));
            dongHienTai.addView(btn, p);
            if (oLe) dongHienTai.addView(new android.widget.Space(requireContext()),
                    new LinearLayout.LayoutParams(0, 1, 0.5f));
            nutDs.add(btn);

            // hiện lần lượt từng ô cho sinh động
            btn.setScaleX(0.6f); btn.setScaleY(0.6f); btn.setAlpha(0f);
            btn.animate().scaleX(1f).scaleY(1f).alpha(1f).setStartDelay(70L * i).setDuration(260)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.6f)).start();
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
        }
    }

    /**
     * Khung đáp án mặc định chiếm hết chỗ trống; trên màn rất cao (máy tính bảng) thì giới hạn lại
     * để ô không phình quá to, phần dư chia hai bên cho cân đối.
     */
    private void capChieuCao(int toiDaPx) {
        final View khung = binding.gridDapAn;
        khung.post(() -> {
            if (binding == null) return;
            int h = khung.getHeight();
            if (h <= toiDaPx) return;
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) khung.getLayoutParams();
            lp.weight = 0;
            lp.height = toiDaPx;
            lp.topMargin += (h - toiDaPx) / 3;
            khung.setLayoutParams(lp);
        });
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
            float he = manNho() ? 0.78f : 1f;                    // máy thấp: hình nhỏ bớt để còn chỗ cho đáp án
            binding.tvHinh.setTextSize((h.length() > 14 ? 34 : (h.length() > 8 ? 48 : 72)) * he);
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
            for (TextView c : nutDs) {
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
