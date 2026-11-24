package com.datn.smartkid.ui.lesson;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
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

        NavController nav = NavHostFragment.findNavController(this);
        Bundle b = new Bundle();
        b.putInt("sao", kq.soSao);
        b.putInt("diem", kq.diem);
        b.putInt("baiHocId", baiHocId);
        b.putString("loaiBai", requireArguments().getString("loaiBai", ""));
        b.putInt("soLanLam", requireArguments().getInt("soLanLam", 0) + 1);     // lần làm kế tiếp (cho scaffolding)
        // xóa màn bài học khỏi back stack: bấm Back ở Kết quả sẽ về danh sách
        NavOptions opts = new NavOptions.Builder()
                .setPopUpTo(nav.getCurrentDestination().getId(), true).build();
        nav.navigate(R.id.resultFragment, b, opts);
    }

    protected void lac(View v) {
        ObjectAnimator.ofFloat(v, "translationX", 0, 25, -25, 15, -15, 0)
                .setDuration(400).start();
    }
}
