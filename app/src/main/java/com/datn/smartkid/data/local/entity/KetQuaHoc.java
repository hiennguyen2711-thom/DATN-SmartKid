package com.datn.smartkid.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
@Entity(tableName = "ket_qua_hoc",
        foreignKeys = {
                @ForeignKey(entity = HoSoBe.class, parentColumns = "id",
                        childColumns = "beId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = BaiHoc.class, parentColumns = "id",
                        childColumns = "baiHocId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index("beId"), @Index("baiHocId")})
public class KetQuaHoc {
    @PrimaryKey(autoGenerate = true) public int id;
    public int beId;
    public int baiHocId;
    public int diem;
    public int soSao;
    public int thoiGianGiay;
    public int soLanSai;
    public long thoiDiem;    // System.currentTimeMillis()
}
