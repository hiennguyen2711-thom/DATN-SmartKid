package com.datn.smartkid.util;

import com.datn.smartkid.R;

public final class LessonRouter {
    private LessonRouter() {}

    public static int diemDen(String loaiBai) {
        switch (loaiBai) {
            case "TO_CHU":    return R.id.toChuFragment;
            case "KEO_THA":
            case "PHAN_LOAI": return R.id.keoThaFragment;
            case "MAU_CHON":  return R.id.mauChonFragment;
            case "TO_MAU":    return R.id.toMauFragment;
            case "TANGRAM":   return R.id.tangramFragment;
            default:          return R.id.tracNghiemFragment;   // TRAC_NGHIEM, DEM, CONG, TRU
        }
    }
}
