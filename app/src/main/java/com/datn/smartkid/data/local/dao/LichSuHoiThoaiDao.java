package com.datn.smartkid.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.LichSuHoiThoai;

import java.util.List;

@Dao
public interface LichSuHoiThoaiDao {
    @Insert
    void insert(LichSuHoiThoai m);

    @Query("SELECT * FROM lich_su_hoi_thoai WHERE beId = :beId ORDER BY thoiDiem DESC, id DESC LIMIT :n")
    List<LichSuHoiThoai> ganNhat(int beId, int n);       // mới nhất trước

    @Query("DELETE FROM lich_su_hoi_thoai WHERE beId = :beId")
    void xoaTheoBe(int beId);
}