package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.BaiHoc;

public final class LessonVisuals {
    private LessonVisuals() {}

    public static String hinh(BaiHoc b) {
        if ("CONG".equals(b.loaiBai)) {
            // cauHoi dạng "2 + 3 = ?" -> tách hai số, vẽ hai nhóm ong
            String[] p = b.cauHoi.replace("= ?", "").split("[+]");
            try {
                int x = Integer.parseInt(p[0].trim());
                int y = Integer.parseInt(p[1].trim());
                return lap("🐝", x) + "  +  " + lap("🐝", y);
            } catch (Exception e) {
                return "";
            }
        }
        return "";
    }

    private static String lap(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    /** Mã -> ký hiệu hiển thị trên thẻ/nút. */
    public static String nhan(String code) {
        switch (code) {
            case "TRON":    return "🔵";
            case "VUONG":   return "🟦";
            case "TAMGIAC": return "🔺";
            default:        return code;     // chữ và số hiển thị nguyên
        }
    }

    /** Mã -> câu TTS đọc lên. */
    public static String doc(String code) {
        switch (code) {
            case "TRON":    return "hình tròn";
            case "VUONG":   return "hình vuông";
            case "TAMGIAC": return "hình tam giác";
            default:        return code;
        }
    }
}