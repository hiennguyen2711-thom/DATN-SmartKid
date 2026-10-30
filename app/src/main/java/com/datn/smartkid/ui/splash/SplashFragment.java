package com.datn.smartkid.ui.splash;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import java.util.List;
import com.datn.smartkid.R;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.databinding.FragmentSplashBinding;
import com.datn.smartkid.ui.profile.ProfileViewModel;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.SessionManager;
public class SplashFragment extends Fragment {
    private FragmentSplashBinding binding;
    private boolean hetGio = false;          // đã đủ 1,5 giây chưa
    private List<HoSoBe> danhSach = null;    // null = DB chưa trả về
    private boolean daDiTiep = false;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSplashBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Một khoảnh khắc chuyển động duy nhất: bút chì rơi xuống, tên ứng dụng bật ra
        Anim.dropIn(binding.imgMascot, 360f * getResources().getDisplayMetrics().density, 150);
        Anim.popIn(binding.grpTitle, 700);

        ProfileViewModel vm = new ViewModelProvider(this).get(ProfileViewModel.class);
        vm.getDanhSach().observe(getViewLifecycleOwner(), list -> {
            danhSach = list;
            diTiep();
        });
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            hetGio = true;
            diTiep();
        }, 1500);
    }

    @Override
    public void onResume() {
        super.onResume();
        diTiep();
    }

    // Chỉ đi tiếp khi CẢ HAI điều kiện đều xong: hết giờ chờ và đã đọc xong DB
    private void diTiep() {
        if (!hetGio || danhSach == null || daDiTiep || !isAdded() || isStateSaved()) return;
        daDiTiep = true;
        
        try {
            NavController nav = NavHostFragment.findNavController(this);
            int beId = new SessionManager(requireContext()).getCurrentBeId();

            boolean tonTai = false;
            for (HoSoBe be : danhSach) if (be.id == beId) tonTai = true;

            nav.navigate(tonTai ? R.id.action_splash_to_home : R.id.action_splash_to_profile);
        } catch (Exception e) {
            daDiTiep = false; // Thử lại sau nếu lỗi
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;     // tránh rò rỉ bộ nhớ: Fragment sống lâu hơn View của nó
    }
}
