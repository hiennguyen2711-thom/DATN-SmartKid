package com.datn.smartkid.util;

import com.datn.smartkid.data.sync.SyncManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PinManager {
    private static final int TOI_DA_SAI = 5;
    private static final long KHOA_MS = 30_000;       // khóa 30 giây
    private final SharedPreferences sp;
    private final Context app;

    public PinManager(Context c) {
        app = c.getApplicationContext();
        sp = c.getApplicationContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
    }

    public boolean daCoPin() { return sp.getString("pin_hash", null) != null; }

    public void datPin(String pin) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String s = Base64.encodeToString(salt, Base64.NO_WRAP);
        sp.edit().putString("pin_salt", s).putString("pin_hash", bam(s, pin))
                .putInt("pin_sai", 0).remove("pin_khoa_den")
                .putLong(SyncManager.K_CAI_DAT, System.currentTimeMillis()).apply();
        SyncManager.lenLich(app);                   // mã PIN mới cũng được đồng bộ
    }

    public void xoaPin() {
        sp.edit().remove("pin_hash").remove("pin_salt").putInt("pin_sai", 0)
                .remove("pin_khoa_den").apply();
    }

    /** Còn bao nhiêu mili-giây bị khóa (0 nếu không bị khóa). */
    public long conKhoa() {
        return Math.max(0, sp.getLong("pin_khoa_den", 0) - System.currentTimeMillis());
    }

    public int soLanConLai() { return TOI_DA_SAI - sp.getInt("pin_sai", 0); }

    /** true nếu đúng PIN. Sai đủ 5 lần thì khóa 30 giây (còn khóa khi thoát và mở lại app). */
    public boolean kiemTra(String pin) {
        if (conKhoa() > 0) return false;
        String salt = sp.getString("pin_salt", "");
        if (bam(salt, pin).equals(sp.getString("pin_hash", ""))) {
            sp.edit().putInt("pin_sai", 0).apply();
            return true;
        }
        int sai = sp.getInt("pin_sai", 0) + 1;
        SharedPreferences.Editor e = sp.edit();
        if (sai >= TOI_DA_SAI) {
            e.putInt("pin_sai", 0).putLong("pin_khoa_den", System.currentTimeMillis() + KHOA_MS);
        } else {
            e.putInt("pin_sai", sai);
        }
        e.apply();
        return false;
    }

    private static String bam(String salt, String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((salt + pin).getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(h, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);       // SHA-256 luôn có trên Android
        }
    }
}