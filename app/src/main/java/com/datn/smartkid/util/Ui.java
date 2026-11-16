package com.datn.smartkid.util;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.content.res.AppCompatResources;

import com.datn.smartkid.R;

import java.util.function.Consumer;

/**
 * Bộ dựng view bằng code cho các màn Phụ huynh và Trò chơi.
 *
 * Quy tắc để chữ không bị lệch:
 *  1. Chữ và biểu tượng nằm ở VIEW RIÊNG. Font Baloo 2 không có emoji, ● ○ ⌫ ✓ nên Android
 *     phải mượn font khác; trộn chung một dòng sẽ làm dòng cao thấp không đều.
 *  2. Nút có bóng 6dp ở đáy: đệm đáy = đệm trên + bóng, để chữ nằm giữa MẶT nút chứ không
 *     giữa cả nút lẫn bóng.
 *  3. Chữ trong nút chỉ 1 dòng (cắt bằng dấu …) nên nút không bị phình ra.
 */
public final class Ui {
    private Ui() {}

    public static final int INK = 0xFF33285A;
    public static final int INK_SOFT = 0xFF6E6894;

    // Loại nút
    public static final int TRANG = 0, XANH = 1, VANG = 2, DO = 3;

    /** Bóng ở đáy của các nền bg_pill_* / bg_chunk_* (dp). */
    private static final int BONG = 6;

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------------ chữ

    /** Chữ thường: Baloo 2, màu mực. dam = true dùng nét đậm. */
    public static TextView chu(Context c, CharSequence s, float sp, boolean dam) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(INK);
        t.setTypeface(dam ? Fonts.bold(c) : Fonts.thuong(c));
        t.setIncludeFontPadding(false);
        return t;
    }

    /** Ô chứa một emoji (nội dung của bé như con vật, huy hiệu), canh giữa trong hộp riêng. */
    public static TextView emoji(Context c, String e, float sp) {
        TextView t = new TextView(c);
        t.setText(e);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static ImageView icon(Context c, @DrawableRes int res) {
        ImageView i = new ImageView(c);
        i.setImageResource(res);
        i.setScaleType(ImageView.ScaleType.FIT_CENTER);
        i.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return i;
    }

    // ----------------------------------------------------------------- nút

    private static int nenNut(int loai) {
        switch (loai) {
            case XANH: return R.drawable.bg_pill_green;
            case DO:   return R.drawable.bg_pill_coral;
            case VANG: return R.drawable.bg_pill_amber;
            default:   return R.drawable.bg_pill_white;
        }
    }

    /** Nền xanh / đỏ dùng chữ trắng có bóng mực, nền trắng / vàng dùng chữ mực. */
    private static boolean chuTrang(int loai) {
        return loai == XANH || loai == DO;
    }

    private static void toMauChu(TextView t, int loai) {
        if (chuTrang(loai)) {
            t.setTextColor(Color.WHITE);
            t.setShadowLayer(1f, 0f, dp(t.getContext(), 2), INK);
        } else {
            t.setTextColor(INK);
        }
    }

    /** Nút nổi một dòng. loai: TRANG, XANH, VANG, DO. */
    public static TextView nut(Context c, CharSequence s, int loai, float sp) {
        TextView t = new TextView(c);
        t.setBackgroundResource(nenNut(loai));
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTypeface(Fonts.bold(c));
        t.setIncludeFontPadding(false);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setMinHeight(dp(c, 56));
        t.setPadding(dp(c, 18), 0, dp(c, 18), dp(c, BONG));
        toMauChu(t, loai);
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    /** Nút nổi có biểu tượng bên trái chữ; cả cụm được canh giữa nút. */
    public static LinearLayout nutIcon(Context c, CharSequence s, int loai, float sp,
                                       @DrawableRes int icon) {
        LinearLayout h = new LinearLayout(c);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setGravity(Gravity.CENTER);
        h.setBackgroundResource(nenNut(loai));
        h.setMinimumHeight(dp(c, 56));
        h.setPadding(dp(c, 18), 0, dp(c, 18), dp(c, BONG));
        h.addView(icon(c, icon), new LinearLayout.LayoutParams(dp(c, 24), dp(c, 24)));
        TextView t = chu(c, s, sp, true);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        toMauChu(t, loai);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(c, 8);
        h.addView(t, lp);
        h.setClickable(true);
        h.setFocusable(true);
        return h;
    }

    /** Viên chọn (chọn bé, chọn giới hạn giờ). Đang chọn: vàng; chưa chọn: trắng. */
    public static TextView chip(Context c, CharSequence s, boolean chon, @DrawableRes int icon) {
        TextView t = new TextView(c);
        t.setBackgroundResource(chon ? R.drawable.bg_chunk_amber : R.drawable.bg_chunk_white);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Fonts.bold(c));
        t.setTextColor(INK);
        t.setIncludeFontPadding(false);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setMinHeight(dp(c, 50));
        if (icon != 0) {
            Drawable d = AppCompatResources.getDrawable(c, icon);
            if (d != null) {
                int z = dp(c, 28);
                d.setBounds(0, 0, z, z);
                t.setCompoundDrawablesRelative(d, null, null, null);
                t.setCompoundDrawablePadding(dp(c, 8));
            }
            t.setPadding(dp(c, 12), 0, dp(c, 18), dp(c, BONG));
        } else {
            t.setPadding(dp(c, 14), 0, dp(c, 14), dp(c, BONG));
        }
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    /** Nút tab: biểu tượng ở trên, nhãn ngắn ở dưới. */
    public static LinearLayout tab(Context c, @DrawableRes int icon, CharSequence nhan) {
        LinearLayout t = new LinearLayout(c);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER);
        t.setClickable(true);
        t.setFocusable(true);

        ImageView i = icon(c, icon);
        t.addView(i, new LinearLayout.LayoutParams(dp(c, 26), dp(c, 26)));

        TextView l = chu(c, nhan, 12.5f, true);
        l.setGravity(Gravity.CENTER);
        l.setMaxLines(1);
        l.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 2);
        t.addView(l, lp);
        tabChon(t, false);
        return t;
    }

    public static void tabChon(LinearLayout t, boolean chon) {
        Context c = t.getContext();
        doiNen(t, chon ? R.drawable.bg_chunk_amber : R.drawable.bg_chunk_white);
        t.setPadding(dp(c, 4), dp(c, 2), dp(c, 4), dp(c, 2 + BONG));
        float a = chon ? 1f : 0.62f;
        for (int k = 0; k < t.getChildCount(); k++) t.getChildAt(k).setAlpha(a);
    }

    /** Đổi nền nhưng giữ nguyên đệm (setBackground có thể ghi đè đệm của view). */
    public static void doiNen(View v, int res) {
        int l = v.getPaddingLeft(), t = v.getPaddingTop(),
                r = v.getPaddingRight(), b = v.getPaddingBottom();
        v.setBackgroundResource(res);
        v.setPadding(l, t, r, b);
    }

    /** Ô nền nhạt chứa một nhóm nội dung, đặt bên trong thẻ trắng. */
    public static LinearLayout panel(Context c) {
        LinearLayout p = new LinearLayout(c);
        p.setOrientation(LinearLayout.VERTICAL);
        p.setBackgroundResource(R.drawable.bg_panel);
        p.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        return p;
    }

    // ------------------------------------------------------------ hộp thoại

    /** Hộp xác nhận cùng phong cách app. nguyHiem = true: nút đồng ý màu đỏ. */
    public static void xacNhan(Context c, String tieuDe, String noiDung, String nhanOk,
                               boolean nguyHiem, Runnable khiOk) {
        hop(c, tieuDe, noiDung, null, nhanOk, nguyHiem ? DO : XANH, d -> {
            d.dismiss();
            khiOk.run();
        }).show();
    }

    /** Hộp hỏi một phép tính (cổng "dành cho người lớn"); trả lời nhập ở ô số. */
    public static void hoiSo(Context c, String tieuDe, String cauHoi, Consumer<String> khiOk) {
        LinearLayout them = new LinearLayout(c);
        them.setOrientation(LinearLayout.VERTICAL);
        them.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView q = chu(c, cauHoi, 30, true);
        q.setGravity(Gravity.CENTER);
        them.addView(q, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        EditText o = new EditText(c);
        o.setInputType(InputType.TYPE_CLASS_NUMBER);
        o.setBackgroundResource(R.drawable.bg_input);
        o.setTypeface(Fonts.bold(c));
        o.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        o.setTextColor(INK);
        o.setGravity(Gravity.CENTER);
        o.setIncludeFontPadding(false);
        o.setSingleLine(true);
        o.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        o.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                dp(c, 140), dp(c, 60));
        lp.topMargin = dp(c, 12);
        them.addView(o, lp);

        AlertDialog d = hop(c, tieuDe, null, them, "OK", XANH, dlg -> {
            String s = o.getText().toString().trim();
            dlg.dismiss();
            khiOk.accept(s);
        });
        if (d.getWindow() != null) {
            d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        d.show();
        o.requestFocus();
    }

    private static AlertDialog hop(Context c, String tieuDe, String noiDung, View them,
                                   String nhanOk, int loaiOk, Consumer<AlertDialog> khiOk) {
        LinearLayout nen = new LinearLayout(c);
        nen.setOrientation(LinearLayout.VERTICAL);
        nen.setBackgroundResource(R.drawable.bg_card);
        nen.setPadding(dp(c, 22), dp(c, 22), dp(c, 22), dp(c, 22 + 5));   // +5dp bóng của bg_card

        TextView td = chu(c, tieuDe, 22, true);
        td.setGravity(Gravity.CENTER);
        nen.addView(td, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (noiDung != null) {
            TextView nd = chu(c, noiDung, 17, false);
            nd.setTextColor(INK_SOFT);
            nd.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(c, 10);
            nen.addView(nd, lp);
        }
        if (them != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(c, 14);
            nen.addView(them, lp);
        }

        LinearLayout hang = new LinearLayout(c);
        TextView huy = nut(c, "Hủy", TRANG, 17);
        TextView ok = nut(c, nhanOk, loaiOk, 17);
        LinearLayout.LayoutParams lh = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lh.rightMargin = dp(c, 6);
        hang.addView(huy, lh);
        LinearLayout.LayoutParams lo = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lo.leftMargin = dp(c, 6);
        hang.addView(ok, lo);
        LinearLayout.LayoutParams lhang = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lhang.topMargin = dp(c, 20);
        nen.addView(hang, lhang);

        AlertDialog d = new AlertDialog.Builder(c).setView(nen).create();
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        huy.setOnClickListener(v -> d.dismiss());
        ok.setOnClickListener(v -> khiOk.accept(d));
        d.setOnShowListener(x -> {
            if (d.getWindow() == null) return;
            int rongManHinh = c.getResources().getDisplayMetrics().widthPixels;
            int rong = Math.min(rongManHinh - dp(c, 40), dp(c, 380));
            d.getWindow().setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT);
        });
        return d;
    }
}
