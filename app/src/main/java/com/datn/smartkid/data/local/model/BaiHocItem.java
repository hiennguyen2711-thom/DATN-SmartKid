package com.datn.smartkid.data.local.model;

import androidx.room.Embedded;
import androidx.room.Ignore;

import com.datn.smartkid.data.local.entity.BaiHoc;

public class BaiHocItem {
    @Embedded public BaiHoc bai;     // toàn bộ cột của bài học
    public int saoTotNhat;           // lấy từ cột alias cùng tên trong câu truy vấn
    public int canOn;                // 1 = cần ôn
    public int soLanLam;             // số lần bé đã hoàn thành bài này (0 = chưa làm)
    @Ignore public boolean khoa;     // bài đang bị khóa; không nằm trong truy vấn, ViewModel tự tính
}
