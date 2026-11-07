package com.datn.smartkid.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.KetQuaGame;

@Dao
public interface KetQuaGameDao {
    @Insert
    long insert(KetQuaGame g);

    // Hai truy vấn dưới đây phục vụ Nhiệm vụ hàng ngày (loại QUEST là quà, không tính)
    @Query("SELECT COUNT(*) FROM ket_qua_game WHERE beId = :beId AND loaiGame <> 'QUEST' AND thoiDiem >= :tu")
    int soLuotTu(int beId, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_game WHERE beId = :beId AND loaiGame <> 'QUEST' AND thoiDiem >= :tu")
    int saoTu(int beId, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_game WHERE beId = :beId")
    int tongSaoNhanh(int beId);
    @Query("SELECT COALESCE(SUM(thoiGianGiay), 0) FROM ket_qua_game WHERE beId = :beId AND thoiDiem >= :tu")
    int giayTu(int beId, long tu);
}