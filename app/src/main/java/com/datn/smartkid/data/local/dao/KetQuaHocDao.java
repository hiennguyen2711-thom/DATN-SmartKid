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
            "+ COALESCE((SELECT SUM(soSao) FROM ket_qua_game WHERE beId = :beId AND loaiGame <> 'SAO_VANG'), 0)")
    LiveData<Integer> tongSao(int beId);

    @Query("SELECT COUNT(*) FROM ket_qua_hoc WHERE beId = :beId")
    int tongLuot(int beId);
    // Hai truy vấn phục vụ đồng bộ lên server (luồng nền)
    @Query("SELECT * FROM ket_qua_hoc WHERE beId = :beId AND thoiDiem > :tu ORDER BY thoiDiem")
    List<KetQuaHoc> tuThoiDiem(int beId, long tu);
    @Query("SELECT COUNT(*) FROM ket_qua_hoc WHERE beId = :beId AND baiHocId = :baiId AND thoiDiem = :td")
    int dem(int beId, int baiId, long td);

    @Query("SELECT k.* FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND b.kyNang = :ky ORDER BY k.thoiDiem DESC LIMIT 5")
    List<KetQuaHoc> gan5(int beId, String ky);

    /** 5 lần làm gần nhất của kỹ năng ở ĐÚNG cấp đang học, tính từ mốc :tu (lần đổi cấp gần nhất). */
    @Query("SELECT k.* FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND b.kyNang = :ky AND b.capDo = :cap AND k.thoiDiem > :tu " +
            "ORDER BY k.thoiDiem DESC LIMIT 5")
    List<KetQuaHoc> gan5CapDo(int beId, String ky, int cap, long tu);

    // Dùng cho Nhiệm vụ hàng ngày (và huy hiệu ở GĐ 7)
    @Query("SELECT COUNT(*) FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND b.kyNang = :ky AND k.thoiDiem >= :tu")
    int soBaiTu(int beId, String ky, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_hoc WHERE beId = :beId AND thoiDiem >= :tu")
    int saoTu(int beId, long tu);

    @Query("SELECT COALESCE(SUM(soSao), 0) FROM ket_qua_hoc WHERE beId = :beId")
    int tongSaoNhanh(int beId);
    @Query("SELECT COUNT(DISTINCT k.baiHocId) FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND b.kyNang = :ky")
    int soBaiDaHoc(int beId, String ky);

    // Số thứ tự ngày (theo giờ địa phương) mà bé có học, mới nhất trước
    @Query("SELECT DISTINCT (thoiDiem + :lech) / 86400000 AS ngay FROM ket_qua_hoc " +
            "WHERE beId = :beId ORDER BY ngay DESC")
    List<Long> cacNgayHoc(int beId, long lech);
    @Query("SELECT COUNT(DISTINCT baiHocId) FROM ket_qua_hoc WHERE beId = :beId")
    int soBaiKhacNhau(int beId);
    @Query("SELECT DISTINCT baiHocId FROM ket_qua_hoc WHERE beId = :beId")
    List<Integer> idDaHoc(int beId);          // luồng nền: các bài bé đã làm xong ít nhất một lần

    @Query("SELECT COALESCE(SUM(thoiGianGiay), 0) FROM ket_qua_hoc WHERE beId = :beId AND thoiDiem >= :tu")
    int giayTu(int beId, long tu);
    class ThongKeKyNang {
        public String kyNang;
        public int soBai;
        public double diemTB, saiTB, giayTB;
    }

    @Query("SELECT b.kyNang AS kyNang, COUNT(DISTINCT k.baiHocId) AS soBai, " +
            "AVG(k.diem) AS diemTB, AVG(k.soLanSai) AS saiTB, AVG(k.thoiGianGiay) AS giayTB " +
            "FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND k.thoiDiem >= :tu GROUP BY b.kyNang")
    List<ThongKeKyNang> thongKeTu(int beId, long tu);

    @Query("SELECT b.tieuDe FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId AND k.thoiDiem >= :tu GROUP BY b.id " +
            "HAVING SUM(k.soLanSai) > 0 ORDER BY SUM(k.soLanSai) DESC LIMIT 3")
    List<String> baiHaySaiTu(int beId, long tu);

    @Query("SELECT COUNT(*) FROM ket_qua_hoc WHERE beId = :beId AND thoiDiem >= :tu")
    int soLuotTu(int beId, long tu);

    // Dành cho mini game: bé đã làm bài nào, và kỹ năng bé vừa học gần nhất
    @Query("SELECT DISTINCT b.ma FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId WHERE k.beId = :beId")
    List<String> maDaHoc(int beId);

    @Query("SELECT b.kyNang FROM ket_qua_hoc k JOIN bai_hoc b ON b.id = k.baiHocId " +
            "WHERE k.beId = :beId ORDER BY k.thoiDiem DESC LIMIT 1")
    String kyNangGanNhat(int beId);
}
