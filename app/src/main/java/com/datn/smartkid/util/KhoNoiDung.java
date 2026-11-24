package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.BaiHoc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Kho nội dung dành riêng cho MỘT bé, để mini game chỉ dùng thứ bé đã/đang học và đúng cấp độ (tuổi) của bé.
 *
 * "Nội dung" (item) là mã của chữ cái / số / màu / hình: ví dụ "B", "7", "XANH_LA", "TAM_GIAC".
 * Với mỗi kỹ năng, kho gồm (theo thứ tự ưu tiên):
 *   1. nền tảng: nội dung của các cấp thấp hơn cấp hiện tại (bé đã ở cấp này thì coi như đã qua các cấp dưới);
 *   2. bài bé đã làm ít nhất một lần;
 *   3. bài đang học: bài đầu tiên chưa làm ở cấp hiện tại (đúng bài đang mở trong danh sách bài);
 *   4. nếu còn thiếu so với mức game cần (bé mới, chưa học nhiều): bổ sung các bài kế tiếp của cấp hiện tại,
 *      theo đúng thứ tự bé sẽ học tới. Không bao giờ lấy nội dung của cấp cao hơn cấp hiện tại (trừ khi bé đã làm trước).
 */
public final class KhoNoiDung {
    private final Map<String, List<BaiHoc>> theoKy = new HashMap<>();
    private final Set<String> daHoc = new HashSet<>();
    private final Map<String, Integer> cap = new HashMap<>();

    public KhoNoiDung(List<BaiHoc> tatCa, Collection<String> maDaHoc,
                      int capChu, int capSo, int capMau, int capHinh) {
        if (tatCa != null) {
            for (BaiHoc b : tatCa) {
                List<BaiHoc> l = theoKy.get(b.kyNang);
                if (l == null) { l = new ArrayList<>(); theoKy.put(b.kyNang, l); }
                l.add(b);
            }
        }
        for (List<BaiHoc> l : theoKy.values()) {
            Collections.sort(l, new Comparator<BaiHoc>() {
                @Override public int compare(BaiHoc a, BaiHoc b) {
                    if (a.capDo != b.capDo) return a.capDo - b.capDo;
                    if (a.thuTu != b.thuTu) return a.thuTu - b.thuTu;
                    return a.id - b.id;
                }
            });
        }
        if (maDaHoc != null) daHoc.addAll(maDaHoc);
        cap.put(Constants.CHU, CapDo.kep(capChu));
        cap.put(Constants.SO, CapDo.kep(capSo));
        cap.put(Constants.MAU, CapDo.kep(capMau));
        cap.put(Constants.HINH, CapDo.kep(capHinh));
    }

    public int cap(String ky) {
        Integer c = cap.get(ky);
        return c == null ? CapDo.DE : c;
    }

    public int soBaiDaHoc() { return daHoc.size(); }

    public boolean daHocBai(BaiHoc b) { return daHoc.contains(b.ma); }

    /** Tất cả bài của kỹ năng, đã xếp theo cấp rồi thứ tự (đúng thứ tự trong danh sách bài). */
    public List<BaiHoc> bai(String ky) {
        List<BaiHoc> l = theoKy.get(ky);
        return l == null ? Collections.<BaiHoc>emptyList() : l;
    }

    /** Bài đang học: bài đầu tiên chưa làm ở cấp hiện tại; null nếu bé đã làm hết bài của cấp này. */
    public BaiHoc baiDangHoc(String ky) {
        int c = cap(ky);
        for (BaiHoc b : bai(ky)) if (b.capDo == c && !daHoc.contains(b.ma)) return b;
        return null;
    }

    /**
     * Nội dung bé biết/đang học của một kỹ năng (không trùng, đã xáo theo thứ tự học).
     * @param toiThieu số nội dung tối thiểu game cần; thiếu thì bổ sung theo mô tả ở đầu lớp
     */
    public List<String> noiDung(String ky, int toiThieu) {
        Set<String> kq = new LinkedHashSet<>();
        List<BaiHoc> ds = bai(ky);
        int c = cap(ky);

        for (BaiHoc b : ds) if (b.capDo < c) kq.addAll(noiDungCua(b));
        for (BaiHoc b : ds) if (b.capDo >= c && daHoc.contains(b.ma)) kq.addAll(noiDungCua(b));
        BaiHoc dang = baiDangHoc(ky);
        if (dang != null) kq.addAll(noiDungCua(dang));

        for (BaiHoc b : ds) {
            if (kq.size() >= toiThieu) break;
            if (b.capDo == c && !daHoc.contains(b.ma)) kq.addAll(noiDungCua(b));
        }
        for (BaiHoc b : ds) {                      // chốt chặn cuối: cấp quá ít nội dung
            if (kq.size() >= toiThieu) break;
            kq.addAll(noiDungCua(b));
        }
        return new ArrayList<>(kq);
    }

    /** Nội dung "đang luyện": bé đã làm ở cấp hiện tại trở lên, cộng bài đang học. Game cho xuất hiện nhiều hơn. */
    public Set<String> trongTam(String ky) {
        Set<String> kq = new LinkedHashSet<>();
        int c = cap(ky);
        for (BaiHoc b : bai(ky)) if (b.capDo >= c && daHoc.contains(b.ma)) kq.addAll(noiDungCua(b));
        BaiHoc dang = baiDangHoc(ky);
        if (dang != null) kq.addAll(noiDungCua(dang));
        return kq;
    }

    /**
     * Câu hỏi cho Cuộc đua: các bài trắc nghiệm/đếm/tính mà TOÀN BỘ nội dung của bài nằm trong những gì bé biết,
     * ở cấp không cao hơn cấp hiện tại. Dạng câu hỏi theo cấp (kế hoạch mục 4 - Quiz Race):
     *   cấp 1: nhận diện đơn giản; cấp 2: thêm đếm/so sánh; cấp 3: thêm phép cộng/trừ.
     */
    public List<BaiHoc> cauHoiDua(String ky) {
        int c = cap(ky);
        Set<String> biet = new HashSet<>(noiDung(ky, 6));
        List<BaiHoc> kq = new ArrayList<>();
        for (BaiHoc b : bai(ky)) {
            if (b.capDo > c || !hopCauHoiDua(b, c)) continue;
            List<String> it = noiDungCua(b);
            if (!it.isEmpty() && biet.containsAll(it)) kq.add(b);
        }
        return kq;
    }

    static boolean hopCauHoiDua(BaiHoc b, int cap) {
        String l = b.loaiBai == null ? "" : b.loaiBai;
        String ma = b.ma == null ? "" : b.ma;
        if (l.equals("CONG") || l.equals("TRU")) return cap >= 3;
        if (ma.startsWith("SO_SS_") || ma.startsWith("SO_LS_")) return cap >= 2;
        return l.equals("TRAC_NGHIEM") || l.equals("DEM");
    }

    // ------------------------------------------------------------------ mã bài -> nội dung
    // Quy ước mã bài do ContentImporter đặt (CHU_NB_B, SO_CONG_2_3, MAU_NHAN_XANH_LA, HINH_VAT_TRON_1...).

    /** Các nội dung (chữ/số/màu/hình) mà một bài dạy. Bài tô màu, ghép hình không gắn nội dung nào. */
    public static List<String> noiDungCua(BaiHoc b) {
        List<String> r = new ArrayList<>();
        String ma = b.ma == null ? "" : b.ma;
        if (Constants.CHU.equals(b.kyNang)) {
            if (ma.startsWith("CHU_")) r.add(ma.substring(ma.lastIndexOf('_') + 1));
        } else if (Constants.SO.equals(b.kyNang)) {
            String[] p = ma.split("_");
            try {
                if (ma.startsWith("SO_NB_") || ma.startsWith("SO_DEM_") || ma.startsWith("SO_TO_")) {
                    r.add(String.valueOf(Integer.parseInt(p[2])));
                } else if (ma.startsWith("SO_LS_")) {
                    int n = Integer.parseInt(p[2]);
                    r.add(String.valueOf(n));
                    r.add(String.valueOf(n + 1));
                } else if (ma.startsWith("SO_SS_")) {
                    r.add(String.valueOf(Integer.parseInt(p[2])));
                    r.add(String.valueOf(Integer.parseInt(p[3])));
                } else if (ma.startsWith("SO_CONG_") || ma.startsWith("SO_TRU_")) {
                    int x = Integer.parseInt(p[2]), y = Integer.parseInt(p[3]);
                    r.add(String.valueOf(x));
                    r.add(String.valueOf(y));
                    r.add(String.valueOf(ma.startsWith("SO_CONG_") ? x + y : x - y));
                }
            } catch (RuntimeException ignored) { }
        } else if (Constants.MAU.equals(b.kyNang)) {
            if (ma.startsWith("MAU_CHON_")) r.add(ma.substring("MAU_CHON_".length()));
            else if (ma.startsWith("MAU_NHAN_")) r.add(ma.substring("MAU_NHAN_".length()));
        } else if (Constants.HINH.equals(b.kyNang)) {
            if (ma.startsWith("HINH_PL_")) r.add(ma.substring("HINH_PL_".length()));
            else if (ma.startsWith("HINH_NHAN_")) r.add(ma.substring("HINH_NHAN_".length()));
            else if (ma.startsWith("HINH_VAT_")) {
                String s = ma.substring("HINH_VAT_".length());      // TAM_GIAC_2 -> TAM_GIAC
                int k = s.lastIndexOf('_');
                r.add(k > 0 ? s.substring(0, k) : s);
            }
        }
        return r;
    }
}
