package com.datn.smartkid.util;

import android.media.AudioManager;
import android.media.ToneGenerator;

/** Tiếng bíp báo đúng / sai. Không cần file âm thanh. */
public final class Sfx {
    private Sfx() {}
    private static ToneGenerator tg;
    private static boolean bat = true;
    public static void setBat(boolean b) { bat = b; }

    private static ToneGenerator tg() {
        if (tg == null) {
            try { tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 70); }
            catch (RuntimeException ignored) { }       // một số máy không tạo được: bỏ qua, không làm app sập
        }
        return tg;
    }

    public static void dung() {
        if (!bat) return;
        ToneGenerator t = tg();
        if (t != null) t.startTone(ToneGenerator.TONE_PROP_ACK, 120);
    }

    public static void sai() {
        if (!bat) return;
        ToneGenerator t = tg();
        if (t != null) t.startTone(ToneGenerator.TONE_PROP_NACK, 150);
    }

    public static void giaiPhong() {
        if (tg != null) { tg.release(); tg = null; }
    }
}