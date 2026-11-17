package com.datn.smartkid.data.repository;

import com.datn.smartkid.data.sync.SyncManager;
import android.app.Application;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.KetQuaGameDao;
import com.datn.smartkid.data.local.entity.KetQuaGame;
import com.datn.smartkid.util.SessionManager;

public class GameRepository {
    private final KetQuaGameDao dao;
    private final int beId;
    private final Application app;

    public GameRepository(Application app) {
        this.app = app;
        dao = AppDatabase.getInstance(app).ketQuaGameDao();
        beId = new SessionManager(app).getCurrentBeId();
    }

    /** Ghi một lượt chơi (chạy ở luồng nền). */
    public void luu(String loaiGame, int diem, int sao, int giay) {
        KetQuaGame g = new KetQuaGame();
        g.beId = beId;
        g.loaiGame = loaiGame;
        g.diem = diem;
        g.soSao = sao;
        g.thoiGianGiay = giay;
        g.thoiDiem = System.currentTimeMillis();
        AppDatabase.IO.execute(() -> {
            dao.insert(g);
            SyncManager.lenLich(app);
        });
    }
}