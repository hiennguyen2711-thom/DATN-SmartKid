package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.KetQuaHoc;

import java.util.List;

/**
 * Luật gợi ý theo 5 lần làm gần nhất của bé trong một kỹ năng (chỉ để GỢI Ý ôn tập/thử sức,
 * KHÔNG còn tự mở hay khóa cấp: cấp mở theo tuổi hoặc khi bé học xong cấp trước).
 * Tỉ lệ đúng >= 80% -> TANG; <= 40% -> GIAM; còn lại GIU. "Đúng" = làm xong bài mà không sai lần nào.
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
