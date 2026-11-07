package com.datn.smartkid.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.PhanThuong;

import java.util.List;

@Dao
public interface PhanThuongDao {
    @Insert
    void insertAll(List<PhanThuong> ds);

    @Query("SELECT COUNT(*) FROM phan_thuong")
    int dem();

    @Query("SELECT * FROM phan_thuong ORDER BY id")
    List<PhanThuong> tatCa();
}