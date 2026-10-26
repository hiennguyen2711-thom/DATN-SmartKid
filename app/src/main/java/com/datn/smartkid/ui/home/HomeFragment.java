package com.datn.smartkid.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.databinding.FragmentHomeBinding;
import com.datn.smartkid.util.Constants;
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        HomeViewModel vm = new ViewModelProvider(this).get(HomeViewModel.class);

        vm.be.observe(getViewLifecycleOwner(), be -> {
            if (be == null) return;
            binding.tvAvatar.setText(Constants.AVATARS[be.avatar]);
            binding.tvXinChao.setText("Chào " + be.ten + "!");
        });
        vm.tongSao.observe(getViewLifecycleOwner(),
                sao -> binding.tvSao.setText("⭐ " + (sao == null ? 0 : sao)));

        binding.cardChu.setOnClickListener(v -> moKyNang(Constants.CHU));
        binding.cardSo.setOnClickListener(v -> moKyNang(Constants.SO));
        binding.cardMau.setOnClickListener(v -> moKyNang(Constants.MAU));
        binding.cardHinh.setOnClickListener(v -> moKyNang(Constants.HINH));

        binding.btnDoiBe.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.action_home_to_profile));
        binding.btnPhuHuynh.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Khu vực phụ huynh: Giai đoạn 8", Toast.LENGTH_SHORT).show());
    }

    private void moKyNang(String kyNang) {
        // Tạm thời chỉ báo; Giai đoạn 3-5 sẽ chuyển tới Danh sách bài học
        Toast.makeText(requireContext(), "Kỹ năng: " + kyNang, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}