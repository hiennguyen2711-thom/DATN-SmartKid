package com.datn.smartkid.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.HoSoBeDao;
import com.datn.smartkid.data.local.entity.HoSoBe;

import java.util.List;
import java.util.function.Consumer;

public class HoSoBeRepository {
    private final HoSoBeDao dao;

    public HoSoBeRepository(Application app) {
        dao = AppDatabase.getInstance(app).hoSoBeDao();
    }

    public LiveData<List<HoSoBe>> getAll() { return dao.getAll(); }
    public LiveData<HoSoBe> getById(int id) { return dao.getById(id); }

    // Ghi DB phải ở luồng nền; callback trả id về cho ViewModel
    public void insert(HoSoBe be, Consumer<Long> callback) {
        AppDatabase.IO.execute(() -> {
            long id = dao.insert(be);
            if (callback != null) callback.accept(id);
        });
    }
}