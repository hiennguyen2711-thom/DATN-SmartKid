package com.datn.smartkid.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class TtsManager implements TextToSpeech.OnInitListener {
    private final TextToSpeech tts;
    private boolean ready = false;
    private String pending;          // câu cần đọc khi engine chưa khởi động xong

    public TtsManager(Context c) {
        tts = new TextToSpeech(c.getApplicationContext(), this);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) return;
        int r = tts.setLanguage(new Locale("vi", "VN"));
        ready = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED;
        tts.setSpeechRate(0.85f);    // chậm hơn một chút cho bé
        tts.setPitch(1.15f);
        if (ready && pending != null) { speak(pending); pending = null; }
    }

    public void speak(String text) {
        if (text == null || text.isEmpty()) return;
        if (!ready) { pending = text; return; }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sk");
    }

    public void shutdown() { tts.stop(); tts.shutdown(); }
}