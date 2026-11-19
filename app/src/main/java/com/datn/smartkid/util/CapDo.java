package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.BaiHoc;

import java.util.Calendar;

/**
 * Quy ước cấp độ theo kế hoạch: mỗi kỹ năng có 3 cấp (Dễ / Vừa / Khó), phù hợp độ tuổi 3-6.
 *  - Cấp 1 Dễ  : khoảng 3-4 tuổi
 *  - Cấp 2 Vừa : khoảng 4-5 tuổi
 *  - Cấp 3 Khó : khoảng 5-6 tuổi (chuẩn bị vào lớp Một)
 * Tuổi chỉ quyết định cấp KHỞI ĐIỂM và cấp TỐI ĐA được tự mở; sau đó AdaptiveEngine tự tăng/giảm
 * theo 5 lần làm bài gần nhất, và phụ huynh vẫn chỉnh tay được trong Khu phụ huynh > Cài đặt.
 */
public final class CapDo {
    private CapDo() {}

    public static final int DE = 1, VUA = 2, KHO = 3;
    public static final String[] KY_NANG = {Constants.CHU, Constants.SO, Constants.MAU, Constants.HINH};

    public static String ten(int cap) {
        switch (cap) {
            case DE:  return "Dễ";
            case VUA: return "Vừa";
            default:  return "Khó";
        }
    }

    public static String tuoiCuaCap(int cap) {
        switch (cap) {
            case DE:  return "3-4 tuổi";
            case VUA: return "4-5 tuổi";
            default:  return "5-6 tuổi";
        }
    }

    public static int kep(int cap) { return Math.max(DE, Math.min(KHO, cap)); }

    /** Số tuổi tròn từ ngày sinh (mili-giây). 0 = chưa biết. */
    public static int tuoi(long ngaySinh) {
        if (ngaySinh <= 0) return 0;
        Calendar sinh = Calendar.getInstance();
        sinh.setTimeInMillis(ngaySinh);
        Calendar nay = Calendar.getInstance();
        int t = nay.get(Calendar.YEAR) - sinh.get(Calendar.YEAR);
        if (nay.get(Calendar.DAY_OF_YEAR) < sinh.get(Calendar.DAY_OF_YEAR)) t--;
        return Math.max(0, t);
    }

    /** Phụ huynh chọn "bé mấy tuổi": quy ra ngày sinh ước chừng, nằm giữa năm tuổi đó để tuổi vẫn đúng ~6 tháng. */
    public static long ngaySinhTuTuoi(int tuoi) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.YEAR, -tuoi);
        c.add(Calendar.MONTH, -6);
        return c.getTimeInMillis();
    }

    /** Cấp bắt đầu theo tuổi: 3 tuổi và 4 tuổi Dễ; 5 tuổi Vừa; 6 tuổi Khó. Chưa biết tuổi: Dễ. */
    public static int capKhoiDiem(int tuoi) {
        if (tuoi >= 6) return KHO;
        if (tuoi == 5) return VUA;
        return DE;
    }

    /** Cấp cao nhất được tự mở theo tuổi: bé 3 tuổi tối đa Vừa; từ 4 tuổi (hoặc chưa biết tuổi) mở đủ 3 cấp. */
    public static int capToiDa(int tuoi) {
        return (tuoi > 0 && tuoi <= 3) ? VUA : KHO;
    }

    /** Dạng bài trong vòng học: Học mới -> Luyện tập -> Thử thách (Ôn tập do cờ "Cần ôn" của SM-2 thể hiện). */
    public static String dangBai(BaiHoc b) {
        String l = b.loaiBai == null ? "" : b.loaiBai;
        if (l.equals("TRAC_NGHIEM") || l.equals("DEM") || l.equals("MAU_CHON")) return "Học mới";
        return b.capDo >= KHO ? "Thử thách" : "Luyện tập";
    }
}
