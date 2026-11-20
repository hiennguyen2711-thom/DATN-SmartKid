package com.datn.smartkid.ui.lesson;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.datn.smartkid.R;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.databinding.FragmentLessonListBinding;
import com.datn.smartkid.util.CapDo;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.LessonRouter;
import com.datn.smartkid.util.Ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Danh sách bài học của một kỹ năng, PHÂN CẤP theo kế hoạch: 3 tab Dễ / Vừa / Khó.
 * Một cấp được MỞ khi thỏa một trong hai điều kiện (không có điều kiện "làm đúng liên tiếp"):
 *   1) bé đã học xong mọi bài của cấp liền trước, hoặc
 *   2) bé đã đủ tuổi học cấp đó (hoặc phụ huynh mở tay trong Khu phụ huynh > Cài đặt).
 * Mở sẵn tab của cấp đầu tiên (từ cấp đúng tuổi trở lên) mà bé còn bài chưa học.
 */
public class LessonListFragment extends Fragment {
    private FragmentLessonListBinding binding;
    private LessonListViewModel vm;
    private BaiHocAdapter adapter;
    private String ky;

    private List<BaiHocItem> tatCa = new ArrayList<>();
    private HoSoBe be;
    private int capChon = 0;                              // 0 = chưa chọn: sẽ lấy cấp hiện tại của bé
    private final List<TextView> tab = new ArrayList<>();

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

        ky = requireArguments().getString("kyNang", Constants.CHU);
        binding.tvTieuDe.setText(Constants.tenKyNang(ky));
        binding.tvTieuDe.setBackgroundResource(Constants.ruyBangRes(ky));   // cùng màu với thẻ ở màn chính

        adapter = new BaiHocAdapter(this::moBai);
        binding.rvBai.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBai.setAdapter(adapter);

        vm = new ViewModelProvider(this).get(LessonListViewModel.class);

        taoTabCap();

        vm.be().observe(getViewLifecycleOwner(), b -> { be = b; hienThi(); });
        vm.danhSach(ky).observe(getViewLifecycleOwner(), ds -> { tatCa = ds; hienThi(); });

        // Hiển thị thông báo đề xuất ôn tập / lên cấp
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

    private void taoTabCap() {
        tab.clear();                                      // view được tạo lại khi quay về -> bỏ tab của view cũ
        binding.llCap.removeAllViews();
        for (int c = CapDo.DE; c <= CapDo.KHO; c++) {
            final int cap = c;
            TextView t = Ui.chip(requireContext(), CapDo.ten(c), false, 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Ui.dp(requireContext(), 3), 0, Ui.dp(requireContext(), 3), 0);
            t.setLayoutParams(lp);
            t.setOnClickListener(v -> {
                if (!moCap(cap)) {
                    Toast.makeText(requireContext(),
                            "Bé hãy luyện thật giỏi cấp trước để mở cấp này nhé!", Toast.LENGTH_SHORT).show();
                    return;
                }
                capChon = cap;
                hienThi();
            });
            tab.add(t);
            binding.llCap.addView(t);
        }
    }

    /** Cấp bé đủ tuổi để học (3 tuổi: Dễ; 4 tuổi: Vừa; từ 5 tuổi: Khó). */
    private int capTheoTuoi() {
        return CapDo.capKhoiDiem(CapDo.tuoi(be.ngaySinh));
    }

    /**
     * Quy tắc mở cấp:
     *  - Dễ luôn mở.
     *  - Đủ tuổi: cấp nhỏ hơn hoặc bằng cấp theo tuổi của bé thì mở (bé 4 tuổi mở Vừa, bé 5 tuổi mở cả Khó).
     *  - Phụ huynh mở tay (Cài đặt) cũng mở.
     *  - Hoặc bé đã học xong mọi bài của cấp liền trước (và cấp đó đang mở, không nhảy cóc).
     * Kết quả làm bài đúng/sai KHÔNG làm mở hay khóa cấp.
     */
    private boolean moCap(int cap) {
        if (cap <= CapDo.DE) return true;                         // Dễ luôn mở
        if (be == null) return false;
        if (cap <= capTheoTuoi()) return true;                    // đủ tuổi
        if (cap <= be.capHienTai(ky)) return true;                // phụ huynh mở tay
        if (!moCap(cap - 1)) return false;                        // cấp liền trước phải đang mở
        int[] truoc = LessonListViewModel.tienDoCap(tatCa, cap - 1);
        return truoc[0] > 0 && truoc[1] >= truoc[0];              // và đã học xong mọi bài của cấp đó
    }

    /** Tab mở sẵn: từ cấp đúng tuổi trở lên, cấp đầu tiên đang mở mà bé chưa học xong; không còn thì cấp cao nhất đang mở. */
    private int capMacDinh() {
        int goc = Math.max(capTheoTuoi(), be.capHienTai(ky));
        int caoNhatMo = goc;
        for (int c = goc; c <= CapDo.KHO; c++) {
            if (!moCap(c)) break;
            caoNhatMo = c;
            int[] td = LessonListViewModel.tienDoCap(tatCa, c);
            if (td[1] < td[0]) return c;
        }
        return caoNhatMo;
    }

    private void hienThi() {
        if (binding == null || be == null) return;
        // Chỉ chốt cấp mở sẵn khi đã có danh sách bài (nếu chưa, dùng tạm và tính lại lần sau)
        if (capChon == 0) {
            int c = capMacDinh();
            if (tatCa != null && !tatCa.isEmpty()) capChon = c; else { hienTheoCap(c); return; }
        }
        hienTheoCap(capChon);
    }

    private void hienTheoCap(int capXem) {

        for (int i = 0; i < tab.size(); i++) {
            int cap = i + 1;
            boolean mo = moCap(cap);
            TextView t = tab.get(i);
            t.setText((mo ? "" : "🔒 ") + CapDo.ten(cap));
            t.setAlpha(mo ? 1f : 0.55f);
            Ui.doiNen(t, cap == capXem ? R.drawable.bg_chunk_amber : R.drawable.bg_chunk_white);
        }
        int[] td = LessonListViewModel.tienDoCap(tatCa, capXem);
        binding.tvMoTaCap.setText("Cấp " + capXem + " – " + CapDo.ten(capXem)
                + " (" + CapDo.tuoiCuaCap(capXem) + ") · " + CapDo.loTrinh(capXem)
                + " · đã học " + td[1] + "/" + td[0] + " bài");

        adapter.submitList(LessonListViewModel.locTheoCap(tatCa, capXem));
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
        b.putInt("soLanLam", item.soLanLam);        // để bài giảm dần gợi ý (scaffolding)
        NavHostFragment.findNavController(this).navigate(LessonRouter.diemDen(bai.loaiBai), b);
    }

    @Override
    public void onDestroyView() { super.onDestroyView(); binding = null; }
}