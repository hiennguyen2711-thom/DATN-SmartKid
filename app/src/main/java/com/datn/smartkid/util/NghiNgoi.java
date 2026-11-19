package com.datn.smartkid.util;

/**
 * Micro-learning (kế hoạch mục 3): mỗi bài 2-3 phút, sau 5-7 bài hệ thống nhắc bé nghỉ.
 * Đếm số bài hoàn thành trong một phiên chơi; nghỉ quá 10 phút thì tính lại từ đầu.
 */
public final class NghiNgoi {
    private NghiNgoi() {}

    public static final int SAU_BAO_NHIEU_BAI = 6;
    private static final long NGAT_QUANG_MS = 10 * 60 * 1000L;

    private static int soBai = 0;
    private static long lanCuoi = 0;

    /** Gọi mỗi khi bé xong một bài. true = đã đến lúc nhắc bé nghỉ (và đếm lại từ 0). */
    public static synchronized boolean ghiNhanBai() {
        long now = System.currentTimeMillis();
        if (now - lanCuoi > NGAT_QUANG_MS) soBai = 0;
        lanCuoi = now;
        soBai++;
        if (soBai >= SAU_BAO_NHIEU_BAI) {
            soBai = 0;
            return true;
        }
        return false;
    }
}
