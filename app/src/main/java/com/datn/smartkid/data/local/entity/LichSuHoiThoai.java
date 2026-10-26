package com.datn.smartkid.data.local.entity;


import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "lich_su_hoi_thoai",
        foreignKeys = @ForeignKey(entity = HoSoBe.class, parentColumns = "id",
                childColumns = "beId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("beId")})
public class LichSuHoiThoai {
    @PrimaryKey(autoGenerate = true) public int id;
    public int beId;
    public String vaiTro;    // "BE" hoặc "AI"
    public String noiDung;
    public boolean biLoc;    // cờ kiểm duyệt nội dung
    public long thoiDiem;
}