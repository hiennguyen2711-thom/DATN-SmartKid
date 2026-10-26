package com.datn.smartkid.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "bao_cao_ai",
        foreignKeys = @ForeignKey(entity = HoSoBe.class, parentColumns = "id",
                childColumns = "beId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("beId")})
public class BaoCaoAI {
    @PrimaryKey(autoGenerate = true) public int id;
    public int beId;
    public String noiDung;   // văn bản báo cáo AI sinh ra
    public long ngayTao;
}
