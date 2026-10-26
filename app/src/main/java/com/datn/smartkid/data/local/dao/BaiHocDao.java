package com.datn.smartkid.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.BaiHoc;

import java.util.List;

@Dao
public interface BaiHocDao {
    @Insert
    void insertAll(List<BaiHoc> ds);

    @Query("SELECT * FROM bai_hoc WHERE kyNang = :ky ORDER BY capDo, id")
    LiveData<List<BaiHoc>> getByKyNang(String ky);

    @Query("SELECT * FROM bai_hoc WHERE id = :id")
    LiveData<BaiHoc> getById(int id);
}
