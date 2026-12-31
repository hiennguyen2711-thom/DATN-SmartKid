package com.datn.smartkid.ui.parent;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.ui.game.GameBaseFragment;
import com.datn.smartkid.util.Anim;
import com.datn.smartkid.util.PinManager;
import com.datn.smartkid.util.Ui;

import java.util.Random;

public class PinFragment extends GameBaseFragment {
    /** Tham số điều hướng: true = nhập PIN để đổi bé (đúng thì sang màn chọn hồ sơ). */
    public static final String DOI_BE = "doiBe";
    private static final String QUEN = "Quên", XOA = "⌫";   // mã nội bộ của hai phím đặc biệt

    private final StringBuilder nhap = new StringBuilder();
    private final Random rd = new Random();
    private final View[] dau = new View[4];
    private final Runnable demKhoa = this::capNhatKhoa;
    private PinManager pin;
    private boolean tao;              // true: đang tạo PIN mới
    private String buoc1;             // PIN nhập lần đầu khi tạo
    private LinearLayout hangDau;
    private TextView tvThongBao;
    private View nutQuen;

    @Override
    protected String cauHuongDan() {
        return new PinManager(requireContext()).daCoPin() ? "Nhập mã PIN của phụ huynh" : "Tạo mã PIN 4 số";
    }

    @Override
    protected void buildGame(FrameLayout k) {
        pin = new PinManager(requireContext());
        tao = !pin.daCoPin();

        // Cột giữa khung, tối đa 340dp để bàn phím không bị bè ngang trên máy tính bảng
        int rong = Math.min(rongKhung(k), dp(340));
        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setGravity(Gravity.CENTER);
        k.addView(cot, new FrameLayout.LayoutParams(
                rong, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER_HORIZONTAL));

        // Bốn chấm báo số đã nhập: vẽ bằng view tròn, không dùng ký tự ● ○ (Baloo 2 không có)
        hangDau = new LinearLayout(requireContext());
        hangDau.setGravity(Gravity.CENTER);
        for (int i = 0; i < 4; i++) {
            View d = new View(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(26), dp(26));
            lp.setMargins(dp(9), 0, dp(9), 0);
            hangDau.addView(d, lp);
            dau[i] = d;
        }
        cot.addView(hangDau, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Luôn chừa chỗ hai dòng để bàn phím không nhảy lên xuống khi đổi lời nhắn
        tvThongBao = Ui.chu(requireContext(), tao ? "Nhập 4 số bạn muốn dùng" : "", 16, false);
        tvThongBao.setTextColor(Ui.INK_SOFT);
        tvThongBao.setGravity(Gravity.CENTER);
        tvThongBao.setMinLines(2);
        LinearLayout.LayoutParams lpTB = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTB.setMargins(0, dp(12), 0, dp(8));
        cot.addView(tvThongBao, lpTB);

        // Chiều cao phím: chia đều phần còn lại nhưng không quá nhỏ / quá to
        int phanTren = dp(26 + 12 + 52 + 8);
        int cao = Math.max(dp(46), Math.min(dp(68), (caoKhung(k) - phanTren) / 4 - dp(8)));

        // Bàn phím 4 hàng x 3 cột; hàng cuối: Quên - 0 - xóa lùi
        String[] phim = {"1", "2", "3", "4", "5", "6", "7", "8", "9", QUEN, "0", XOA};
        for (int r = 0; r < 4; r++) {
            LinearLayout hang = new LinearLayout(requireContext());
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            for (int c = 0; c < 3; c++) {
                String p = phim[r * 3 + c];
                View t = taoPhim(p);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, cao, 1f);
                lp.setMargins(dp(5), dp(4), dp(5), dp(4));
                hang.addView(t, lp);
                t.setOnClickListener(v -> bam(p));
                if (p.equals(QUEN)) {
                    nutQuen = t;
                    if (tao) {                        // đang tạo PIN thì không có nút Quên
                        t.setVisibility(View.INVISIBLE);
                        t.setEnabled(false);
                    }
                }
            }
        }
        veDau();
        if (pin.conKhoa() > 0) capNhatKhoa();
    }

    private View taoPhim(String p) {
        if (p.equals(XOA)) {
            ImageView i = Ui.icon(requireContext(), R.drawable.ic_backspace);
            i.setBackgroundResource(R.drawable.bg_pill_white);
            i.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            i.setPadding(dp(16), dp(8), dp(16), dp(8 + 6));
            i.setContentDescription("Xóa số vừa nhập");
            i.setClickable(true);
            i.setFocusable(true);
            return i;
        }
        boolean chu = p.equals(QUEN);
        TextView t = Ui.nut(requireContext(), chu ? "Quên PIN" : p, Ui.TRANG, chu ? 15 : 26);
        t.setMinHeight(0);
        t.setPadding(dp(4), 0, dp(4), dp(6));
        return t;
    }

    private void veDau() {
        for (int i = 0; i < 4; i++) {
            dau[i].setBackgroundResource(i < nhap.length() ? R.drawable.bg_badge_amber : R.drawable.bg_ring);
        }
    }

    private void bam(String p) {
        if (pin.conKhoa() > 0) { capNhatKhoa(); return; }
        if (p.equals(QUEN)) {
            if (!tao) quenPin();
            return;
        }
        if (p.equals(XOA)) {
            if (nhap.length() > 0) nhap.deleteCharAt(nhap.length() - 1);
            veDau();
            return;
        }
        if (nhap.length() >= 4) return;               // đủ 4 số, đang chờ xử lý
        nhap.append(p);
        veDau();
        Anim.pop(dau[nhap.length() - 1]);
        if (nhap.length() == 4) handler.postDelayed(this::hoanTat, 150);
    }

    private void hoanTat() {
        if (nhap.length() != 4) return;
        String s = nhap.toString();
        nhap.setLength(0);
        veDau();
        if (tao) {
            if (buoc1 == null) {
                buoc1 = s;
                tvThongBao.setText("Nhập lại lần nữa để xác nhận");
            } else if (buoc1.equals(s)) {
                pin.datPin(s);
                vao();
            } else {
                buoc1 = null;
                tvThongBao.setText("Hai lần chưa giống nhau, tạo lại nhé");
                Anim.shake(hangDau);
            }
            return;
        }
        if (pin.kiemTra(s)) { vao(); return; }
        Anim.shake(hangDau);
        if (pin.conKhoa() > 0) capNhatKhoa();
        else tvThongBao.setText("Chưa đúng. Còn " + pin.soLanConLai() + " lần thử");
    }

    /** Hiện đếm ngược khi bị khóa, tự cập nhật mỗi giây (chỉ một bộ đếm chạy tại một thời điểm). */
    private void capNhatKhoa() {
        handler.removeCallbacks(demKhoa);
        if (binding == null) return;
        long con = pin.conKhoa();
        if (con <= 0) { tvThongBao.setText("Nhập mã PIN"); return; }
        tvThongBao.setText("Sai nhiều lần. Thử lại sau " + (con / 1000 + 1) + " giây");
        handler.postDelayed(demKhoa, 1000);
    }

    private void vao() {
        if (getArguments() != null && getArguments().getBoolean(DOI_BE)) {
            NavHostFragment.findNavController(this).navigate(R.id.profileFragment, null,
                    new NavOptions.Builder().setPopUpTo(R.id.nav_graph, true).build());
            return;
        }
        NavHostFragment.findNavController(this).navigate(R.id.phuHuynhFragment, null,
                new NavOptions.Builder().setPopUpTo(R.id.pinFragment, true).build());
    }

    private void quenPin() {
        int a = 6 + rd.nextInt(4), b = 6 + rd.nextInt(4);      // hai số từ 6 đến 9
        Ui.hoiSo(requireContext(), "Dành cho người lớn", a + " × " + b + " = ?", s -> {
            if (binding == null) return;
            if (s.equals(String.valueOf(a * b))) {
                pin.xoaPin();
                tao = true;
                buoc1 = null;
                nhap.setLength(0);
                veDau();
                nutQuen.setVisibility(View.INVISIBLE);
                nutQuen.setEnabled(false);
                binding.tvHuongDan.setText("Tạo mã PIN mới");
                tvThongBao.setText("Nhập 4 số bạn muốn dùng");
            } else {
                tvThongBao.setText("Chưa đúng, thử lại nhé");
            }
        });
    }
}
