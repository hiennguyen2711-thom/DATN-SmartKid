package com.datn.smartkid.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.KetQuaGame;

import java.util.List;

@Dao
public interface KetQuaGameDao {
    @Insert
    long insert(KetQuaGame g);
    // Hai truy vấn phục vụ đồng bộ lên server (luồng nền)
    @Query("SELECT * FROM ket_qua_game WHERE beId = :beId AND thoiDiem > :tu ORDER BY thoiDiem")
    List<KetQuaGame> tuThoiDiem(int beId, long tu);
    @Query("SELECT COUNT(*) FROM ket_qua_game WHERE beId = :beId AND loaiGame = :loai AND thoiDiem = :td")
    int dem(int beId, String loai, long td);

    // Hai truy vấn dưới đây phục vụ Nhiệm vụ hàng ngày (loại QUEST là quà, không tính)
    @Query("SELECT COUNT(*) FROM ket_qua_game WHERE beId = :beId AND loaiGame NOT IN ('QUEST', 'SAO_VANG') AND thoiDiem >= :tu")
    int soLuotTu(int beId, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_game WHERE beId = :beId AND loaiGame NOT IN ('QUEST', 'SAO_VANG') AND thoiDiem >= :tu")
    int saoTu(int beId, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_game WHERE beId = :beId AND loaiGame <> 'SAO_VANG'")
    int tongSaoNhanh(int beId);
    @Query("SELECT COALESCE(SUM(thoiGianGiay), 0) FROM ket_qua_game WHERE beId = :beId AND thoiDiem >= :tu")
    int giayTu(int beId, long tu);

    // Sao vàng đặc biệt của Nhiệm vụ hàng ngày (loại SAO_VANG, không lẫn vào sao thường)
    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_game WHERE beId = :beId AND loaiGame = 'SAO_VANG'")
    int tongSaoVang(int beId);
}
