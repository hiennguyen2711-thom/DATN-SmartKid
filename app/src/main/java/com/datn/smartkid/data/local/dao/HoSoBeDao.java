package com.datn.smartkid.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.datn.smartkid.data.local.entity.HoSoBe;

import java.util.List;

@Dao
public interface HoSoBeDao {
    @Insert
    long insert(HoSoBe be);          // trả về id vừa tạo
    @Update
    void update(HoSoBe be);
    @Delete
    void delete(HoSoBe be);

    @Query("SELECT * FROM ho_so_be ORDER BY id")
    LiveData<List<HoSoBe>> getAll();         // LiveData: DB đổi là UI tự đổi

    @Query("SELECT * FROM ho_so_be WHERE id = :id")
    LiveData<HoSoBe> getById(int id);
    @Query("SELECT * FROM ho_so_be ORDER BY id")
    List<HoSoBe> tatCaSync();            // bản đồng bộ, chỉ gọi ở luồng nền

    @Query("SELECT * FROM ho_so_be WHERE id = :id LIMIT 1")
    HoSoBe theoIdSync(int id);           // luồng nền
    @Query("SELECT * FROM ho_so_be WHERE uid = :uid LIMIT 1")
    HoSoBe theoUid(String uid);          // dùng khi đồng bộ, chỉ gọi ở luồng nền
    @Query("DELETE FROM ho_so_be WHERE id = :id")
    void xoaTheoId(int id);              // các bảng con tự xóa theo (ON DELETE CASCADE)
}