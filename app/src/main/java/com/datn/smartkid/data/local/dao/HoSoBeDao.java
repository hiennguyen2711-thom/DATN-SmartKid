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
}