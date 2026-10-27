package com.datn.smartkid.ui.lesson;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.data.repository.BaiHocRepository;
import com.datn.smartkid.data.repository.KetQuaRepository;
import com.datn.smartkid.util.SessionManager;

public class LessonViewModel extends AndroidViewModel {
    private final BaiHocRepository baiRepo;
    private final KetQuaRepository kqRepo;
    private final int beId;
    private final long batDau = System.currentTimeMillis();
    private int soLanSai = 0;

    public LessonViewModel(@NonNull Application app) {
        super(app);
        baiRepo = new BaiHocRepository(app);
        kqRepo = new KetQuaRepository(app);
        beId = new SessionManager(app).getCurrentBeId();
    }

    public LiveData<BaiHoc> baiHoc(int id) { return baiRepo.getById(id); }
    public void saiMot() { soLanSai++; }

    /** Tính điểm/sao theo số lần sai, lưu vào DB và trả kết quả để hiển thị. */
    public KetQuaHoc hoanThanh(int baiHocId) {
        KetQuaHoc kq = new KetQuaHoc();
        kq.beId = beId;
        kq.baiHocId = baiHocId;
        kq.soLanSai = soLanSai;
        kq.diem = Math.max(0, 100 - 25 * soLanSai);
        kq.soSao = soLanSai == 0 ? 3 : (soLanSai == 1 ? 2 : 1);
        kq.thoiGianGiay = (int) ((System.currentTimeMillis() - batDau) / 1000);
        kq.thoiDiem = System.currentTimeMillis();
        kqRepo.insert(kq);
        return kq;
    }
}