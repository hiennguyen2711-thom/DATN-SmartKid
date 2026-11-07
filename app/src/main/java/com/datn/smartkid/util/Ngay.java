package com.datn.smartkid.util;

import java.util.Calendar;

public final class Ngay {
    private Ngay() {}

    /** Mili-giây của 0 giờ hôm nay (giờ địa phương). */
    public static long dauNgay() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** 0 giờ của ngày cách đây (soNgay - 1) ngày: soNgay = 7 là 7 ngày gần nhất tính cả hôm nay. */
    public static long dauNgayLui(int soNgay) {
        return dauNgay() - (soNgay - 1) * 24L * 60 * 60 * 1000;
    }
}