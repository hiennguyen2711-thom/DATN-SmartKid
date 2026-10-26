package com.datn.smartkid.util;

public final class Constants {
    private Constants() {}

    // 4 kỹ năng (lưu trong cột kyNang của bảng BaiHoc)
    public static final String CHU = "CHU";
    public static final String SO = "SO";
    public static final String MAU = "MAU";
    public static final String HINH = "HINH";

    // Avatar bé: lưu CHỈ SỐ (0..5) trong DB, hiển thị bằng emoji
    public static final String[] AVATARS = {"🐰", "🐻", "🐱", "🐶", "🦊", "🐼"};

    public static final String PREFS = "smartkid_prefs";
}