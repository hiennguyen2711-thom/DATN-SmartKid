package com.datn.smartkid.ui.profile;

import android.content.Context;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.datn.smartkid.R;
import com.datn.smartkid.data.sync.SyncManager;
import com.datn.smartkid.databinding.FragmentProfileBinding;
import com.datn.smartkid.ui.parent.DangNhapDialog;
import com.datn.smartkid.ui.widget.SquareImageView;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.List;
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
        int le = dp(3), dem = dp(3);
        for (int i = 0; i < Constants.AVATAR_RES.length; i++) {
            final int vt = i;
            ImageView iv = new SquareImageView(requireContext());
            iv.setImageResource(Constants.avatar(i));
            iv.setBackgroundResource(R.drawable.bg_avatar_slot);
            iv.setPadding(dem, dem, dem, dem);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setContentDescription(Constants.AVATAR_TEN[i]);
            // 5 cột chia đều chiều rộng: màn nhỏ cũng không tràn, màn to cũng không lệch
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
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

        // 2b) Chọn tuổi 3/4/5/6 -> cấp độ khởi điểm (Dễ / Vừa / Khó)
        taoChonTuoi(view);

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

    /**
     * Hàng chọn "Bé mấy tuổi?". Không phụ thuộc layout: nếu XML có sẵn LinearLayout id llTuoi thì dùng,
     * nếu không thì tự chèn nhãn + hàng chip ngay trước nhãn "Chọn bạn đồng hành" (nằm trước lưới avatar).
     */
    private void taoChonTuoi(View goc) {
        Context c = requireContext();
        int id = getResources().getIdentifier("llTuoi", "id", c.getPackageName());
        LinearLayout hang = id != 0 ? goc.findViewById(id) : null;
        if (hang == null) {
            ViewParent cha = binding.gridAvatar.getParent();
            if (!(cha instanceof LinearLayout)) return;           // bố cục lạ: giữ mặc định 4 tuổi
            LinearLayout ct = (LinearLayout) cha;
            int vt = Math.max(0, ct.indexOfChild(binding.gridAvatar) - 1);   // trước nhãn của lưới avatar

            TextView nhan = Ui.chu(c, "Bé mấy tuổi?", 16, true);
            LinearLayout.LayoutParams ln = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            ln.topMargin = dp(16);
            ct.addView(nhan, vt, ln);

            hang = new LinearLayout(c);
            hang.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lh = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lh.topMargin = dp(8);
            ct.addView(hang, vt + 1, lh);
        }
        for (int t = 3; t <= 6; t++) {
            final int tuoi = t;
            TextView chip = Ui.chip(c, t + " tuổi", t == tuoiChon, 0);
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
            hang.addView(chip);
        }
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