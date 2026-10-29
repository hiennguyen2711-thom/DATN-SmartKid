package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.KetQuaHoc;

import java.util.List;

public final class AdaptiveEngine {
    private AdaptiveEngine() {}
    public static final int GIAM = -1, GIU = 0, TANG = 1;

    public static int deXuat(List<KetQuaHoc> gan) {
        if (gan == null || gan.size() < 3) return GIU;          // chưa đủ dữ liệu
        int dungNgay = 0;
        for (KetQuaHoc k : gan) if (k.soLanSai == 0) dungNgay++;
        float ty = dungNgay / (float) gan.size();
        if (ty >= 0.8f) return TANG;
        if (ty <= 0.4f) return GIAM;
        return GIU;
    }
}