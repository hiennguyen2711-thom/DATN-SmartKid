package com.datn.smartkid.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName = "bai_hoc")
public class BaiHoc {
    @PrimaryKey(autoGenerate = true) public int id;
    public String kyNang;    // CHU / SO / MAU / HINH
    public String loaiBai;   // TRAC_NGHIEM, TO_CHU, KEO_THA, DEM, ...
    public String tieuDe;    // "Chữ A – Ấm áp"
    public String cauHoi;    // câu TTS sẽ đọc: "Chạm vào chữ A"
    public int capDo;        // 1..3
    public String dapAn;     // đáp án đúng
    public String luaChon;   // các lựa chọn, ngăn cách bằng dấu phẩy: "A,B,C,D"
}