package com.datn.smartkid.ui.profile;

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
import com.google.android.material.chip.Chip;
import com.datn.smartkid.R;
import com.datn.smartkid.databinding.FragmentProfileBinding;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private ProfileViewModel vm;
    private SessionManager session;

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

        // 2) Chọn avatar bằng ChipGroup
        for (int i = 0; i < Constants.AVATARS.length; i++) {
            Chip chip = new Chip(requireContext());
            chip.setText(Constants.AVATARS[i]);
            chip.setTextSize(28);
            chip.setCheckable(true);
            chip.setId(View.generateViewId());
            chip.setTag(i);                       // cất chỉ số avatar vào tag
            binding.chipAvatar.addView(chip);
        }
        ((Chip) binding.chipAvatar.getChildAt(0)).setChecked(true);

        // 3) Bấm Tạo hồ sơ
        binding.btnTao.setOnClickListener(v -> {
            String ten = binding.edtTen.getText().toString().trim();
            if (ten.isEmpty()) {
                binding.tilTen.setError("Hãy nhập tên bé");
                return;
            }
            binding.tilTen.setError(null);
            Chip chip = binding.chipAvatar.findViewById(binding.chipAvatar.getCheckedChipId());
            vm.taoHoSo(ten, (int) chip.getTag());
            binding.btnTao.setEnabled(false);     // chặn bấm đúp
        });

        // 4) Khi DB tạo xong -> lưu session và vào Màn hình chính
        vm.getHoSoMoiId().observe(getViewLifecycleOwner(), id -> {
            if (id != null) chonBe(id.intValue());
        });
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
