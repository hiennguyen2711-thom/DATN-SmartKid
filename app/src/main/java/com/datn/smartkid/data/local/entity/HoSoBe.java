package com.datn.smartkid.data.local.entity;

import java.util.UUID;
import androidx.room.ColumnInfo;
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
    // Mã định danh dùng chung giữa các máy khi đồng bộ (id tự tăng thì mỗi máy một khác)
    @NonNull @ColumnInfo(defaultValue = "") public String uid = UUID.randomUUID().toString();
    @ColumnInfo(defaultValue = "0") public long capNhat = System.currentTimeMillis();   // lần sửa gần nhất
}