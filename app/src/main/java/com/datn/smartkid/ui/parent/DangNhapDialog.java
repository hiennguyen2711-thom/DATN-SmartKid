package com.datn.smartkid.ui.parent;

import android.content.Context;
import android.graphics.Paint;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.datn.smartkid.R;
import com.datn.smartkid.data.sync.SyncManager;
import com.datn.smartkid.util.Fonts;
import com.datn.smartkid.util.Ui;

/**
 * Hộp đăng nhập / đăng ký dùng chung cho màn chọn hồ sơ và tab Cài đặt của phụ huynh.
 */
public final class DangNhapDialog {
    private static final int DO_LOI = 0xFFD32F2F;
    private static boolean dangXuLy = false;      // chặn bấm đúp khi đang chờ máy chủ

    private DangNhapDialog() {}

    /**
     * @param ctx        phải là Context của Activity (requireContext() trong Fragment)
     * @param choDangKy  true: có link chuyển sang "Tạo tài khoản" (dùng trong Cài đặt);
     *                   false: chỉ đăng nhập (dùng ở màn chọn hồ sơ)
     * @param dangKy     true: mở thẳng ở dạng tạo tài khoản (chỉ có tác dụng khi choDangKy = true)
     * @param khiXong    chạy sau khi đăng nhập / đăng ký thành công; có thể là null
     */
    public static void show(Context ctx, boolean choDangKy, boolean dangKy, Runnable khiXong) {
        final boolean taoMoi = choDangKy && dangKy;

        LinearLayout f = new LinearLayout(ctx);
        f.setOrientation(LinearLayout.VERTICAL);
        EditText email = o(ctx, "Email của bố mẹ",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText mk = o(ctx, taoMoi ? "Mật khẩu (ít nhất 6 ký tự)" : "Mật khẩu",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        f.addView(email, rong());
        LinearLayout.LayoutParams lpMk = rong();
        lpMk.topMargin = Ui.dp(ctx, 10);
        f.addView(mk, lpMk);

        TextView loi = Ui.chu(ctx, "", 14, false);
        loi.setTextColor(DO_LOI);
        loi.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpLoi = rong();
        lpLoi.topMargin = Ui.dp(ctx, 8);
        f.addView(loi, lpLoi);

        TextView doiChe = null;
        TextView quen = null;
        if (choDangKy) {
            doiChe = lienKet(ctx, taoMoi ? "Đã có tài khoản? Đăng nhập" : "Chưa có tài khoản? Đăng ký");
            f.addView(doiChe, rong());
        } else {
            TextView ghiChu = Ui.chu(ctx, "Chưa có tài khoản? Cứ cho bé học trước. "
                    + "Bố mẹ tạo tài khoản và sao lưu sau trong Khu phụ huynh > Cài đặt.", 14, false);
            ghiChu.setTextColor(Ui.INK_SOFT);
            ghiChu.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lpGc = rong();
            lpGc.topMargin = Ui.dp(ctx, 6);
            f.addView(ghiChu, lpGc);
        }
        if (!taoMoi) {
            quen = lienKet(ctx, "Quên mật khẩu?");
            f.addView(quen, rong());
        }

        AlertDialog[] hop = new AlertDialog[1];
        hop[0] = Ui.hop(ctx, taoMoi ? "Tạo tài khoản" : "Đăng nhập", null, f,
                taoMoi ? "Đăng ký" : "Đăng nhập", Ui.XANH, dlg -> {
                    String em = email.getText().toString().trim();
                    String pw = mk.getText().toString();
                    if (em.isEmpty() || pw.isEmpty()) {
                        loi.setTextColor(DO_LOI);
                        loi.setText("Hãy nhập đủ email và mật khẩu.");
                        loi.setVisibility(View.VISIBLE);
                        return;
                    }
                    if (dangXuLy) return;
                    dangXuLy = true;
                    loi.setVisibility(View.GONE);
                    Toast.makeText(ctx, "Đang xử lý…", Toast.LENGTH_SHORT).show();
                    SyncManager.KetQua sau = (ok, tb) -> {
                        dangXuLy = false;
                        if (ok) {
                            dlg.dismiss();
                            Toast.makeText(ctx, tb, Toast.LENGTH_LONG).show();
                            if (khiXong != null) khiXong.run();
                        } else {
                            loi.setTextColor(DO_LOI);
                            loi.setText(tb);
                            loi.setVisibility(View.VISIBLE);
                        }
                    };
                    if (taoMoi) SyncManager.dangKy(ctx, em, pw, sau);
                    else SyncManager.dangNhap(ctx, em, pw, sau);
                });

        if (doiChe != null) {
            doiChe.setOnClickListener(v -> {
                hop[0].dismiss();
                show(ctx, true, !taoMoi, khiXong);
            });
        }
        if (quen != null) {
            quen.setOnClickListener(v -> {
                String em = email.getText().toString().trim();
                if (em.isEmpty()) {
                    loi.setTextColor(DO_LOI);
                    loi.setText("Nhập email trước rồi bấm lại \"Quên mật khẩu\".");
                    loi.setVisibility(View.VISIBLE);
                    return;
                }
                SyncManager.quenMatKhau(em, (ok, tb) -> {
                    loi.setText(tb);
                    loi.setTextColor(ok ? Ui.INK_SOFT : DO_LOI);
                    loi.setVisibility(View.VISIBLE);
                });
            });
        }
        if (hop[0].getWindow() != null) {
            hop[0].getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        hop[0].show();
        email.requestFocus();
    }

    private static LinearLayout.LayoutParams rong() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static EditText o(Context ctx, String goiY, int kieu) {
        EditText e = new EditText(ctx);
        e.setHint(goiY);
        e.setInputType(kieu);
        e.setBackgroundResource(R.drawable.bg_input);
        e.setTypeface(Fonts.bold(ctx));
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        e.setTextColor(Ui.INK);
        e.setHintTextColor(Ui.INK_SOFT);
        e.setSingleLine(true);
        e.setPadding(Ui.dp(ctx, 14), Ui.dp(ctx, 10), Ui.dp(ctx, 14), Ui.dp(ctx, 10));
        return e;
    }

    private static TextView lienKet(Context ctx, String s) {
        TextView t = Ui.chu(ctx, s, 15, true);
        t.setTextColor(Ui.INK_SOFT);
        t.setGravity(Gravity.CENTER);
        t.setPaintFlags(t.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        t.setPadding(0, Ui.dp(ctx, 8), 0, Ui.dp(ctx, 4));
        return t;
    }
}
