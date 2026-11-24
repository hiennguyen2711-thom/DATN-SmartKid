package com.datn.smartkid.util;

import java.util.Random;

/**
 * Luật của Cuộc đua con vật (kế hoạch mục "Quiz Race"), tách khỏi giao diện để dễ kiểm thử.
 *
 * - 4 con vật: số 0 là của bé, số 1-3 do máy điều khiển.
 * - Mỗi câu hỏi là một "lượt": bé trả lời trước, rồi ba bạn máy mới chạy.
 *   Bé đúng thì tiến 1 bước, đúng 3 câu liên tiếp thì lượt thứ ba tiến 2 bước; sai thì đứng yên (không bị lùi, không bị phạt).
 * - Ai chạm vạch đích (dich bước) trước thì thắng; cuộc đua kết thúc ngay lúc đó.
 * - Ba bạn máy chạy theo xác suất, đã cân bằng theo độ chính xác gần đây của bé (cân bằng động):
 *   bé giỏi thì các bạn chạy nhanh hơn để còn hồi hộp, bé đang trượt thì các bạn chậm lại, nhưng
 *   bé trả lời đúng phần lớn câu hỏi thì luôn có cơ hội thắng cao.
 */
public final class RaceEngine {
    public static final int SO_THU = 4;
    private static final int CUA_SO_GAN = 4;     // xét 4 câu gần nhất trong ván

    /** Số bước tới đích theo cấp: bé nhỏ chơi ván ngắn hơn (kế hoạch: 2-3 phút/ván). */
    public static int dichTheoCap(int cap) {
        if (cap <= 1) return 8;
        return cap == 2 ? 10 : 12;
    }

    /** Kết quả của một lượt để giao diện chạy hoạt ảnh. */
    public static final class Luot {
        public int tienBe;                                 // 0, 1 hoặc 2 bước
        public final int[] tien = new int[SO_THU];         // số bước mỗi bạn máy vừa tiến (0 hoặc 1)
        public boolean xong;                               // đã có con vật về đích
    }

    private final Random rd;
    public final int dich;
    public final int toiDaCau;                  // chốt chặn: ván không dài quá gấp đôi quãng đường (bé nhỏ dễ mất tập trung)
    public final int[] buoc = new int[SO_THU];
    public int soCau = 0, dung = 0;

    private final float[] heSo = {0f, 1.00f, 0.90f, 0.80f};     // ba bạn có tốc độ khác nhau
    private final float chinhXacNen;
    private final boolean[] gan = new boolean[CUA_SO_GAN];
    private int soGan = 0;
    private int chuoi = 0;

    /**
     * @param cap          cấp độ hiện tại của bé (quyết định độ dài ván)
     * @param chinhXacNen  tỉ lệ làm đúng ngay lần đầu ở các bài gần đây của bé (0..1), mặc định ~0,7
     */
    public RaceEngine(int cap, float chinhXacNen, Random rd) {
        this.dich = dichTheoCap(cap);
        this.toiDaCau = dich * 2;
        this.chinhXacNen = Math.max(0f, Math.min(1f, chinhXacNen));
        this.rd = rd;
    }

    /** Độ chính xác đang ước lượng: pha giữa lịch sử học và các câu vừa trả lời trong ván. */
    public float chinhXac() {
        int dungGan = 0;
        for (int i = 0; i < soGan; i++) if (gan[i]) dungGan++;
        return (chinhXacNen * 2 + dungGan) / (2f + soGan);
    }

    private float tocDoNen() {
        float v = 0.34f + 0.52f * chinhXac();
        return Math.max(0.5f, Math.min(0.8f, v));
    }

    private float canBang() {
        int max = 0;
        for (int i = 1; i < SO_THU; i++) max = Math.max(max, buoc[i]);
        int dan = max - buoc[0];                   // > 0: có bạn đang dẫn trước bé
        if (dan >= 3) return 0.5f;                 // bé bị bỏ xa: các bạn chậm lại để bé còn đuổi kịp
        if (dan == 2) return 0.75f;
        if (dan <= -3) return 1.15f;               // bé dẫn xa: các bạn hăng lên cho hồi hộp
        return 1f;
    }

    /** Bé trả lời một câu, rồi ba bạn máy chạy. */
    public Luot tra(boolean dungCau) {
        Luot l = new Luot();
        soCau++;
        gan[(soCau - 1) % CUA_SO_GAN] = dungCau;
        soGan = Math.min(CUA_SO_GAN, soGan + 1);

        if (dungCau) {
            dung++;
            chuoi++;
            l.tienBe = (chuoi % 3 == 0) ? 2 : 1;
        } else {
            chuoi = 0;
        }
        buoc[0] = Math.min(dich, buoc[0] + l.tienBe);
        boolean beVe = buoc[0] >= dich;

        float p0 = tocDoNen() * canBang();
        for (int i = 1; i < SO_THU; i++) {
            float p = Math.min(0.92f, p0 * heSo[i]);
            if (rd.nextFloat() < p) {
                int moi = buoc[i] + 1;
                if (beVe) moi = Math.min(moi, dich - 1);      // bé đã về đích trước thì không ai về cùng lượt
                moi = Math.min(moi, dich);
                l.tien[i] = moi - buoc[i];
                buoc[i] = moi;
            }
        }
        l.xong = xong();
        return l;
    }

    public boolean xong() {
        if (soCau >= toiDaCau) return true;
        for (int i = 0; i < SO_THU; i++) if (buoc[i] >= dich) return true;
        return false;
    }

    /** Hạng của bé: 1 + số bạn đi xa hơn bé (bằng nhau thì bé được xếp trước). */
    public int hangCuaBe() {
        int h = 1;
        for (int i = 1; i < SO_THU; i++) if (buoc[i] > buoc[0]) h++;
        return h;
    }

    /** Sao tham gia 1; về nhất được thưởng thêm 2 sao. */
    public int sao() { return hangCuaBe() == 1 ? 3 : 1; }

    public int diem() { return Math.min(100, dung * 10 + (hangCuaBe() == 1 ? 20 : 0)); }
}
