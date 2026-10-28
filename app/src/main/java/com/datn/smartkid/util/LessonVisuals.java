package com.datn.smartkid.util;

import com.datn.smartkid.data.local.entity.BaiHoc;

public final class LessonVisuals {
    private LessonVisuals() {}

    /** Dòng hình lớn phía trên câu hỏi. */
    public static String hinh(BaiHoc b) {
        return "";     // giai đoạn 4 sẽ thêm: đếm, cộng
    }

    /** Chữ hiển thị cho một lựa chọn (mã -> nhãn). */
    public static String nhan(String code) {
        return code;
    }
}