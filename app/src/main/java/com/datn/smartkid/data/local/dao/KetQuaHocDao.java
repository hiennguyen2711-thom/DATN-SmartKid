package com.datn.smartkid.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.KetQuaHoc;

@Dao
public interface KetQuaHocDao {
    @Insert
    long insert(KetQuaHoc kq);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_hoc WHERE beId = :beId")
    LiveData<Integer> tongSao(int beId);
}
