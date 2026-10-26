package com.datn.smartkid.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.datn.smartkid.data.local.dao.*;
import com.datn.smartkid.data.local.entity.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {HoSoBe.class, BaiHoc.class, KetQuaHoc.class, PhanThuong.class,
        BePhanThuong.class, BaoCaoAI.class, LichSuHoiThoai.class},
        version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract HoSoBeDao hoSoBeDao();
    public abstract BaiHocDao baiHocDao();
    public abstract KetQuaHocDao ketQuaHocDao();

    // Luồng nền dùng chung cho mọi thao tác ghi
    public static final ExecutorService IO = Executors.newFixedThreadPool(2);

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "smartkid.db")
                            .fallbackToDestructiveMigration()   // chỉ dùng khi đang phát triển
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    IO.execute(() -> SeedData.populate(INSTANCE));
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
