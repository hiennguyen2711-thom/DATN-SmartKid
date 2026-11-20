package com.datn.smartkid.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.data.local.model.IdMa;

import java.util.List;

@Dao
public interface BaiHocDao {
    @Insert long chen(BaiHoc b);
    @Update void capNhat(BaiHoc b);

    @Query("SELECT COUNT(*) FROM bai_hoc") int dem();
    @Query("SELECT * FROM bai_hoc WHERE ma = :ma LIMIT 1") BaiHoc theoMa(String ma);
    @Query("SELECT ma FROM bai_hoc") List<String> tatCaMa();
    @Query("SELECT id, ma FROM bai_hoc") List<IdMa> idMa();     // đổi id <-> mã khi đồng bộ
    @Query("DELETE FROM bai_hoc WHERE ma IN (:ds)") void xoaTheoMa(List<String> ds);

    @Query("SELECT * FROM bai_hoc WHERE kyNang = :ky ORDER BY capDo, thuTu, id")
    LiveData<List<BaiHoc>> getByKyNang(String ky);

    @Query("SELECT * FROM bai_hoc WHERE id = :id")
    LiveData<BaiHoc> getById(int id);
    @Query("SELECT * FROM bai_hoc WHERE id = :id LIMIT 1")
    BaiHoc theoIdSync(int id);           // luồng nền

    @Query("SELECT b.*, " +
            "COALESCE(MAX(k.soSao), 0) as saoTotNhat, " +
            "COUNT(k.id) as soLanLam, " +
            "COALESCE((SELECT CASE WHEN (SELECT COUNT(*) FROM ket_qua_hoc WHERE beId = :beId) - t.lanCuoi >= t.khoangCach THEN 1 ELSE 0 END " +
            "FROM tien_do_bai t WHERE t.beId = :beId AND t.baiHocId = b.id), 0) as canOn " +
            "FROM bai_hoc b " +
            "LEFT JOIN ket_qua_hoc k ON b.id = k.baiHocId AND k.beId = :beId " +
            "WHERE b.kyNang = :ky " +
            "GROUP BY b.id " +
            "ORDER BY b.capDo, b.thuTu, b.id")
    LiveData<List<BaiHocItem>> danhSachVoiTienDo(String ky, int beId);
    @Query("SELECT * FROM bai_hoc WHERE kyNang = :ky ORDER BY capDo, thuTu, id")
    List<BaiHoc> theoKyNangSync(String ky);   // luồng nền: đúng thứ tự trong danh sách bài
    @Query("SELECT * FROM bai_hoc ORDER BY kyNang, capDo, thuTu, id")
    List<BaiHoc> tatCaSync();            // luồng nền: kho nội dung cho mini game
    @Query("SELECT COUNT(*) FROM bai_hoc WHERE kyNang = :ky")
    int demTheoKyNang(String ky);
}
