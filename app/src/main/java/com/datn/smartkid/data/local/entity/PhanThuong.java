package com.datn.smartkid.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "phan_thuong")
public class PhanThuong {
    @PrimaryKey(autoGenerate = true) public int id;
    public String ten;
    public String moTa;
    public String loaiDieuKien;   // TONG_SAO, SO_BAI, COMBO
    public int giaTriDieuKien;
    public String icon;           // emoji
}