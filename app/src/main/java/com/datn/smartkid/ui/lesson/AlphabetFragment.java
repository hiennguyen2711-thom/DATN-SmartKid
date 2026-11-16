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
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.data.content.ContentStore.Chu;
import com.datn.smartkid.databinding.FragmentAlphabetBinding;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.TtsManager;

import java.util.List;
import java.util.Locale;

/** Bảng chữ cái tiếng Việt (29 chữ), mỗi ô hiện chữ hoa + chữ thường; chạm để nghe đọc. */
public class AlphabetFragment extends Fragment {
    private static final Locale VI = new Locale("vi", "VN");

    private FragmentAlphabetBinding binding;
    private TtsManager tts;
    private TextView oDangChon;
    private Chu chuDangChon;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAlphabetBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        tts = new TtsManager(requireContext());
        binding.btnQuayLai.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.tvChuLon.setTypeface(Fonts.chuHoc(requireContext()));   // chữ kiểu sách tập đọc
        binding.theChu.setOnClickListener(v -> { if (chuDangChon != null) doc(chuDangChon); });

        List<Chu> ds = ContentStore.get(requireContext()).chu;           // đã sắp đúng thứ tự bảng chữ cái
        TextView dau = null;
        for (Chu c : ds) {
            TextView o = taoO(c);
            binding.gridChu.addView(o);
            if (dau == null) dau = o;
        }
        if (dau != null) chon(dau, ds.get(0), false);                    // mở màn: chọn sẵn chữ A, chưa đọc
    }

    private TextView taoO(Chu c) {
        TextView o = new TextView(requireContext());
        o.setText(c.hoa + " " + c.thuong);
        o.setTypeface(Fonts.chuHoc(requireContext()));
        o.setTextSize(28);
        o.setTextColor(0xFF33285A);
        o.setGravity(Gravity.CENTER);
        o.setPadding(0, 0, 0, dp(4));                                    // chừa phần bóng ở đáy
        o.setBackgroundResource(R.drawable.bg_the);
        o.setClickable(true);
        GridLayout.LayoutParams p = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f),
                GridLayout.spec(GridLayout.UNDEFINED, 1f));
        p.width = 0;
        p.height = dp(68);
        p.setMargins(dp(5), dp(5), dp(5), dp(5));
        o.setLayoutParams(p);
        o.setOnClickListener(v -> chon(o, c, true));
        return o;
    }

    private void chon(TextView o, Chu c, boolean phat) {
        if (oDangChon != null) oDangChon.setBackgroundResource(R.drawable.bg_the);
        oDangChon = o;
        chuDangChon = c;
        o.setBackgroundResource(R.drawable.bg_chunk_amber);
        binding.tvChuLon.setText(c.hoa + " " + c.thuong);
        binding.tvHinhMau.setText(c.hinh);
        binding.tvTuMau.setText(c.tu);
        Anim.pop(o);
        if (phat) doc(c);
    }

    /** Đọc tên chữ rồi từ mẫu, ví dụ: "bờ, bò". */
    private void doc(Chu c) {
        tts.speak(c.doc + ", " + c.tu.toLowerCase(VI));
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        tts.shutdown();
        binding = null;
    }
}
