package com.datn.smartkid.data.local;

import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.room.migration.Migration;
import androidx.annotation.NonNull;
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
        version = 8, exportSchema = false)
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

    /** 5 -> 6: thêm uid + capNhat cho hồ sơ bé; bé đã có sẵn được cấp uid ngẫu nhiên, không mất dữ liệu. */
    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE ho_so_be ADD COLUMN uid TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE ho_so_be ADD COLUMN capNhat INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE ho_so_be SET uid = lower(hex(randomblob(16))), "
                    + "capNhat = " + System.currentTimeMillis());
        }
    };

    /** 6 -> 7: cấp độ riêng từng kỹ năng. Bé cũ giữ nguyên (0 = dùng cấp chung), không mất dữ liệu. */
    static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            for (String c : new String[]{"capChu", "capSo", "capMau", "capHinh"}) {
                db.execSQL("ALTER TABLE ho_so_be ADD COLUMN " + c + " INTEGER NOT NULL DEFAULT 0");
            }
        }
    };

    /** 7 -> 8: thêm cấp độ cho kỹ năng Tập viết nét và Kỹ năng sống. Bé cũ giữ nguyên (0 = dùng cấp chung). */
    static final Migration MIGRATION_7_8 = new Migration(7, 8) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            for (String c : new String[]{"capNet", "capSong"}) {
                db.execSQL("ALTER TABLE ho_so_be ADD COLUMN " + c + " INTEGER NOT NULL DEFAULT 0");
            }
        }
    };

    public static final ExecutorService IO = Executors.newFixedThreadPool(2);

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    // Bài học KHÔNG còn nạp ở đây nữa: ContentImporter nạp từ assets/noi_dung.json
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "smartkid.db")
                            .addMigrations(MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
