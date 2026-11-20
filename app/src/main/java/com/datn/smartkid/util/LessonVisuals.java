package com.datn.smartkid.util;

import android.content.Context;

import com.datn.smartkid.data.content.ContentStore;
import com.datn.smartkid.data.local.entity.BaiHoc;

public final class LessonVisuals {
    private LessonVisuals() {}

    /** Dòng hình lớn phía trên câu hỏi (emoji). Hình vẽ "shape:..." do Fragment xử lý riêng. */
    public static String hinh(BaiHoc b) {
        String loai = b.loaiBai == null ? "" : b.loaiBai;
        if (loai.equals("CONG") || loai.equals("TRU")) {
            String vat = (b.hinh == null || b.hinh.isEmpty()) ? "🐝" : b.hinh;
            boolean cong = loai.equals("CONG");
            String[] p = b.cauHoi.replace("= ?", "").split(cong ? "[+]" : "[-]");
            try {
                int x = Integer.parseInt(p[0].trim());
                int y = Integer.parseInt(p[1].trim());
                return lap(vat, x) + (cong ? "  +  " : "  −  ") + lap(vat, y);
            } catch (Exception e) {
                return "";
            }
        }
        if (loai.equals("DEM")) return "";            // bài đếm dùng lưới chạm riêng
        return b.hinh == null ? "" : b.hinh;
    }

    private static String lap(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    /** Mã -> chữ hiển thị trên nút. Mã màu/hình đổi thành tên tiếng Việt, còn lại giữ nguyên. */
    public static String nhan(Context c, String code) {
        String t = ContentStore.get(c).nhan(code);
        return t != null ? t : code;
    }

    /**
     * Nhãn trên nút đáp án khi đã biết kỹ năng: mã "TIM" vừa là màu tím vừa là hình trái tim nên phải
     * tra theo đúng kỹ năng. Chữ cái hiện cả hoa lẫn thường (Aa, Ăă...).
     */
    public static CharSequence nhanNut(Context c, String ky, String code) {
        ContentStore cs = ContentStore.get(c);
        if (Constants.CHU.equals(ky)) {
            ContentStore.Chu ch = cs.chuTheoHoa(code);
            if (ch != null) return ChuMau.capDoi(c, ch.hoa, ch.thuong);
        } else if (Constants.HINH.equals(ky)) {
            ContentStore.Hinh h = cs.hinhTheoMa(code);
            if (h != null) return hoaDau(h.ten);
        } else if (Constants.MAU.equals(ky)) {
            ContentStore.Mau m = cs.mauTheoMa(code);
            if (m != null) return hoaDau(m.ten);
        }
        return code;
    }

    private static String hoaDau(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
