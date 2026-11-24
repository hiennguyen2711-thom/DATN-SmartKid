package com.datn.smartkid.util;

import android.content.Context;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.local.entity.KetQuaHoc;

import java.util.ArrayList;
import java.util.List;

/**
 * Mọi thứ mini game cần biết về bé đang chơi: tuổi/cấp độ từng kỹ năng, bài đã học, kỹ năng đang luyện,
 * độ chính xác gần đây. Nạp một lần ở luồng nền trước khi vào game (xem GameBaseFragment).
 */
public final class HoSoGame {
    public final int beId;
    public final String ten;
    public final int avatar;
    public final int tuoi;                 // 0 = chưa biết
    public final int capChung;             // cấp trung bình của 4 kỹ năng
    public final KhoNoiDung kho;
    public final String kyDangLuyen;       // kỹ năng bé vừa học gần nhất (mặc định chữ cái)
    public final float chinhXac;           // tỉ lệ làm đúng ngay lần đầu ở các bài gần đây, mặc định 0,7

    private HoSoGame(int beId, String ten, int avatar, int tuoi, int capChung, KhoNoiDung kho,
                     String kyDangLuyen, float chinhXac) {
        this.beId = beId; this.ten = ten; this.avatar = avatar; this.tuoi = tuoi;
        this.capChung = capChung; this.kho = kho; this.kyDangLuyen = kyDangLuyen; this.chinhXac = chinhXac;
    }

    public int cap(String ky) { return kho.cap(ky); }

    /** Gọi ở luồng nền. */
    public static HoSoGame nap(Context ctx) {
        Context app = ctx.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(app);
        int beId = new SessionManager(app).getCurrentBeId();
        HoSoBe be = db.hoSoBeDao().theoIdSync(beId);
        if (be == null) { be = new HoSoBe(); be.datCapTheoTuoi(); }

        List<BaiHoc> tatCa = db.baiHocDao().tatCaSync();
        List<String> daHoc = db.ketQuaHocDao().maDaHoc(beId);
        KhoNoiDung kho = new KhoNoiDung(tatCa, daHoc,
                be.capHienTai(Constants.CHU), be.capHienTai(Constants.SO),
                be.capHienTai(Constants.MAU), be.capHienTai(Constants.HINH));

        String ky = db.ketQuaHocDao().kyNangGanNhat(beId);
        if (ky == null) ky = Constants.CHU;

        // độ chính xác: trung bình các kỹ năng đã có đủ 3 bài gần đây
        float tong = 0;
        int dem = 0;
        for (String k : CapDo.KY_NANG) {
            List<KetQuaHoc> gan = db.ketQuaHocDao().gan5(beId, k);
            if (gan.size() < 3) continue;
            int dung = 0;
            for (KetQuaHoc q : gan) if (q.soLanSai == 0) dung++;
            tong += dung / (float) gan.size();
            dem++;
        }
        float chinhXac = dem == 0 ? 0.7f : tong / dem;
        return new HoSoGame(beId, be.ten, be.avatar, CapDo.tuoi(be.ngaySinh), be.capTrungBinh(),
                kho, ky, chinhXac);
    }

    /** Dùng khi không đọc được dữ liệu: game vẫn mở được nhưng báo "chưa có nội dung". */
    public static HoSoGame macDinh() {
        return new HoSoGame(-1, "", 0, 0, CapDo.DE,
                new KhoNoiDung(new ArrayList<BaiHoc>(), new ArrayList<String>(), 1, 1, 1, 1),
                Constants.CHU, 0.7f);
    }
}
