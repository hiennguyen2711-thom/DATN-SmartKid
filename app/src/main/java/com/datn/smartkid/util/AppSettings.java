package com.datn.smartkid.util;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AppSettings {
    private final SharedPreferences sp;

    public AppSettings(Context c) {
        sp = c.getApplicationContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
    }

    // Giới hạn thời gian mỗi ngày (phút). 0 = không giới hạn
    public int gioiHanPhut() { return sp.getInt("gioi_han_phut", 0); }
    public void setGioiHanPhut(int p) { sp.edit().putInt("gioi_han_phut", p).apply(); }

    // Các công tắc tính năng
    public boolean aiBaoCao() { return sp.getBoolean("ai_bao_cao", true); }
    public void setAiBaoCao(boolean v) { sp.edit().putBoolean("ai_bao_cao", v).apply(); }
    public boolean troLy() { return sp.getBoolean("tro_ly", false); }   // mặc định TẮT
    public void setTroLy(boolean v) { sp.edit().putBoolean("tro_ly", v).apply(); }
    public boolean amThanh() { return sp.getBoolean("am_thanh", true); }
    public void setAmThanh(boolean v) { sp.edit().putBoolean("am_thanh", v).apply(); }

    // Giọng đọc: tốc độ nói (0.7 chậm, 0.85 vừa, 1.0 nhanh) và tên giọng đã chọn ("" = tự chọn giọng tốt nhất)
    public float tocDoDoc() { return sp.getFloat("tts_toc_do", 0.85f); }
    public void setTocDoDoc(float v) { sp.edit().putFloat("tts_toc_do", v).apply(); }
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
        int p = gioiHanPhut();
        return p > 0 && giayDaDung(beId) >= p * 60;
    }
}