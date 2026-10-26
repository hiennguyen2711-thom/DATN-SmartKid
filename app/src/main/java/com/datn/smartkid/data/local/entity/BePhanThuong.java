package com.datn.smartkid.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "be_phan_thuong",
        primaryKeys = {"beId", "phanThuongId"},      // khóa chính kép = 1 bé chỉ nhận 1 lần
        foreignKeys = {
                @ForeignKey(entity = HoSoBe.class, parentColumns = "id",
                        childColumns = "beId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = PhanThuong.class, parentColumns = "id",
                        childColumns = "phanThuongId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index("phanThuongId")})
public class BePhanThuong {
    public int beId;
    public int phanThuongId;
    public long ngayDat;
}