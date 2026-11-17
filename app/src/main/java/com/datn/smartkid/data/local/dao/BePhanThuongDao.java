package com.datn.smartkid.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.BePhanThuong;

import java.util.List;

@Dao
public interface BePhanThuongDao {
    // IGNORE: nếu bé đã có huy hiệu này (trùng khóa chính kép) thì bỏ qua, không báo lỗi
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(BePhanThuong bp);

    @Query("SELECT phanThuongId FROM be_phan_thuong WHERE beId = :beId")
    List<Integer> daDat(int beId);
    @Query("SELECT * FROM be_phan_thuong WHERE beId = :beId")
    List<BePhanThuong> tatCa(int beId);       // đầy đủ ngày đạt, dùng khi đồng bộ
}