package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.TienDoBai;

public final class Sm2 {
    private Sm2() {}

    /** Cập nhật hồ sơ ghi nhớ sau một lần làm bài. */
    public static TienDoBai capNhat(TienDoBai t, int soLanSai, int tongLuot) {
        int q = soLanSai == 0 ? 5 : (soLanSai == 1 ? 4 : (soLanSai == 2 ? 3 : 2));

        if (q < 3) {                                    // làm chưa tốt: ôn lại ngay
            t.streak = 0;
            t.khoangCach = 1;
        } else {
            t.streak++;
            if (t.streak == 1)      t.khoangCach = 1;
            else if (t.streak == 2) t.khoangCach = 3;
            else                    t.khoangCach = 5;     // đúng 3 lần liên tiếp = "thành thạo": chỉ ôn lại mỗi 5 lượt chơi
        }
        // công thức SM-2 gốc cho hệ số dễ
        t.ef = Math.max(1.3f, t.ef + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f)));
        t.lanCuoi = tongLuot;
        return t;
    }
}
