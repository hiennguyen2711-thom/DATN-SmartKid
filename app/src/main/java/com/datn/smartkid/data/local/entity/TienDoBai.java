package com.datn.smartkid.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(tableName = "tien_do_bai",
        primaryKeys = {"beId", "baiHocId"},
        foreignKeys = {
                @ForeignKey(entity = HoSoBe.class, parentColumns = "id",
                        childColumns = "beId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = BaiHoc.class, parentColumns = "id",
                        childColumns = "baiHocId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index("baiHocId")})
public class TienDoBai {
    public int beId;
    public int baiHocId;
    public int streak = 0;          // số lần đạt liên tiếp
    public float ef = 2.5f;         // hệ số dễ (easiness factor)
    public int khoangCach = 1;      // sau bao nhiêu lượt chơi thì cần ôn
    public int lanCuoi = 0;         // tổng lượt chơi của bé tại lần làm bài này
}
