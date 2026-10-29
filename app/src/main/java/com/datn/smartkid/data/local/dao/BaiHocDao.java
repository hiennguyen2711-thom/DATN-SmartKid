package com.datn.smartkid.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;

import java.util.List;

@Dao
public interface BaiHocDao {
    @Insert
    void insertAll(List<BaiHoc> ds);
    @Query("SELECT COUNT(*) FROM bai_hoc")
    int dem();

    @Query("SELECT * FROM bai_hoc WHERE kyNang = :ky ORDER BY capDo, id")
    LiveData<List<BaiHoc>> getByKyNang(String ky);

    @Query("SELECT * FROM bai_hoc WHERE id = :id")
    LiveData<BaiHoc> getById(int id);

    @Query("SELECT b.*, COALESCE(MAX(k.soSao), 0) AS saoTotNhat, " +
            "CASE WHEN t.baiHocId IS NOT NULL AND " +
            "((SELECT COUNT(*) FROM ket_qua_hoc WHERE beId = :beId) - t.lanCuoi) >= t.khoangCach " +
            "THEN 1 ELSE 0 END AS canOn " +
            "FROM bai_hoc b " +
            "LEFT JOIN ket_qua_hoc k ON k.baiHocId = b.id AND k.beId = :beId " +
            "LEFT JOIN tien_do_bai t ON t.baiHocId = b.id AND t.beId = :beId " +
            "WHERE b.kyNang = :ky GROUP BY b.id ORDER BY canOn DESC, b.capDo, b.id")
    LiveData<List<BaiHocItem>> danhSachVoiTienDo(String ky, int beId);
}
