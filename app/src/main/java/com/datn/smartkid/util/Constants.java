package com.datn.smartkid.util;

import com.datn.smartkid.R;

public final class Constants {
    private Constants() {}

    // 4 kỹ năng (lưu trong cột kyNang của bảng BaiHoc)
    public static final String CHU = "CHU";
    public static final String SO = "SO";
    public static final String MAU = "MAU";
    public static final String HINH = "HINH";

    // Avatar bé: lưu CHỈ SỐ (0..9) trong DB, hiển thị bằng hình vẽ trong drawable
    public static final String[] AVATARS = {"🦁", "🦉", "🐻", "🐰", "🐘", "🦊", "🐵", "🐧", "🦖", "🐱"};
    public static final int[] AVATAR_RES = {
            R.drawable.av_lion, R.drawable.av_owl, R.drawable.av_bear,
            R.drawable.av_rabbit, R.drawable.av_elephant, R.drawable.av_fox,
            R.drawable.av_monkey, R.drawable.av_penguin, R.drawable.av_dino,
            R.drawable.av_cat};
    public static final String[] AVATAR_TEN = {"Sư tử", "Cú mèo", "Gấu", "Thỏ", "Voi",
            "Cáo", "Khỉ", "Chim cánh cụt", "Khủng long", "Mèo"};

    public static int avatar(int i) {
        return AVATAR_RES[Math.max(0, Math.min(i, AVATAR_RES.length - 1))];
    }

    public static final String PREFS = "smartkid_prefs";

    /** true = bé phải hoàn thành bài trước thì bài sau mới mở. Đặt false để mở hết bài (khi demo/kiểm thử). */
    public static final boolean KHOA_BAI_THEO_THU_TU = true;

    public static String tenKyNang(String ky) {
        switch (ky) {
            case CHU:  return "Chữ cái";
            case SO:   return "Số đếm";
            case MAU:  return "Màu sắc";
            default:   return "Hình khối";
        }
    }

    /** Mỗi kỹ năng một màu, dùng thống nhất từ màn chính tới danh sách bài. */
    public static int ruyBangRes(String ky) {
        if (ky == null) return R.drawable.bg_chunk_sky;
        switch (ky) {
            case CHU:  return R.drawable.bg_chunk_coral;
            case SO:   return R.drawable.bg_chunk_amber;
            case MAU:  return R.drawable.bg_chunk_violet;
            default:   return R.drawable.bg_chunk_green;
        }
    }

    public static int huyHieuRes(String ky) {
        if (ky == null) return R.drawable.bg_badge_sky;
        switch (ky) {
            case CHU:  return R.drawable.bg_badge_coral;
            case SO:   return R.drawable.bg_badge_amber;
            case MAU:  return R.drawable.bg_badge_violet;
            default:   return R.drawable.bg_badge_green;
        }
    }
}
