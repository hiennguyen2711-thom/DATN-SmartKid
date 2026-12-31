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
import com.datn.smartkid.ui.parent.PinFragment;
import com.datn.smartkid.databinding.FragmentHomeBinding;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.AppSettings;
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
        // Máy tính bảng: giới hạn bề rộng nội dung và căn giữa để thẻ không bị kéo giãn
        ViewGroup.LayoutParams lpKhung = binding.khungHome.getLayoutParams();
        lpKhung.width = Math.min(com.datn.smartkid.util.ManHinh.rongPx(requireContext()),
                com.datn.smartkid.util.ManHinh.dp(requireContext(), com.datn.smartkid.util.ManHinh.RONG_TOI_DA_DP));
        binding.khungHome.setLayoutParams(lpKhung);

        HomeViewModel vm = new ViewModelProvider(this).get(HomeViewModel.class);

        vm.be.observe(getViewLifecycleOwner(), be -> {
            if (be == null) return;
            binding.imgAvatar.setImageResource(Constants.avatar(be.avatar));
            binding.tvXinChao.setText("Chào " + be.ten + "!");
        });
        vm.tongSao.observe(getViewLifecycleOwner(),
                sao -> binding.tvSao.setText(String.valueOf(sao == null ? 0 : sao)));

        // Năm thẻ (bốn mảng học chính + kỹ năng sống) bật ra lần lượt khi mới vào màn hình
        if (savedInstanceState == null) {
            View[] the = {binding.cardChu, binding.cardSo, binding.cardHinh,
                    binding.cardMau, binding.cardSong};
            for (int i = 0; i < the.length; i++) Anim.popIn(the[i], 120L * i);
            Anim.hop(binding.imgMascot);
        }

        binding.cardChu.setOnClickListener(v -> moKyNang(Constants.CHU));
        binding.cardSong.setOnClickListener(v -> moKyNang(Constants.SONG));
        binding.cardSo.setOnClickListener(v -> moKyNang(Constants.SO));
        binding.cardMau.setOnClickListener(v -> moKyNang(Constants.MAU));
        binding.cardHinh.setOnClickListener(v -> moKyNang(Constants.HINH));

        // Đổi bé phải có mã PIN: bé hết giờ không tự chuyển sang hồ sơ khác được
        binding.btnDoiBe.setOnClickListener(v -> {
            Bundle b = new Bundle();
            b.putBoolean(PinFragment.DOI_BE, true);
            NavHostFragment.findNavController(this).navigate(R.id.pinFragment, b);
        });
        binding.btnPhuHuynh.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.pinFragment));
        binding.btnGame.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.gameMenuFragment));
        binding.btnHuyHieu.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.huyHieuFragment));
        binding.imgMascot.setOnClickListener(v -> {
            if (new AppSettings(requireContext()).troLy()) {
                NavHostFragment.findNavController(this).navigate(R.id.troLyFragment);
            } else {
                Toast.makeText(requireContext(),
                        "Nhờ bố mẹ bật Trợ lý ảo trong Khu vực phụ huynh nhé", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void moKyNang(String kyNang) {
        Bundle b = new Bundle();
        b.putString("kyNang", kyNang);
        NavHostFragment.findNavController(this).navigate(R.id.lessonListFragment, b);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}