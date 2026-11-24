package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.BaiHoc;

import java.util.Calendar;

/**
 * Lộ trình theo độ tuổi: mỗi kỹ năng có 3 cấp (Dễ / Vừa / Khó), tương ứng 3 lứa tuổi mẫu giáo.
 * "3-4 tuổi" nghĩa là bé đang ở tuổi thứ 3 (đã tròn 3 tuổi), tương tự các cấp sau.
 *  - Cấp 1 Dễ  : 3-4 tuổi, làm quen và khám phá
 *  - Cấp 2 Vừa : 4-5 tuổi, mở rộng tư duy và kỹ năng
 *  - Cấp 3 Khó : 5-6 tuổi, sẵn sàng vào lớp Một
 * Một cấp được mở khi (1) bé đã học xong mọi bài của cấp liền trước, hoặc (2) bé đã đủ tuổi học cấp đó
 * (xem capKhoiDiem). Phụ huynh vẫn mở tay được trong Khu phụ huynh > Cài đặt.
 * Kết quả làm đúng/sai không làm tăng hay giảm cấp.
 */
public final class CapDo {
    private CapDo() {}

    public static final int DE = 1, VUA = 2, KHO = 3;
    public static final String[] KY_NANG = {Constants.CHU, Constants.SO,
            Constants.MAU, Constants.HINH, Constants.SONG};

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

    /** Tên ngắn của giai đoạn học trong lộ trình. */
    public static String loTrinh(int cap) {
        switch (cap) {
            case DE:  return "Làm quen và khám phá";
            case VUA: return "Mở rộng tư duy và kỹ năng";
            default:  return "Sẵn sàng vào lớp Một";
        }
    }

    /** Mô tả đầy đủ trọng tâm của từng giai đoạn (hiện cho phụ huynh). */
    public static String moTaLoTrinh(int cap) {
        switch (cap) {
            case DE:
                return "Phát triển ngôn ngữ, giác quan và vận động tinh (cầm bút, tô màu, lắp ráp); "
                        + "nhận biết màu sắc, hình khối, số đếm cơ bản và thói quen tự phục vụ.";
            case VUA:
                return "Làm quen chữ cái, ghép vần đơn giản; đếm và so sánh số lượng; tư duy logic, quy luật; "
                        + "kỹ năng giao tiếp, hợp tác; giữ tập trung khoảng 15-20 phút mỗi hoạt động.";
            default:
                return "Củng cố bảng chữ cái, tập đọc và tập viết cơ bản; số đếm, cộng trừ trong phạm vi 10; "
                        + "rèn nề nếp lớp học và tâm lý tự tin.";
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

    /** Cấp bắt đầu theo tuổi: 3 tuổi Dễ; 4 tuổi Vừa; từ 5 tuổi Khó. Chưa biết tuổi: Dễ. */
    public static int capKhoiDiem(int tuoi) {
        if (tuoi >= 5) return KHO;
        if (tuoi == 4) return VUA;
        return DE;
    }

    /** (Không còn dùng để tự tăng cấp.) Cấp cao nhất theo tuổi: bé 3 tuổi tối đa Vừa; từ 4 tuổi mở đủ 3 cấp. */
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
