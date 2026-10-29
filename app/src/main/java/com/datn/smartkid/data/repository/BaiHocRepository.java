package com.datn.smartkid.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.BaiHocDao;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;

import java.util.List;

public class BaiHocRepository {
    private final BaiHocDao dao;

    public BaiHocRepository(Application app) {
        dao = AppDatabase.getInstance(app).baiHocDao();
    }
    public LiveData<List<BaiHoc>> getByKyNang(String ky) { return dao.getByKyNang(ky); }
    public LiveData<BaiHoc> getById(int id) { return dao.getById(id); }
    public LiveData<List<BaiHocItem>> danhSachVoiTienDo(String ky, int beId) {
        return dao.danhSachVoiTienDo(ky, beId);
    }
}
