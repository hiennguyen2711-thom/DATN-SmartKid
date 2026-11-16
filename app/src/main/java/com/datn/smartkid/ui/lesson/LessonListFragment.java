package com.datn.smartkid.ui.lesson;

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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.databinding.FragmentLessonListBinding;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.LessonRouter;

public class LessonListFragment extends Fragment {
    private FragmentLessonListBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLessonListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        String ky = requireArguments().getString("kyNang", Constants.CHU);
        binding.tvTieuDe.setText(Constants.tenKyNang(ky));
        binding.tvTieuDe.setBackgroundResource(Constants.ruyBangRes(ky));   // cùng màu với thẻ ở màn chính

        BaiHocAdapter adapter = new BaiHocAdapter(this::moBai);
        binding.rvBai.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );
        binding.rvBai.setAdapter(adapter);

        LessonListViewModel vm =
                new ViewModelProvider(this).get(LessonListViewModel.class);

        // Hiển thị danh sách bài học
        vm.danhSach(ky).observe(
                getViewLifecycleOwner(),
                adapter::submitList
        );

        // Hiển thị thông báo đề xuất ôn tập
        vm.getDeXuat().observe(getViewLifecycleOwner(), msg -> {
            binding.tvDeXuat.setText(msg);
            binding.tvDeXuat.setVisibility(
                    msg == null || msg.isEmpty()
                            ? View.GONE
                            : View.VISIBLE
            );
        });

        // Tính lại đề xuất khi mở lại danh sách bài học
        vm.tinhDeXuat(ky);

        binding.btnQuayLai.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack()
        );

        // Chỉ kỹ năng Chữ cái mới có nút xem cả bảng chữ cái
        binding.btnBangChu.setVisibility(Constants.CHU.equals(ky) ? View.VISIBLE : View.GONE);
        binding.btnBangChu.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.alphabetFragment)
        );
    }

    private void moBai(BaiHocItem item) {
        if (item.khoa) {                                  // bài còn khóa: nhắc bé, không mở
            Toast.makeText(requireContext(), "Bé hãy hoàn thành bài trước nhé!", Toast.LENGTH_SHORT).show();
            return;
        }
        BaiHoc bai = item.bai;
        Bundle b = new Bundle();
        b.putInt("baiHocId", bai.id);
        b.putString("loaiBai", bai.loaiBai);        // để màn Kết quả biết "Làm lại" mở màn nào
        NavHostFragment.findNavController(this).navigate(LessonRouter.diemDen(bai.loaiBai), b);
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}