package com.datn.smartkid.ui.lesson;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.util.TtsManager;

public abstract class BaseLessonFragment extends Fragment {
    protected LessonViewModel vm;
    protected TtsManager tts;
    protected int baiHocId;
    private boolean daKetThuc = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vm = new ViewModelProvider(this).get(LessonViewModel.class);
        tts = new TtsManager(requireContext());
        baiHocId = requireArguments().getInt("baiHocId");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        tts.shutdown();
    }

    protected int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    /** Gọi khi bé hoàn thành bài. (Giai đoạn 5 sẽ đổi thành mở màn Kết quả.) */
    protected void ketThuc() {
        if (daKetThuc || !isAdded()) return;
        daKetThuc = true;
        KetQuaHoc kq = vm.hoanThanh(baiHocId);
        Toast.makeText(requireContext(), "Được " + kq.soSao + " sao ⭐", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(this).popBackStack();
    }

    protected void lac(View v) {
        ObjectAnimator.ofFloat(v, "translationX", 0, 25, -25, 15, -15, 0)
                .setDuration(400).start();
    }
}
