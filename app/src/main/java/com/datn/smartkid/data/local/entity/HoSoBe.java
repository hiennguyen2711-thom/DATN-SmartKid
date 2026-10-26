package com.datn.smartkid.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ho_so_be")
public class HoSoBe {
    @PrimaryKey(autoGenerate = true)   // id tự tăng
    public int id;
    @NonNull public String ten = "";
    public long ngaySinh;              // mili-giây, có thể để 0 nếu chưa nhập
    public int avatar;                 // chỉ số trong Constants.AVATARS
    public int capDo = 1;              // cấp độ hiện tại 1..3
}