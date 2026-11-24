package com.datn.smartkid.data.content;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Log;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.BaiHocDao;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.content.ContentStore.Chu;
import com.datn.smartkid.data.content.ContentStore.HoiDap;
import com.datn.smartkid.data.content.ContentStore.Hinh;
import com.datn.smartkid.data.content.ContentStore.Mau;
import com.datn.smartkid.data.content.ContentStore.NetViet;
import com.datn.smartkid.data.content.ContentStore.Puzzle;
import com.datn.smartkid.data.content.ContentStore.Tranh;
import com.datn.smartkid.data.content.ContentStore.Van;
import com.datn.smartkid.data.content.ContentStore.Vat;
import com.datn.smartkid.util.Constants;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Biến assets/noi_dung.json thành toàn bộ bài học trong Room.
 * - Chạy khi app mở; chỉ nạp lại khi "version" trong JSON tăng (hoặc DB đang trống).
 * - Cập nhật theo "ma" bài: bài cũ được ghi đè nội dung, tiến độ của bé không mất.
 * - Bài không còn trong JSON sẽ bị xóa (kèm kết quả học của bài đó).
 */
public final class ContentImporter {
    private static final String KEY = "content_version";
    private static final Locale VI = new Locale("vi", "VN");

    private ContentImporter() {}

    public static void napNeuCan(Context ctx) {
        final Context app = ctx.getApplicationContext();
        AppDatabase.IO.execute(() -> {
            try {
                ContentStore cs = ContentStore.get(app);
                SharedPreferences sp = app.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
                AppDatabase db = AppDatabase.getInstance(app);
                BaiHocDao dao = db.baiHocDao();
                datLaiCapTheoTuoiMotLan(db, sp);
                if (dao.dem() > 0 && sp.getInt(KEY, 0) >= cs.version) return;

                List<BaiHoc> ds = taoTatCa(cs);
                if (ds.isEmpty()) return;

                db.runInTransaction(() -> {
                    Set<String> giuLai = new HashSet<>();
                    for (BaiHoc b : ds) {
                        giuLai.add(b.ma);
                        BaiHoc cu = dao.theoMa(b.ma);
                        if (cu == null) {
                            dao.chen(b);
                        } else {
                            b.id = cu.id;
                            dao.capNhat(b);
                        }
                    }
                    List<String> xoa = new ArrayList<>();
                    for (String m : dao.tatCaMa()) if (!giuLai.contains(m)) xoa.add(m);
                    for (int i = 0; i < xoa.size(); i += 500) {
                        dao.xoaTheoMa(xoa.subList(i, Math.min(i + 500, xoa.size())));
                    }
                });
                sp.edit().putInt(KEY, cs.version).apply();
            } catch (Exception e) {
                Log.e("SmartKid", "Lỗi nạp nội dung", e);
            }
        });
    }

    /**
     * Trước đây cấp của bé bị tự tăng/giảm theo 5 lần làm bài gần nhất. Luật mới: mở cấp theo tuổi hoặc khi học xong
     * cấp trước. Chạy MỘT lần: đưa cấp lưu trong hồ sơ về đúng theo tuổi (cấp bị tăng sớm sẽ khóa lại).
     */
    private static void datLaiCapTheoTuoiMotLan(AppDatabase db, SharedPreferences sp) {
        final String co = "cap_theo_tuoi_v1";
        if (sp.getBoolean(co, false)) return;
        for (com.datn.smartkid.data.local.entity.HoSoBe be : db.hoSoBeDao().tatCaSync()) {
            be.datCapTheoTuoi();
            be.capNhat = System.currentTimeMillis();
            db.hoSoBeDao().update(be);
        }
        sp.edit().putBoolean(co, true).apply();
    }

    // ------------------------------------------------------------------ bộ sinh bài
    private static final class Gen {
        final List<BaiHoc> ds = new ArrayList<>();
        final Map<String, Integer> dem = new HashMap<>();

        void them(String ma, String ky, String chuDe, String loai, String tieuDe, String cauHoi,
                  String doc, String hinh, int cap, String dapAn, String luaChon) {
            BaiHoc b = new BaiHoc();
            b.ma = ma; b.kyNang = ky; b.chuDe = chuDe; b.loaiBai = loai; b.tieuDe = tieuDe;
            b.cauHoi = cauHoi; b.doc = doc; b.hinh = hinh; b.capDo = cap;
            b.dapAn = dapAn; b.luaChon = luaChon;
            Integer n = dem.get(ky);
            n = (n == null) ? 1 : n + 1;
            dem.put(ky, n);
            b.thuTu = n;
            ds.add(b);
        }
    }

    private static List<BaiHoc> taoTatCa(ContentStore cs) throws Exception {
        Gen g = new Gen();
        // Mảng "Chữ và viết" = tập viết nét + chữ cái. Trong mỗi cấp, bài viết (tư thế cầm bút, tô nét)
        // sinh TRƯỚC nên có thuTu nhỏ hơn và đứng đầu danh sách: bé luyện cầm bút/nét cơ bản rồi mới sang chữ.
        taoHoiDap(g, cs, true);  // tư thế ngồi viết, cầm bút (JSON ky = NET) -> gộp vào CHU
        taoNetViet(g, cs);       // tô nét tập viết -> gộp vào CHU
        taoChuCai(g, cs);
        taoSo(g, cs);
        taoMau(g, cs);
        taoHinh(g, cs);
        taoHoiDap(g, cs, false); // từ vựng (CHU), kỹ năng sống (SONG), quy luật... viết sẵn trong JSON
        return g.ds;
    }

    private static String join(List<String> l) { return TextUtils.join(",", l); }

    /** Lựa chọn gồm đáp án + n phương án nhiễu lấy ngẫu nhiên (cố định theo seed). */
    private static List<String> chon(List<String> pool, String dung, int n, long seed) {
        List<String> p = new ArrayList<>(pool);
        p.remove(dung);
        Collections.shuffle(p, new Random(seed));
        List<String> r = new ArrayList<>(p.subList(0, Math.min(n, p.size())));
        r.add(dung);
        Collections.shuffle(r, new Random(seed + 1));
        return r;
    }

    // ---------------------------------------------------------------- chữ cái
    private static void taoChuCai(Gen g, ContentStore cs) {
        List<String> hoaAll = new ArrayList<>();
        for (Chu c : cs.chu) hoaAll.add(c.hoa);

        for (Chu c : cs.chu) {
            long seed = c.ma.hashCode();
            String tu = c.tu.toLowerCase(VI);

            g.them("CHU_NB_" + c.ma, Constants.CHU, "Nhận biết chữ", "TRAC_NGHIEM",
                    "Chữ " + c.hoa + " " + c.thuong,
                    "Chạm vào chữ " + c.hoa, "Chạm vào chữ " + c.doc, "",
                    c.capDo, c.hoa, join(chon(hoaAll, c.hoa, 3, seed)));

            g.them("CHU_HINH_" + c.ma, Constants.CHU, "Chữ và hình", "TRAC_NGHIEM",
                    "Từ " + tu,
                    "Từ “" + tu + "” bắt đầu bằng chữ gì?", "Từ " + tu + " bắt đầu bằng chữ gì?", c.hinh,
                    c.capDo, c.hoa, join(chon(hoaAll, c.hoa, 3, seed + 7)));

            g.them("CHU_TO_HOA_" + c.ma, Constants.CHU, "Tô chữ", "TO_CHU",
                    "Tô chữ " + c.hoa,
                    "Tô theo nét chữ " + c.hoa, "Tô theo nét chữ " + c.doc, "",
                    c.capDo, c.hoa, "");

            g.them("CHU_TO_THUONG_" + c.ma, Constants.CHU, "Tô chữ", "TO_CHU",
                    "Tô chữ " + c.thuong,
                    "Tô theo nét chữ " + c.thuong, "Tô theo nét chữ " + c.doc, "",
                    c.capDo, c.thuong, "");

            // Ghép từ: thẻ chữ = các chữ của từ (+ chữ gây nhiễu ở cấp 2, 3)
            String tuNfc = Normalizer.normalize(c.tu, Normalizer.Form.NFC);
            List<String> the = new ArrayList<>();
            for (char ch : tuNfc.toCharArray()) the.add(String.valueOf(ch));
            List<String> nhieu = new ArrayList<>(hoaAll);
            nhieu.removeAll(the);
            Collections.shuffle(nhieu, new Random(seed + 13));
            for (int i = 0; i < c.capDo - 1 && i < nhieu.size(); i++) the.add(nhieu.get(i));
            g.them("CHU_GHEP_" + c.ma, Constants.CHU, "Ghép từ", "KEO_THA",
                    "Ghép từ " + c.tu,
                    c.hinh + " Ghép thành từ " + c.tu, "Ghép thành từ " + tu, c.hinh,
                    c.capDo, tuNfc, join(the));
        }

        // ---- 4-5 tuổi: ghép vần đơn giản (thẻ chữ thường: phụ âm + vần + chữ gây nhiễu)
        List<String> thuongAll = new ArrayList<>();
        for (Chu c : cs.chu) thuongAll.add(Normalizer.normalize(c.thuong, Normalizer.Form.NFC));
        for (Van v : cs.van) {
            String t = Normalizer.normalize(v.tieng, Normalizer.Form.NFC);
            long seed = v.ma.hashCode();
            List<String> the = new ArrayList<>();
            for (char ch : t.toCharArray()) the.add(String.valueOf(ch));
            List<String> nhieu = new ArrayList<>(thuongAll);
            nhieu.removeAll(the);
            Collections.shuffle(nhieu, new Random(seed + 3));
            for (int i = 0; i < 2 && i < nhieu.size(); i++) the.add(nhieu.get(i));
            g.them("CHU_VAN_" + v.ma, Constants.CHU, "Ghép vần", "KEO_THA",
                    "Ghép vần " + t,
                    v.hinh + " Ghép thành tiếng " + t, "Ghép các chữ thành tiếng " + t, v.hinh,
                    v.capDo, t, join(the));
        }

        // ---- 5-6 tuổi: củng cố thứ tự bảng chữ cái và tập đọc từ
        for (int i = 0; i + 1 < cs.chu.size(); i += 2) {
            Chu c = cs.chu.get(i), sau = cs.chu.get(i + 1);
            g.them("CHU_SAU_" + c.ma, Constants.CHU, "Thứ tự bảng chữ cái", "TRAC_NGHIEM",
                    "Sau chữ " + c.hoa, "Chữ nào đứng ngay sau chữ " + c.hoa + "?",
                    "Chữ nào đứng ngay sau chữ " + c.doc + "?", "",
                    3, sau.hoa, join(chon(hoaAll, sau.hoa, 3, c.ma.hashCode() + 21)));
        }
        List<String> hinhAll = new ArrayList<>();
        for (Chu c : cs.chu) hinhAll.add(c.hinh);
        for (Chu c : cs.chu) {
            g.them("CHU_DOC_" + c.ma, Constants.CHU, "Tập đọc", "TRAC_NGHIEM",
                    "Đọc từ " + c.tu.toLowerCase(VI), "Bé đọc từ rồi chọn hình đúng",
                    "Bé hãy đọc từ " + c.tu.toLowerCase(VI) + " rồi chọn hình đúng", c.tu,
                    3, c.hinh, join(chon(hinhAll, c.hinh, 3, c.ma.hashCode() + 31)));
        }
    }

    // ------------------------------------------------------------------- số
    // Phạm vi 0..10 (đúng kế hoạch: "đếm số và phép tính đơn giản trong phạm vi 10").
    // Cấp 1 (Dễ): số 0-5 · Cấp 2 (Vừa): 6-8 · Cấp 3 (Khó): 9-10 và các bài so sánh sát nhau.
    private static int capSo(int n) { return n <= 5 ? 1 : (n <= 8 ? 2 : 3); }

    /** Đáp án + các số gần đáp án làm phương án nhiễu. */
    private static List<String> gan(int dung, int min, int max) {
        int[] ung = {-1, 1, -2, 2, 3, -3, 4};
        List<String> r = new ArrayList<>();
        r.add(String.valueOf(dung));
        for (int d : ung) {
            int v = dung + d;
            if (v >= min && v <= max && r.size() < 4) r.add(String.valueOf(v));
        }
        for (int v = min; v <= max && r.size() < 4; v++) {
            if (!r.contains(String.valueOf(v))) r.add(String.valueOf(v));
        }
        return r;
    }

    private static String lap(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(s);
        return sb.toString();
    }

    private static void taoSo(Gen g, ContentStore cs) throws Exception {
        int max = cs.soToiDa;

        // Xen kẽ theo từng số: nhận biết (học mới) -> đếm -> tô số (luyện tập) -> số liền sau
        for (int n = 0; n <= max; n++) {
            g.them("SO_NB_" + n, Constants.SO, "Nhận biết số", "TRAC_NGHIEM",
                    "Số " + n, "Chạm vào số " + n, "Chạm vào số " + n, "",
                    capSo(n), String.valueOf(n), join(gan(n, 0, max)));
            if (n >= 1) {
                String vat = cs.soVat.get(n % cs.soVat.size());
                g.them("SO_DEM_" + n, Constants.SO, "Đếm", "DEM",
                        "Đếm " + n, "Bé hãy đếm xem có mấy hình nhé?", "Bé hãy đếm xem có tất cả mấy hình?", vat,
                        capSo(n), String.valueOf(n), join(gan(n, 1, max)));
            }
            if (n <= 9) {
                g.them("SO_TO_" + n, Constants.SO, "Tô số", "TO_CHU",
                        "Tô số " + n, "Tô theo nét số " + n, "Tô theo nét số " + n, "",
                        capSo(n), String.valueOf(n), "");
            }
            if (n < max) {
                int ds = n + 1;
                g.them("SO_LS_" + n, Constants.SO, "Số liền sau", "TRAC_NGHIEM",
                        "Sau số " + n, "Số nào đứng ngay sau số " + n + "?", "Số nào đứng ngay sau số " + n + "?", "",
                        capSo(ds), String.valueOf(ds), join(gan(ds, 0, max)));
            }
        }

        // Nhiều hơn - Ít hơn: hai nhóm đồ vật hai bên, bé chọn bên nhiều hơn (hoặc ít hơn)
        for (int b = 2; b <= max; b++) {
            for (int a = 1; a < b; a++) {
                int cap;
                if (b <= 5 && b - a >= 2) cap = 1;
                else if (b >= 6 && b <= 8 && b - a >= 3) cap = 2;
                else if (b >= 9 || b - a == 1) cap = 3;
                else continue;
                boolean nhieuHon = ((a + b) % 2 == 0);                  // xen kẽ "nhiều hơn" / "ít hơn"
                boolean lonBenTrai = ((a * 7 + b * 3) % 2 == 0);        // vị trí nhóm lớn: cố định theo cặp số
                int trai = lonBenTrai ? b : a, phai = lonBenTrai ? a : b;
                String dung = (nhieuHon == lonBenTrai) ? "Bên trái" : "Bên phải";
                String vat = cs.soVat.get((a + b) % cs.soVat.size());
                String cau = nhieuHon ? "Bên nào có nhiều hơn?" : "Bên nào có ít hơn?";
                g.them("SO_SS_" + a + "_" + b, Constants.SO, "Nhiều hơn - Ít hơn", "TRAC_NGHIEM",
                        (nhieuHon ? "Nhiều hơn: " : "Ít hơn: ") + a + " và " + b, cau, cau,
                        lap(vat, trai) + "  |  " + lap(vat, phai),
                        cap, dung, "Bên trái,Bên phải");
            }
        }

        // Phép cộng: a + b, a <= b (có hình ảnh nhóm đồ vật)
        JSONArray cong = cs.cong;
        for (int i = 0; i < cong.length(); i++) {
            JSONObject o = cong.getJSONObject(i);
            int cap = o.getInt("cap"), tMin = o.getInt("tongMin"), tMax = o.getInt("tongMax");
            int hMax = o.optInt("soHangMax", 10);
            for (int tong = tMin; tong <= tMax; tong++) {
                for (int a = 1; a <= tong / 2; a++) {
                    int b = tong - a;
                    if (b > hMax) continue;
                    String vat = cs.soVat.get(tong % cs.soVat.size());
                    g.them("SO_CONG_" + a + "_" + b, Constants.SO, "Phép cộng", "CONG",
                            a + " + " + b, a + " + " + b + " = ?", a + " cộng " + b + " bằng mấy?", vat,
                            cap, String.valueOf(tong), join(gan(tong, 0, max)));
                }
            }
        }

        // Phép trừ: a - b
        JSONArray tru = cs.tru;
        for (int i = 0; i < tru.length(); i++) {
            JSONObject o = tru.getJSONObject(i);
            int cap = o.getInt("cap"), aMin = o.getInt("aMin"), aMax = o.getInt("aMax"), bMax = o.getInt("bMax");
            for (int a = aMin; a <= aMax; a++) {
                for (int b = 1; b <= Math.min(bMax, a - 1); b++) {
                    String vat = cs.soVat.get(a % cs.soVat.size());
                    g.them("SO_TRU_" + a + "_" + b, Constants.SO, "Phép trừ", "TRU",
                            a + " - " + b, a + " - " + b + " = ?", a + " trừ " + b + " bằng mấy?", vat,
                            cap, String.valueOf(a - b), join(gan(a - b, 0, max)));
                }
            }
        }
    }

    // ------------------------------------------------------------------ màu
    private static void taoMau(Gen g, ContentStore cs) {
        List<String> maM = new ArrayList<>();
        for (Mau m : cs.mau) maM.add(m.ma);

        for (Mau m : cs.mau) {
            long seed = m.ma.hashCode();
            String cau = "Chạm vào tất cả đồ vật màu " + m.ten;
            g.them("MAU_CHON_" + m.ma, Constants.MAU, "Tìm đồ vật", "MAU_CHON",
                    "Tìm đồ vật màu " + m.ten, cau, cau, "", m.capDo, m.ma, "");
            g.them("MAU_NHAN_" + m.ma, Constants.MAU, "Gọi tên màu", "TRAC_NGHIEM",
                    "Màu " + m.ten, "Đây là màu gì?", "Đây là màu gì?", "shape:TRON:" + m.hex,
                    m.capDo, m.ma, join(chon(maM, m.ma, 3, seed)));
        }
        for (Tranh t : cs.tranh) {
            String cau = "Hãy tô màu cho " + t.ten;
            g.them("MAU_TO_" + t.ma, Constants.MAU, "Tô màu", "TO_MAU",
                    "Tô màu " + t.ten, cau, cau, "", t.capDo, t.ma, "");
        }
    }

    // ------------------------------------------------------------------ hình
    /** ":" + các emoji đồ vật của hình, nối liền nhau; rỗng nếu hình chưa có đồ vật. */
    private static String vatChuoi(Hinh h) {
        if (h.vat.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(":");
        for (Vat v : h.vat) sb.append(v.e);
        return sb.toString();
    }

    private static void taoHinh(Gen g, ContentStore cs) {
        List<String> maH = new ArrayList<>();
        for (Hinh h : cs.hinh) maH.add(h.ma);
        List<String> khoVat = new ArrayList<>();               // đồ vật của mọi hình (để lấy phương án nhiễu)
        for (Hinh h : cs.hinh) for (Vat v : h.vat) khoVat.add(v.e);

        for (Hinh h : cs.hinh) {
            long seed = h.ma.hashCode();
            String cau = "Kéo " + h.ten + " vào ô";
            g.them("HINH_PL_" + h.ma, Constants.HINH, "Kéo hình vào ô", "PHAN_LOAI",
                    "Kéo " + h.ten, cau, cau, "", h.capDo, h.ma, join(chon(maH, h.ma, 2, seed)));
            g.them("HINH_NHAN_" + h.ma, Constants.HINH, "Gọi tên hình", "TRAC_NGHIEM",
                    "Đây là " + h.ten, "Đây là hình gì?", "Đây là hình gì?",
                    "shape:" + h.ma + ":" + h.hex + vatChuoi(h),     // đoạn cuối: đồ vật thực tế cùng dạng
                    h.capDo, h.ma, join(chon(maH, h.ma, 3, seed + 5)));

            // Bài mới: tìm đồ vật thực tế có dạng hình này (tối đa 2 bài mỗi hình)
            List<String> cuaHinh = new ArrayList<>();
            for (Vat v : h.vat) cuaHinh.add(v.e);
            for (int k = 0; k < Math.min(2, h.vat.size()); k++) {
                String dung = h.vat.get(k).e;
                List<String> pool = new ArrayList<>(khoVat);
                pool.removeAll(cuaHinh);                          // bỏ đồ vật cùng hình, tránh có 2 đáp án đúng
                pool.add(dung);
                String cauV = "Đồ vật nào có dạng " + h.ten + "?";
                g.them("HINH_VAT_" + h.ma + "_" + (k + 1), Constants.HINH, "Đồ vật quanh bé", "TRAC_NGHIEM",
                        "Đồ vật dạng " + h.ten, cauV, cauV, "shape:" + h.ma + ":" + h.hex,
                        h.capDo, dung, join(chon(pool, dung, 3, seed + 11 + k)));
            }
        }
        for (Puzzle p : cs.puzzle) {
            String cau = "Ghép các mảnh thành " + p.ten;
            g.them("HINH_GHEP_" + p.ma, Constants.HINH, "Ghép hình", "TANGRAM",
                    "Ghép " + p.ten, cau, cau, "", p.capDo, p.ma, "");
        }
    }

    // -------------------------------------------------- hỏi - đáp viết sẵn (JSON "hoiDap")
    /**
     * Tư thế - cầm bút (JSON ky = NET, nay thuộc CHU), kỹ năng sống & tâm lý (SONG), từ vựng (CHU),
     * quy luật, phân loại, đo lường (HINH).
     * chiViet = true: chỉ sinh các bài ky NET; false: sinh các bài còn lại.
     */
    private static void taoHoiDap(Gen g, ContentStore cs, boolean chiViet) {
        for (HoiDap h : cs.hoiDap) {
            boolean laViet = Constants.NET.equals(h.ky);
            if (laViet != chiViet) continue;
            String ky = laViet ? Constants.CHU : h.ky;
            List<String> pool = new ArrayList<>(h.sai);
            pool.add(h.dung);
            g.them("HD_" + h.ma, ky, h.chuDe, "TRAC_NGHIEM", h.tieu, h.cau,
                    h.doc, h.hinh, h.capDo, h.dung, join(chon(pool, h.dung, h.sai.size(), h.ma.hashCode())));
        }
    }

    // ------------------------------------------------------------ tập viết nét (vận động tinh) - thuộc mảng Chữ và viết
    private static void taoNetViet(Gen g, ContentStore cs) {
        for (NetViet n : cs.netViet) {
            String nhom = n.capDo == 1 ? "Nét cơ bản" : (n.capDo == 2 ? "Nét cong, móc, khuyết" : "Nét nối liền");
            String cau = "Tô " + n.ten;
            g.them("NET_TO_" + n.ma, Constants.CHU, nhom, "TO_NET",
                    cau, cau, cau + ". " + n.mota, "", n.capDo, n.ma, "");
        }
    }
}
