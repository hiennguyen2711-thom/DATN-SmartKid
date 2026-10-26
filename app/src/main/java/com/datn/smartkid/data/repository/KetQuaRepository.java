package com.datn.smartkid.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.KetQuaHocDao;
import com.datn.smartkid.data.local.entity.KetQuaHoc;

public class KetQuaRepository {
    private final KetQuaHocDao dao;

    public KetQuaRepository(Application app) {
        dao = AppDatabase.getInstance(app).ketQuaHocDao();
    }

    public LiveData<Integer> tongSao(int beId) { return dao.tongSao(beId); }

    public void insert(KetQuaHoc kq) { AppDatabase.IO.execute(() -> dao.insert(kq)); }
}
