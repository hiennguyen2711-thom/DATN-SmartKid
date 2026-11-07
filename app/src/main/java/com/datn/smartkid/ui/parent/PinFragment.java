package com.datn.smartkid.ui.parent;

import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.R;
import com.datn.smartkid.ui.game.GameBaseFragment;
import com.datn.smartkid.util.PinManager;

import java.util.Random;

public class PinFragment extends GameBaseFragment {
    private final StringBuilder nhap = new StringBuilder();
    private final Random rd = new Random();
    private PinManager pin;
    private boolean tao;              // true: đang tạo PIN mới
    private String buoc1;             // PIN nhập lần đầu khi tạo
    private TextView tvDau, tvThongBao, nutQuen;

    @Override
    protected String cauHuongDan() {
        return new PinManager(requireContext()).daCoPin() ? "Nhập mã PIN của phụ huynh" : "Tạo mã PIN 4 số";
    }

    @Override
    protected void buildGame(FrameLayout k) {
        pin = new PinManager(requireContext());
        tao = !pin.daCoPin();

        LinearLayout cot = new LinearLayout(requireContext());
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setGravity(Gravity.CENTER_HORIZONTAL);
        cot.setPadding(dp(16), dp(16), dp(16), dp(12));
        k.addView(cot, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        tvDau = new TextView(requireContext(), null, 0, R.style.SK_Text_Title);
        tvDau.setTextSize(44);
        tvDau.setGravity(Gravity.CENTER);
        cot.addView(tvDau, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tvThongBao = new TextView(requireContext(), null, 0, R.style.SK_Text_Body);
        tvThongBao.setGravity(Gravity.CENTER);
        tvThongBao.setText(tao ? "Nhập 4 số bạn muốn dùng" : "");
        cot.addView(tvThongBao, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Bàn phím 4 hàng x 3 cột; phím cuối hàng 4 là xóa lùi, phím đầu hàng 4 là Quên
        String[] phim = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "Quên", "0", "⌫"};
        for (int r = 0; r < 4; r++) {
            LinearLayout hang = new LinearLayout(requireContext());
            cot.addView(hang, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            for (int c = 0; c < 3; c++) {
                String p = phim[r * 3 + c];
                TextView t = new TextView(requireContext(), null, 0, R.style.SK_Btn_White);
                t.setText(p);
                t.setTextSize(p.length() > 1 && !p.equals("⌫") ? 16 : 28);
                t.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(5), dp(5), dp(5), dp(5));
                hang.addView(t, lp);
                t.setOnClickListener(v -> bam(p));
                if (p.equals("Quên")) {
                    nutQuen = t;
                    if (tao) t.setText("");       // đang tạo PIN thì không có nút Quên
                }
            }
        }
        veDau();
        if (pin.conKhoa() > 0) capNhatKhoa();
    }

    private void veDau() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) sb.append(i < nhap.length() ? "● " : "○ ");
        tvDau.setText(sb.toString().trim());
    }

    private void bam(String p) {
        if (pin.conKhoa() > 0) { capNhatKhoa(); return; }
        if (p.equals("Quên")) {
            if (!tao) quenPin();
            return;
        }
        if (p.equals("⌫")) {
            if (nhap.length() > 0) nhap.deleteCharAt(nhap.length() - 1);
        } else if (nhap.length() < 4) {
            nhap.append(p);
        }
        veDau();
        if (nhap.length() == 4) handler.postDelayed(this::hoanTat, 150);
    }

    private void hoanTat() {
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
            }
            return;
        }
        if (pin.kiemTra(s)) { vao(); return; }
        if (pin.conKhoa() > 0) capNhatKhoa();
        else tvThongBao.setText("Chưa đúng. Còn " + pin.soLanConLai() + " lần thử");
    }

    /** Hiện đếm ngược khi bị khóa, tự cập nhật mỗi giây. */
    private void capNhatKhoa() {
        long con = pin.conKhoa();
        if (con <= 0) { tvThongBao.setText("Nhập mã PIN"); return; }
        tvThongBao.setText("Sai nhiều lần. Thử lại sau " + (con / 1000 + 1) + " giây");
        handler.postDelayed(this::capNhatKhoa, 1000);
    }

    private void vao() {
        NavHostFragment.findNavController(this).navigate(R.id.phuHuynhFragment, null,
                new NavOptions.Builder().setPopUpTo(R.id.pinFragment, true).build());
    }

    private void quenPin() {
        int a = 6 + rd.nextInt(4), b = 6 + rd.nextInt(4);      // hai số từ 6 đến 9
        EditText o = new EditText(requireContext());
        o.setInputType(InputType.TYPE_CLASS_NUMBER);
        new AlertDialog.Builder(requireContext())
                .setTitle("Dành cho người lớn")
                .setMessage(a + " × " + b + " = ?")
                .setView(o)
                .setPositiveButton("OK", (d, w) -> {
                    if (o.getText().toString().trim().equals(String.valueOf(a * b))) {
                        pin.xoaPin();
                        tao = true;
                        buoc1 = null;
                        nhap.setLength(0);
                        veDau();
                        nutQuen.setText("");
                        binding.tvHuongDan.setText("Tạo mã PIN mới");
                        tvThongBao.setText("Nhập 4 số bạn muốn dùng");
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}