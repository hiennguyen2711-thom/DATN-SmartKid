package com.datn.smartkid.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.KetQuaHoc;

import java.util.List;

@Dao
public interface KetQuaHocDao {
    @Insert
    long insert(KetQuaHoc kq);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_hoc WHERE beId = :beId")
    LiveData<Integer> tongSao(int beId);

    @Query("SELECT COUNT(*) FROM ket_qua_hoc WHERE beId = :beId")
    int tongLuot(int beId);

    @Query("SELECT k.* FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND b.kyNang = :ky ORDER BY k.thoiDiem DESC LIMIT 5")
    List<KetQuaHoc> gan5(int beId, String ky);
}
