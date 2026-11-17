package com.datn.smartkid.util;

import android.content.Context;
import android.graphics.Typeface;

import androidx.core.content.res.ResourcesCompat;

import com.datn.smartkid.R;

/** Font dùng khi tạo View bằng code. Baloo 2: chữ giao diện. Andika: chữ tập viết (a, g một nét như trong vở). */
public final class Fonts {
    private Fonts() {}
    private static Typeface baloo, balooThuong, andika, vietTay;

    public static Typeface bold(Context c) {
        if (baloo == null) baloo = load(c, R.font.baloo2_bold);
        return baloo;
    }

    /** Baloo 2 nét thường: chữ phụ, mô tả. */
    public static Typeface thuong(Context c) {
        if (balooThuong == null) balooThuong = load(c, R.font.baloo2_regular);
        return balooThuong;
    }

    public static Typeface chuHoc(Context c) {
        if (andika == null) andika = load(c, R.font.andika_bold);
        return andika;
    }

    /** Playwrite VN: chữ viết tay theo vở tập viết tiếng Việt (b, d, g, h, k, l... có nét móc). Dùng cho chữ thường. */
    public static Typeface chuViet(Context c) {
        if (vietTay == null) vietTay = load(c, R.font.playwrite_vn);
        return vietTay;
    }

    private static Typeface load(Context c, int id) {
        Typeface t = ResourcesCompat.getFont(c.getApplicationContext(), id);
        return t != null ? t : Typeface.DEFAULT_BOLD;
    }
}