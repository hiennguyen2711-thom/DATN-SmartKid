package com.datn.smartkid.util;

import com.datn.smartkid.R;

public final class LessonRouter {
    private LessonRouter() {}

    public static int diemDen(String loaiBai) {
        switch (loaiBai) {
            case "TO_CHU":  return R.id.toChuFragment;
            case "KEO_THA": return R.id.keoThaFragment;
            default:        return R.id.tracNghiemFragment;
        }
    }
}
