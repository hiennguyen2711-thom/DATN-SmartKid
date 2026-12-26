package com.datn.smartkid.util;

import android.content.Context;
import android.util.DisplayMetrics;

/** Tính kích thước theo màn hình để giao diện vừa điện thoại nhỏ lẫn máy tính bảng. */
public final class ManHinh {
    private ManHinh() {}

    /** Bề rộng nội dung tối đa (dp): máy tính bảng không bị kéo giãn hết màn. */
    public static final int RONG_TOI_DA_DP = 560;

    private static DisplayMetrics dm(Context c) { return c.getResources().getDisplayMetrics(); }

    public static int dp(Context c, float v) { return Math.round(v * dm(c).density); }

    public static int rongPx(Context c) { return dm(c).widthPixels; }

    public static int caoPx(Context c) { return dm(c).heightPixels; }

    /** Bề rộng vùng nội dung (px) sau khi trừ lề, không vượt RONG_TOI_DA_DP. */
    public static int rongNoiDung(Context c, int leDp) {
        int tru = dp(c, leDp * 2);
        return Math.min(rongPx(c) - tru, dp(c, RONG_TOI_DA_DP));
    }

    /** Màn hẹp / thấp (điện thoại nhỏ): cần thu nhỏ bớt hình minh họa. */
    public static boolean manNho(Context c) {
        return caoPx(c) / dm(c).density < 640;
    }
}
