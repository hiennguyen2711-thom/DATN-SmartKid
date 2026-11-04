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

    @Query("SELECT COALESCE((SELECT SUM(soSao) FROM ket_qua_hoc WHERE beId = :beId), 0) " +
            "+ COALESCE((SELECT SUM(soSao) FROM ket_qua_game WHERE beId = :beId), 0)")
    LiveData<Integer> tongSao(int beId);

    @Query("SELECT COUNT(*) FROM ket_qua_hoc WHERE beId = :beId")
    int tongLuot(int beId);

    @Query("SELECT k.* FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND b.kyNang = :ky ORDER BY k.thoiDiem DESC LIMIT 5")
    List<KetQuaHoc> gan5(int beId, String ky);

    // Dùng cho Nhiệm vụ hàng ngày (và huy hiệu ở GĐ 7)
    @Query("SELECT COUNT(*) FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND b.kyNang = :ky AND k.thoiDiem >= :tu")
    int soBaiTu(int beId, String ky, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_hoc WHERE beId = :beId AND thoiDiem >= :tu")
    int saoTu(int beId, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_hoc WHERE beId = :beId")
    int tongSaoNhanh(int beId);
}
