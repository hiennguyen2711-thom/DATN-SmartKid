package com.datn.smartkid.ui.profile;

import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.widget.GridLayout;
import android.widget.ImageView;
import java.util.ArrayList;
import java.util.List;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.R;
import com.datn.smartkid.data.sync.SyncManager;
import com.datn.smartkid.databinding.FragmentProfileBinding;
import com.datn.smartkid.ui.parent.DangNhapDialog;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Ui;
import android.widget.LinearLayout;
import android.widget.TextView;
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProfileViewModel vm;
    private SessionManager session;
    private int avatarChon = 0;
    private int tuoiChon = 4;                                 // 3..6; mặc định 4 tuổi
    private final List<TextView> oTuoi = new ArrayList<>();
    private final List<ImageView> oAvatar = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(ProfileViewModel.class);
        session = new SessionManager(requireContext());

        // 1) Danh sách hồ sơ có sẵn
        ProfileAdapter adapter = new ProfileAdapter(be -> chonBe(be.id));
        binding.rvHoSo.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvHoSo.setAdapter(adapter);
        vm.getDanhSach().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            int vis = list.isEmpty() ? View.GONE : View.VISIBLE;
            binding.tvCoSan.setVisibility(vis);
            binding.rvHoSo.setVisibility(vis);
        });

        // 2) Chọn bạn đồng hành: lưới 3 cột, ô được chọn sáng vàng
        int canh = dp(88), le = dp(5);
        for (int i = 0; i < Constants.AVATAR_RES.length; i++) {
            final int vt = i;
            ImageView iv = new ImageView(requireContext());
            iv.setImageResource(Constants.avatar(i));
            iv.setBackgroundResource(R.drawable.bg_avatar_slot);
            iv.setPadding(dp(6), dp(6), dp(6), dp(6));
            iv.setContentDescription(Constants.AVATAR_TEN[i]);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = canh; lp.height = canh;
            lp.setMargins(le, le, le, le);
            iv.setLayoutParams(lp);
            iv.setOnClickListener(v -> {
                avatarChon = vt;
                for (ImageView o : oAvatar) o.setSelected(o == v);
                Anim.pop(v);
            });
            oAvatar.add(iv);
            binding.gridAvatar.addView(iv);
        }
        oAvatar.get(0).setSelected(true);

        // 2b) Chọn tuổi: 3 / 4 / 5 / 6 tuổi -> cấp độ khởi điểm (Dễ / Vừa / Khó)
        for (int t = 3; t <= 6; t++) {
            final int tuoi = t;
            TextView chip = Ui.chip(requireContext(), t + " tuổi", t == tuoiChon, 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                tuoiChon = tuoi;
                for (int i = 0; i < oTuoi.size(); i++) {
                    Ui.doiNen(oTuoi.get(i), (i + 3) == tuoiChon ? R.drawable.bg_chunk_amber : R.drawable.bg_chunk_white);
                }
                Anim.pop(v);
            });
            oTuoi.add(chip);
            binding.llTuoi.addView(chip);
        }

        // 3) Bấm Tạo hồ sơ
        binding.btnTao.setOnClickListener(v -> {
            String ten = binding.edtTen.getText().toString().trim();
            if (ten.isEmpty()) {
                binding.tilTen.setError("Hãy nhập tên bé");
                return;
            }
            binding.tilTen.setError(null);
            vm.taoHoSo(ten, avatarChon, tuoiChon);
            binding.btnTao.setEnabled(false);     // chặn bấm đúp
            binding.btnTao.setAlpha(0.6f);
        });

        // 4) Khi DB tạo xong -> lưu session và vào Màn hình chính
        vm.getHoSoMoiId().observe(getViewLifecycleOwner(), id -> {
            if (id != null) chonBe(id.intValue());
        });

        // 5) Phụ huynh đã có tài khoản: đăng nhập để kéo hồ sơ bé về máy này
        binding.tvDangNhap.setPaintFlags(
                binding.tvDangNhap.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        binding.tvDangNhap.setOnClickListener(v ->
                DangNhapDialog.show(requireContext(), false, false, this::capNhatLienKet));
        capNhatLienKet();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    /** Đã đăng nhập thì ẩn link và ghi chú; chưa đăng nhập thì hiện. */
    private void capNhatLienKet() {
        if (binding == null) return;          // hộp thoại có thể báo xong khi màn đã đóng
        int vis = SyncManager.daDangNhap() ? View.GONE : View.VISIBLE;
        binding.tvDangNhap.setVisibility(vis);
        binding.tvGhiChuSaoLuu.setVisibility(vis);
    }

    private void chonBe(int beId) {
        session.setCurrentBeId(beId);
        NavHostFragment.findNavController(this).navigate(R.id.action_profile_to_home);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
