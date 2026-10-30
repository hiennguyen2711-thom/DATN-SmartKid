package com.datn.smartkid.ui.lesson;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.databinding.FragmentTangramBinding;

public class TangramFragment extends BaseLessonFragment {
    private FragmentTangramBinding binding;
    private boolean daNap = false;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTangramBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.btnThoat.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack());
        binding.tangram.setListener(new TangramView.Listener() {
            @Override public void onXong() {
                tts.speak("Bé ghép xong rồi!");
                binding.getRoot().postDelayed(TangramFragment.this::ketThuc, 1500);
            }
            @Override public void onThaSai() {
                vm.saiMot();
                tts.speak("Thử chỗ khác nhé");
            }
        });
        vm.baiHoc(baiHocId).observe(getViewLifecycleOwner(), bai -> {
            if (bai == null || daNap) return;
            daNap = true;
            binding.tvCauHoi.setText(bai.cauHoi);
            binding.btnLoa.setOnClickListener(v -> tts.speak(bai.docLen()));
            tts.speak(bai.docLen());
            ContentStore.Puzzle p = ContentStore.get(requireContext()).puzzleTheoMa(bai.dapAn);
            if (p != null) binding.tangram.setPuzzle(p);
        });
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}
