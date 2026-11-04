package com.datn.smartkid.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Kết quả một lượt chơi mini game (không gắn với bài học nào). */
@Entity(tableName = "ket_qua_game",
        foreignKeys = @ForeignKey(entity = HoSoBe.class, parentColumns = "id",
                childColumns = "beId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("beId")})
public class KetQuaGame {
    @PrimaryKey(autoGenerate = true) public int id;
    public int beId;
    public String loaiGame;      // BONG, GHEP_HINH, LAT_THE, DUA, VE, QUEST
    public int diem;
    public int soSao;
    public int thoiGianGiay;
    public long thoiDiem;
}