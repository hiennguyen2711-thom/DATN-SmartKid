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

    // Cấp độ KHÔNG còn tự tăng/giảm theo kết quả làm bài: cấp mở theo tuổi hoặc khi bé học xong cấp trước
    // (xem LessonListFragment.moCap). CAP_TB không còn được ghi, chỉ giữ để không lỗi dữ liệu cũ.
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
            SyncManager.lenLich(app);                          // đẩy lên tài khoản (nếu đã đăng nhập)
        });
    }
}