package com.datn.smartkid.ui.lesson;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.databinding.FragmentToChuBinding;

public class ToChuFragment extends BaseLessonFragment {
    private FragmentToChuBinding binding;
    private boolean daNap = false;
    private ContentStore.NetViet net;                 // khác null khi bài là "Tô nét" (TO_NET)

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentToChuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.btnXoa.setOnClickListener(v -> binding.tracing.xoa());
        binding.btnXong.setOnClickListener(v -> kiemTra());

        vm.baiHoc(baiHocId).observe(getViewLifecycleOwner(), bai -> {
            if (bai == null || daNap) return;
            daNap = true;
            binding.tvCauHoi.setText(bai.cauHoi);
            if ("TO_NET".equals(bai.loaiBai)) {
                net = ContentStore.get(requireContext()).netTheoMa(bai.dapAn);   // mã nét nằm ở cột dapAn
                if (net != null) {
                    binding.tracing.setNet(net);
                    binding.tvCauHoi.setText(bai.cauHoi + "\n" + net.mota);
                }
            } else {
                binding.tracing.setChu(bai.dapAn);      // chữ cần tô nằm ở cột dapAn
            }
            binding.btnLoa.setOnClickListener(v -> tts.speak(bai.docLen()));
            tts.speak(bai.docLen());
        });
    }

    private void kiemTra() {
        int pct = binding.tracing.tinhPhanTram();
        int chuan = net != null ? 70 : 60;              // ngưỡng đạt: 60% diện tích chữ, 70% chiều dài nét
        if (pct >= chuan) {
            if (net != null && binding.tracing.chinhXac() < 55) {   // tô kín cả khung thay vì theo đường
                vm.saiMot();
                tts.speak("Bé tô theo đường nét đứt nhé");
                Toast.makeText(requireContext(), "Bé tô nằm trong đường nhé", Toast.LENGTH_SHORT).show();
                return;
            }
            tts.speak("Bé tô đẹp quá!");
            binding.getRoot().postDelayed(this::ketThuc, 1400);
        } else {
            vm.saiMot();
            tts.speak("Bé tô thêm nữa nhé");
            Toast.makeText(requireContext(), "Mới tô được " + pct + "%", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
