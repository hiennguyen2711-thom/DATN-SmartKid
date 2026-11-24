package com.datn.smartkid.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Một bài học. Nội dung bài được sinh từ assets/noi_dung.json (xem ContentImporter).
 * "ma" là mã cố định, duy nhất của bài: nhờ nó mà khi nội dung cập nhật,
 * tiến độ học của bé (KetQuaHoc) vẫn còn nguyên.
 */
@Entity(tableName = "bai_hoc", indices = {@Index(value = "ma", unique = true)})
public class BaiHoc {
    @PrimaryKey(autoGenerate = true) public int id;
    @NonNull public String ma = "";
    public String kyNang;     // CHU / SO / MAU / HINH
    public String chuDe;      // nhóm bài, dùng để lọc trong danh sách
    public String loaiBai;    // TRAC_NGHIEM, TO_CHU, TO_NET, KEO_THA, PHAN_LOAI, MAU_CHON, TO_MAU, TANGRAM, DEM, CONG, TRU
    public String tieuDe;
    public String cauHoi;     // chữ hiển thị trên màn hình
    public String doc;        // câu để TTS đọc (rỗng = đọc cauHoi)
    public String hinh;       // emoji, hoặc "shape:MA:#HEX" để vẽ hình
    public int capDo;         // 1..3
    public int thuTu;         // thứ tự trong kỹ năng
    public String dapAn;
    public String luaChon;    // các lựa chọn, ngăn cách bằng dấu phẩy

    public String docLen() {
        return (doc == null || doc.isEmpty()) ? cauHoi : doc;
    }
}
