package com.datn.smartkid.data.repository;

import com.datn.smartkid.data.sync.SyncManager;
import android.app.Application;

import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.KetQuaHocDao;
import com.datn.smartkid.data.local.dao.TienDoBaiDao;
import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.data.local.entity.TienDoBai;
import com.datn.smartkid.util.AdaptiveEngine;
import com.datn.smartkid.util.CapDo;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.Sm2;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.entity.HoSoBe;
import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;

public class KetQuaRepository {
    private final KetQuaHocDao dao;
    private final TienDoBaiDao tienDoDao;
    private final Application app;

    public KetQuaRepository(Application app) {
        this.app = app;
        AppDatabase db = AppDatabase.getInstance(app);
        dao = db.ketQuaHocDao();
        tienDoDao = db.tienDoBaiDao();
    }

    /**
     * Rule-based Adaptive Difficulty: sau mỗi bài, xét 5 lần gần nhất ở cấp bé đang học (kể từ lần đổi cấp cuối)
     * rồi tăng/giảm cấp của kỹ năng đó. Chạy ở luồng nền. Kết quả để màn danh sách bài báo cho bé.
     */
    private void tuDieuChinhCap(KetQuaHoc kq) {
        AppDatabase db = AppDatabase.getInstance(app);
        BaiHoc bai = db.baiHocDao().theoIdSync(kq.baiHocId);
        HoSoBe be = db.hoSoBeDao().theoIdSync(kq.beId);
        if (bai == null || be == null) return;

        SharedPreferences sp = app.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
        String khoaMoc = CAP_DOI + kq.beId + "_" + bai.kyNang;
        int capNay = be.capHienTai(bai.kyNang);
        if (bai.capDo != capNay) return;                      // làm bài ở cấp khác (ôn lại/làm trước): không tính

        List<KetQuaHoc> gan = dao.gan5CapDo(kq.beId, bai.kyNang, capNay, sp.getLong(khoaMoc, 0L));
        int dx = AdaptiveEngine.deXuat(gan);
        int moi = capNay;
        if (dx == AdaptiveEngine.TANG) moi = Math.min(capNay + 1, CapDo.capToiDa(CapDo.tuoi(be.ngaySinh)));
        else if (dx == AdaptiveEngine.GIAM) moi = Math.max(capNay - 1, CapDo.DE);
        if (moi == capNay) return;

        be.datCap(bai.kyNang, moi);
        be.capNhat = System.currentTimeMillis();
        db.hoSoBeDao().update(be);
        sp.edit().putLong(khoaMoc, System.currentTimeMillis())                  // bắt đầu cửa sổ 5 lần mới
                .putInt(CAP_TB + kq.beId + "_" + bai.kyNang, moi > capNay ? 1 : -1).apply();
    }

    public static final String CAP_DOI = "cap_doi_", CAP_TB = "cap_tb_";

    public LiveData<Integer> tongSao(int beId) { return dao.tongSao(beId); }

    /** Đồng bộ – chỉ gọi từ luồng nền. */
    public List<KetQuaHoc> gan5(int beId, String ky) { return dao.gan5(beId, ky); }

    /** Ghi kết quả rồi cập nhật hồ sơ ghi nhớ SM-2 của bài đó. */
    public void luu(KetQuaHoc kq) {
        AppDatabase.IO.execute(() -> {
            dao.insert(kq);
            int tong = dao.tongLuot(kq.beId);                  // đã gồm lượt vừa chơi
            TienDoBai t = tienDoDao.get(kq.beId, kq.baiHocId);
            if (t == null) {
                t = new TienDoBai();
                t.beId = kq.beId;
                t.baiHocId = kq.baiHocId;
            }
            tienDoDao.luu(Sm2.capNhat(t, kq.soLanSai, tong));
            tuDieuChinhCap(kq);
            SyncManager.lenLich(app);                          // đẩy lên tài khoản (nếu đã đăng nhập)
        });
    }
}