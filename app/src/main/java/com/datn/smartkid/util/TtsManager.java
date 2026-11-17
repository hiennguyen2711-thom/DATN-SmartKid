package com.datn.smartkid.util;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TtsManager implements TextToSpeech.OnInitListener {
    /** Câu nghe thử giọng ở màn Cài đặt. */
    public static final String MAU = "Chào bé, mình cùng học nhé!";

    private final TextToSpeech tts;
    private final AppSettings st;
    private boolean ready = false;
    private boolean daKhoiDong = false;
    private String pending;          // câu cần đọc khi engine chưa khởi động xong
    private Runnable khiSan;         // việc cần làm khi engine khởi động xong (thành công hay không)

    public TtsManager(Context c) {
        st = new AppSettings(c);
        tts = new TextToSpeech(c.getApplicationContext(), this);
    }

    @Override
    public void onInit(int status) {
        daKhoiDong = true;
        try {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("vi", "VN"));
                ready = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED;
                apDung();
                if (ready && pending != null) { speak(pending); pending = null; }
            }
        } catch (Exception e) {
            ready = false;                       // engine lỗi: bỏ qua, không làm app thoát
        }
        if (khiSan != null) {
            Runnable r = khiSan;
            khiSan = null;
            try { r.run(); } catch (Exception ignored) { }
        }
    }

    /** Áp dụng lại tốc độ, độ cao và giọng theo cài đặt hiện tại của phụ huynh. */
    public void apDung() {
        if (!ready) return;
        try {
            tts.setSpeechRate(st.tocDoDoc());
            tts.setPitch(1.15f);                 // cao hơn một chút cho gần gũi với bé
            List<Voice> ds = giongVi();
            Voice chon = null;
            String ten = st.giongDoc();
            for (Voice v : ds) if (v.getName().equals(ten)) { chon = v; break; }
            if (chon == null && !ds.isEmpty()) chon = ds.get(0);   // chưa chọn: lấy giọng đứng đầu danh sách
            if (chon != null) tts.setVoice(chon);
        } catch (Exception ignored) { }          // máy không hỗ trợ chọn giọng: giữ giọng mặc định
    }

    /**
     * Các giọng tiếng Việt đã cài trên máy. Giọng chạy offline xếp trước giọng cần mạng
     * (để bé học không cần Internet), trong cùng nhóm thì chất lượng cao xếp trước.
     */
    public List<Voice> giongVi() {
        List<Voice> out = new ArrayList<>();
        if (!ready) return out;
        Set<Voice> tatCa;
        try { tatCa = tts.getVoices(); } catch (Exception e) { return out; }
        if (tatCa == null) return out;
        for (Voice v : tatCa) {
            if (v == null || v.getLocale() == null || v.getName() == null) continue;
            if (!"vi".equals(v.getLocale().getLanguage())) continue;
            if (v.getFeatures() != null
                    && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
            out.add(v);
        }
        Collections.sort(out, (a, b) -> {
            int m = Boolean.compare(a.isNetworkConnectionRequired(), b.isNetworkConnectionRequired());
            if (m != 0) return m;
            int q = Integer.compare(b.getQuality(), a.getQuality());
            return q != 0 ? q : a.getName().compareTo(b.getName());
        });
        return out;
    }

    /** Chạy r khi engine đã khởi động xong (chạy ngay nếu đã xong). Kiểm tra giongVi() để biết có giọng hay không. */
    public void khiSanSang(Runnable r) {
        if (daKhoiDong) r.run(); else khiSan = r;
    }

    public void speak(String text) {
        if (text == null || text.isEmpty()) return;
        if (!ready) { pending = text; return; }
        try { tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sk"); } catch (Exception ignored) { }
    }

    public void shutdown() {
        try { tts.stop(); tts.shutdown(); } catch (Exception ignored) { }
    }
}
