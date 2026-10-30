package com.datn.smartkid.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.TienDoBai;

@Dao
public interface TienDoBaiDao {
    @Query("SELECT * FROM tien_do_bai WHERE beId = :beId AND baiHocId = :baiId")
    TienDoBai get(int beId, int baiId);          // đồng bộ: gọi ở luồng nền

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void luu(TienDoBai t);                       // chưa có thì thêm, có rồi thì ghi đè
}