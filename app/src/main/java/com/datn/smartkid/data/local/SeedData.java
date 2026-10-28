package com.datn.smartkid.data.local;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.util.Constants;

import java.util.ArrayList;
import java.util.List;

public final class SeedData {
    private SeedData() {}

    public static void populate(AppDatabase db) {
        List<BaiHoc> ds = new ArrayList<>();
        ds.add(bai(Constants.CHU, "TRAC_NGHIEM", "Chữ A – Ấm áp", "Chạm vào chữ A", 1, "A", "A,B,C,D"));
        ds.add(bai(Constants.CHU, "TO_CHU", "Tô chữ B", "Tô theo nét chữ B", 1, "B", ""));
        ds.add(bai(Constants.CHU, "KEO_THA", "Ghép từ: Bò", "Ghép thành từ Bò", 1, "BÒ", "B,Ò"));
        ds.add(bai(Constants.CHU, "TRAC_NGHIEM", "Chữ C – Con cò", "Chạm vào chữ C", 2, "C", "C,D,E,G"));

        ds.add(bai(Constants.SO, "DEM", "Đếm quả táo", "Có mấy quả táo?", 1, "4", "3,4,5,6"));
        ds.add(bai(Constants.SO, "CONG", "Phép cộng đơn giản", "2 + 3 = ?", 1, "5", "3,4,5,6"));
        ds.add(bai(Constants.SO, "DEM", "Đếm 7 quả táo", "Có mấy quả táo?", 2, "7", "5,6,7,8"));
        ds.add(bai(Constants.SO, "CONG", "Cộng lớn hơn", "4 + 3 = ?", 2, "7", "5,6,7,8"));

        ds.add(bai(Constants.MAU, "MAU_CHON", "Nhận diện màu đỏ", "Chạm vào tất cả đồ vật màu đỏ", 1, "DO", ""));
        ds.add(bai(Constants.MAU, "TO_MAU", "Tô màu chú gà", "Hãy tô màu cho chú gà", 1, "GA", ""));
        ds.add(bai(Constants.MAU, "MAU_CHON", "Nhận diện màu vàng", "Chạm vào tất cả đồ vật màu vàng", 2, "VANG", ""));
        ds.add(bai(Constants.MAU, "MAU_CHON", "Nhận diện màu xanh lá", "Chạm vào tất cả đồ vật màu xanh lá", 2, "XANH_LA", ""));

        ds.add(bai(Constants.HINH, "PHAN_LOAI", "Nhận diện hình tròn", "Kéo hình tròn vào ô", 1, "TRON", "TRON,VUONG,TAMGIAC"));
        ds.add(bai(Constants.HINH, "TANGRAM", "Ghép ngôi nhà", "Ghép các mảnh thành ngôi nhà", 2, "NHA", ""));
        db.baiHocDao().insertAll(ds);

    }

    private static BaiHoc bai(String ky, String loai, String tieuDe, String cauHoi,
                              int cap, String dapAn, String luaChon) {
        BaiHoc b = new BaiHoc();
        b.kyNang = ky; b.loaiBai = loai; b.tieuDe = tieuDe; b.cauHoi = cauHoi;
        b.capDo = cap; b.dapAn = dapAn; b.luaChon = luaChon;
        return b;
    }
}