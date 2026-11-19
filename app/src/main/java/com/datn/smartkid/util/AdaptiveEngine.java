package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.KetQuaHoc;

import java.util.List;

/**
 * Điều chỉnh độ khó thích nghi theo luật (kế hoạch mục 2.2): xét 5 lần làm gần nhất của bé trong một kỹ năng.
 * Tỉ lệ đúng >= 80% -> tăng cấp; <= 40% -> giảm cấp; còn lại giữ nguyên.
 * "Đúng" = làm xong bài mà không sai lần nào.
 */
public final class AdaptiveEngine {
    private AdaptiveEngine() {}
    public static final int GIAM = -1, GIU = 0, TANG = 1;
    public static final int SO_LAN_XET = 5;

    public static int deXuat(List<KetQuaHoc> gan) {
        if (gan == null || gan.size() < SO_LAN_XET) return GIU;     // chưa đủ 5 lần: chưa kết luận
        int dungNgay = 0;
        for (KetQuaHoc k : gan) if (k.soLanSai == 0) dungNgay++;
        float ty = dungNgay / (float) gan.size();
        if (ty >= 0.8f) return TANG;
        if (ty <= 0.4f) return GIAM;
        return GIU;
    }
}
