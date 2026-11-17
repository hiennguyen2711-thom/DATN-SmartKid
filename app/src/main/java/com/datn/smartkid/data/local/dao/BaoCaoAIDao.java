package com.datn.smartkid.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.datn.smartkid.data.local.entity.BaoCaoAI;

@Dao
public interface BaoCaoAIDao {
    @Insert
    long insert(BaoCaoAI b);

    @Query("SELECT * FROM bao_cao_ai WHERE beId = :beId ORDER BY ngayTao DESC LIMIT 1")
    BaoCaoAI moiNhat(int beId);
}