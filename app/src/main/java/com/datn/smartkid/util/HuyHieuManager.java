package com.datn.smartkid.util;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.BePhanThuong;
import com.datn.smartkid.data.local.entity.PhanThuong;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

/** Nạp danh mục huy hiệu, tính tiến độ và trao huy hiệu. Mọi hàm chạy ở luồng nền. */
public final class HuyHieuManager {
    private HuyHieuManager() {}

    public static final String BAI_CHU = "BAI_CHU", BAI_SO = "BAI_SO", BAI_MAU = "BAI_MAU",
            BAI_HINH = "BAI_HINH", NGAY_LIEN_TIEP = "NGAY_LIEN_TIEP", TONG_SAO = "TONG_SAO";

    /** Một ô huy hiệu trên màn hình: huy hiệu, tiến độ hiện tại, đã đạt chưa. */
    public static class Muc {
        public PhanThuong p;
        public int tienDo;
        public boolean dat;
    }

    private static PhanThuong pt(String ten, String moTa, String loai, int gia, String icon) {
        PhanThuong p = new PhanThuong();
        p.ten = ten;
        p.moTa = moTa;
        p.loaiDieuKien = loai;
        p.giaTriDieuKien = gia;
        p.icon = icon;
        return p;
    }

    /** Nạp danh mục lần đầu (khi bảng còn trống). */
    public static void nap(AppDatabase db) {
        if (db.phanThuongDao().dem() > 0) return;
        List<PhanThuong> ds = new ArrayList<>();
        ds.add(pt("Vua chữ cái", "Học 20 bài chữ cái", BAI_CHU, 20, "🔤"));
        ds.add(pt("Cao thủ đếm số", "Học 20 bài số đếm", BAI_SO, 20, "🔢"));
        ds.add(pt("Họa sĩ nhí", "Học 10 bài màu sắc", BAI_MAU, 10, "🎨"));
        ds.add(pt("Thần hình khối", "Học 10 bài hình khối", BAI_HINH, 10, "🔷"));
        ds.add(pt("Học 7 ngày liên tiếp", "Học mỗi ngày một ít", NGAY_LIEN_TIEP, 7, "📅"));
        ds.add(pt("Siêu sao", "Đạt 100 sao", TONG_SAO, 100, "⭐"));
        db.phanThuongDao().insertAll(ds);
    }

    /** Tiến độ hiện tại của bé theo từng loại điều kiện. */
    public static int tienDo(AppDatabase db, int beId, String loai) {
        switch (loai) {
            case BAI_CHU:  return db.ketQuaHocDao().soBaiDaHoc(beId, Constants.CHU);
            case BAI_SO:   return db.ketQuaHocDao().soBaiDaHoc(beId, Constants.SO);
            case BAI_MAU:  return db.ketQuaHocDao().soBaiDaHoc(beId, Constants.MAU);
            case BAI_HINH: return db.ketQuaHocDao().soBaiDaHoc(beId, Constants.HINH);
            case TONG_SAO: return db.ketQuaHocDao().tongSaoNhanh(beId)
                    + db.ketQuaGameDao().tongSaoNhanh(beId);
            case NGAY_LIEN_TIEP: return chuoiNgay(db, beId);
            default: return 0;
        }
    }

    /** Số ngày học liên tiếp tính đến hôm nay (hoặc đến hôm qua nếu hôm nay bé chưa học). */
    private static int chuoiNgay(AppDatabase db, int beId) {
        long bayGio = System.currentTimeMillis();
        long lech = TimeZone.getDefault().getOffset(bayGio);
        List<Long> ngay = db.ketQuaHocDao().cacNgayHoc(beId, lech);   // mới nhất trước
        long homNay = (bayGio + lech) / 86400000L;
        if (ngay.isEmpty() || ngay.get(0) < homNay - 1) return 0;     // đã đứt chuỗi
        int dem = 1;
        for (int i = 1; i < ngay.size(); i++) {
            if (ngay.get(i) == ngay.get(i - 1) - 1) dem++; else break;
        }
        return dem;
    }

    /** Trao các huy hiệu bé vừa đủ điều kiện; trả về danh sách huy hiệu MỚI đạt. */
    public static List<PhanThuong> kiemTra(AppDatabase db, int beId) {
        List<PhanThuong> moi = new ArrayList<>();
        Set<Integer> daCo = new HashSet<>(db.bePhanThuongDao().daDat(beId));
        for (PhanThuong p : db.phanThuongDao().tatCa()) {
            if (daCo.contains(p.id)) continue;
            if (tienDo(db, beId, p.loaiDieuKien) >= p.giaTriDieuKien) {
                BePhanThuong bp = new BePhanThuong();
                bp.beId = beId;
                bp.phanThuongId = p.id;
                bp.ngayDat = System.currentTimeMillis();
                db.bePhanThuongDao().insert(bp);
                moi.add(p);
            }
        }
        return moi;
    }

    /** Toàn bộ ô huy hiệu kèm tiến độ, để vẽ lên màn hình. */
    public static List<Muc> danhSach(AppDatabase db, int beId) {
        Set<Integer> daCo = new HashSet<>(db.bePhanThuongDao().daDat(beId));
        List<Muc> kq = new ArrayList<>();
        for (PhanThuong p : db.phanThuongDao().tatCa()) {
            Muc m = new Muc();
            m.p = p;
            m.tienDo = tienDo(db, beId, p.loaiDieuKien);
            m.dat = daCo.contains(p.id);
            kq.add(m);
        }
        return kq;
    }
}