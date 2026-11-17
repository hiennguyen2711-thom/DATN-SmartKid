package com.datn.smartkid.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.datn.smartkid.data.local.dao.BaiHocDao;
import com.datn.smartkid.data.local.dao.BaoCaoAIDao;
import com.datn.smartkid.data.local.dao.BePhanThuongDao;
import com.datn.smartkid.data.local.dao.HoSoBeDao;
import com.datn.smartkid.data.local.dao.KetQuaGameDao;
import com.datn.smartkid.data.local.dao.KetQuaHocDao;
import com.datn.smartkid.data.local.dao.LichSuHoiThoaiDao;
import com.datn.smartkid.data.local.dao.PhanThuongDao;
import com.datn.smartkid.data.local.dao.TienDoBaiDao;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.entity.BaoCaoAI;
import com.datn.smartkid.data.local.entity.BePhanThuong;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.local.entity.KetQuaGame;
import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.data.local.entity.LichSuHoiThoai;
import com.datn.smartkid.data.local.entity.PhanThuong;
import com.datn.smartkid.data.local.entity.TienDoBai;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {HoSoBe.class, BaiHoc.class, KetQuaHoc.class, PhanThuong.class,
        BePhanThuong.class, BaoCaoAI.class, LichSuHoiThoai.class, TienDoBai.class,
        KetQuaGame.class},
        version = 5, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract HoSoBeDao hoSoBeDao();
    public abstract BaiHocDao baiHocDao();
    public abstract KetQuaHocDao ketQuaHocDao();
    public abstract TienDoBaiDao tienDoBaiDao();
    public abstract KetQuaGameDao ketQuaGameDao();
    public abstract PhanThuongDao phanThuongDao();
    public abstract BePhanThuongDao bePhanThuongDao();
    public abstract BaoCaoAIDao baoCaoAIDao();
    public abstract LichSuHoiThoaiDao lichSuHoiThoaiDao();

    public static final ExecutorService IO = Executors.newFixedThreadPool(2);

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    // Bài học KHÔNG còn nạp ở đây nữa: ContentImporter nạp từ assets/noi_dung.json
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "smartkid.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
