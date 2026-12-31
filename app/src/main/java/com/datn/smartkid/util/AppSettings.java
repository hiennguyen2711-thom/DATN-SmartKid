package com.datn.smartkid.util;

import com.datn.smartkid.data.sync.SyncManager;
import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AppSettings {
    private final SharedPreferences sp;
    private final Context app;

    public AppSettings(Context c) {
        app = c.getApplicationContext();
        sp = c.getApplicationContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
    }

    /** Lưu cài đặt có đồng bộ: đánh dấu thời điểm sửa rồi hẹn đồng bộ lên tài khoản (nếu đã đăng nhập). */
    private void sua(SharedPreferences.Editor e) {
        e.putLong(SyncManager.K_CAI_DAT, System.currentTimeMillis()).apply();
        SyncManager.lenLich(app);
    }

    // Giới hạn thời gian mỗi ngày (phút) của TỪNG bé. 0 = không giới hạn
    public static final String K_GIOI_HAN_BE = "gioi_han_be_";
    /** Bé chưa đặt riêng thì dùng mức chung đã lưu từ bản cũ. */
    public int gioiHanPhut(int beId) {
        return sp.getInt(K_GIOI_HAN_BE + beId, sp.getInt("gioi_han_phut", 0));
    }
    public void setGioiHanPhut(int beId, int p) { sp.edit().putInt(K_GIOI_HAN_BE + beId, p).apply(); }

    // Các công tắc tính năng
    public boolean aiBaoCao() { return sp.getBoolean("ai_bao_cao", true); }
    public void setAiBaoCao(boolean v) { sua(sp.edit().putBoolean("ai_bao_cao", v)); }
    public boolean troLy() { return sp.getBoolean("tro_ly", false); }   // mặc định TẮT
    public void setTroLy(boolean v) { sua(sp.edit().putBoolean("tro_ly", v)); }
    public boolean amThanh() { return sp.getBoolean("am_thanh", true); }
    public void setAmThanh(boolean v) { sua(sp.edit().putBoolean("am_thanh", v)); }

    // Giọng đọc: tốc độ nói (0.7 chậm, 0.85 vừa, 1.0 nhanh) và tên giọng đã chọn ("" = tự chọn giọng tốt nhất)
    public float tocDoDoc() { return sp.getFloat("tts_toc_do", 0.85f); }
    public void setTocDoDoc(float v) { sua(sp.edit().putFloat("tts_toc_do", v)); }
    public String giongDoc() { return sp.getString("tts_giong", ""); }
    public void setGiongDoc(String ten) { sp.edit().putString("tts_giong", ten).apply(); }

    // Thời gian đã dùng hôm nay của từng bé: khóa có dạng dung_(id bé)_(yyyyMMdd)
    private String khoaDung(int beId) {
        return "dung_" + beId + "_" + new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }
    public int giayDaDung(int beId) { return sp.getInt(khoaDung(beId), 0); }
    public void congGiay(int beId, int giay) {
        sp.edit().putInt(khoaDung(beId), giayDaDung(beId) + giay).apply();
    }
    public boolean daHetGio(int beId) {
        int p = gioiHanPhut(beId);
        return p > 0 && giayDaDung(beId) >= p * 60;
    }
}