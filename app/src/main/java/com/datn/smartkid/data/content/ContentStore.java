package com.datn.smartkid.data.content;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Đọc assets/noi_dung.json một lần và giữ trong bộ nhớ.
 * Mọi nội dung học (chữ cái, số, màu, hình, tranh tô màu, ghép hình) đều lấy từ đây,
 * nên thêm/sửa nội dung chỉ cần sửa file JSON.
 */
public final class ContentStore {

    public static class Chu { public String ma, hoa, thuong, doc, tu, hinh; public int capDo; }
    public static class Mau { public String ma, ten, hex; public int capDo; public final List<String> vat = new ArrayList<>(); }
    /** Đồ vật thực tế có dạng một hình học: e = emoji, ten = tên gọi. */
    public static class Vat { public String e, ten; }
    public static class Hinh { public String ma, ten, hex; public int capDo; public final List<Vat> vat = new ArrayList<>(); }
    /** Một nét vẽ: t = oval|circle|rect|poly|l|d, v = các số đã chuẩn hóa 0..1 */
    public static class Net { public String t; public float[] v; }
    public static class Tranh { public String ma, ten; public int capDo; public final List<Net> shapes = new ArrayList<>(); public final List<Net> decor = new ArrayList<>(); }
    public static class Manh { public int mauHex; public String mau; public float[] p; }
    public static class Puzzle { public String ma, ten; public int capDo; public final List<Manh> manh = new ArrayList<>(); }

    /** Nét tập viết: doan = các đoạn nét (mỗi đoạn là dãy x,y chuẩn hóa 0..1, vẽ nối các điểm). */
    public static class NetViet { public String ma, ten, mota; public int capDo; public final List<float[]> doan = new ArrayList<>(); }
    /** Câu hỏi trắc nghiệm viết sẵn: dung = đáp án đúng, sai = các phương án nhiễu. */
    public static class HoiDap {
        public String ma, ky, chuDe, tieu, hinh, cau, doc, dung; public int capDo;
        public final List<String> sai = new ArrayList<>();
    }
    /** Một tiếng để ghép vần, vd "cá" = c + á. */
    public static class Van { public String ma, tieng, hinh; public int capDo; }

    private static ContentStore INSTANCE;

    public static synchronized ContentStore get(Context c) {
        if (INSTANCE == null) {
            try {
                INSTANCE = new ContentStore(c.getApplicationContext());
            } catch (Exception e) {
                throw new IllegalStateException("Không đọc được assets/noi_dung.json", e);
            }
        }
        return INSTANCE;
    }

    public int version;
    public int soToiDa;
    public final List<String> soVat = new ArrayList<>();
    public JSONArray cong, tru;
    public final List<Chu> chu = new ArrayList<>();
    public final List<Mau> mau = new ArrayList<>();
    public final List<Hinh> hinh = new ArrayList<>();
    public final List<Tranh> tranh = new ArrayList<>();
    public final List<Puzzle> puzzle = new ArrayList<>();
    public final List<NetViet> netViet = new ArrayList<>();
    public final List<HoiDap> hoiDap = new ArrayList<>();
    public final List<Van> van = new ArrayList<>();

    private ContentStore(Context c) throws Exception {
        JSONObject root = new JSONObject(docAsset(c, "noi_dung.json"));
        version = root.getInt("version");

        JSONArray a = root.getJSONArray("chu");
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i);
            Chu x = new Chu();
            x.ma = o.getString("ma"); x.hoa = o.getString("hoa"); x.thuong = o.getString("thuong");
            x.doc = o.getString("doc"); x.tu = o.getString("tu"); x.hinh = o.getString("hinh");
            x.capDo = o.getInt("capDo");
            chu.add(x);
        }

        JSONObject so = root.getJSONObject("so");
        soToiDa = so.getInt("toiDa");
        JSONArray v = so.getJSONArray("vat");
        for (int i = 0; i < v.length(); i++) soVat.add(v.getString(i));
        cong = so.getJSONArray("cong");
        tru = so.getJSONArray("tru");

        a = root.getJSONArray("mau");
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i);
            Mau x = new Mau();
            x.ma = o.getString("ma"); x.ten = o.getString("ten"); x.hex = o.getString("hex");
            x.capDo = o.getInt("capDo");
            JSONArray vv = o.getJSONArray("vat");
            for (int k = 0; k < vv.length(); k++) x.vat.add(vv.getString(k));
            mau.add(x);
        }

        a = root.getJSONArray("hinh");
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i);
            Hinh x = new Hinh();
            x.ma = o.getString("ma"); x.ten = o.getString("ten"); x.hex = o.getString("hex");
            x.capDo = o.getInt("capDo");
            JSONArray vv = o.optJSONArray("vat");
            if (vv != null) {
                for (int k = 0; k < vv.length(); k++) {
                    JSONObject vo = vv.getJSONObject(k);
                    Vat vt = new Vat();
                    vt.e = vo.getString("e"); vt.ten = vo.getString("ten");
                    x.vat.add(vt);
                }
            }
            hinh.add(x);
        }

        a = root.getJSONArray("tranh");
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i);
            Tranh x = new Tranh();
            x.ma = o.getString("ma"); x.ten = o.getString("ten"); x.capDo = o.getInt("capDo");
            docNet(o.getJSONArray("shapes"), x.shapes);
            docNet(o.getJSONArray("decor"), x.decor);
            tranh.add(x);
        }

        a = root.getJSONArray("puzzle");
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i);
            Puzzle x = new Puzzle();
            x.ma = o.getString("ma"); x.ten = o.getString("ten"); x.capDo = o.getInt("capDo");
            JSONArray m = o.getJSONArray("manh");
            for (int k = 0; k < m.length(); k++) {
                JSONObject mo = m.getJSONObject(k);
                Manh mm = new Manh();
                mm.mau = mo.getString("mau");
                mm.p = mangSo(mo.getJSONArray("p"));
                x.manh.add(mm);
            }
            puzzle.add(x);
        }

        a = root.optJSONArray("netViet");
        if (a != null) {
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                NetViet x = new NetViet();
                x.ma = o.getString("ma"); x.ten = o.getString("ten"); x.mota = o.optString("mota", "");
                x.capDo = o.getInt("capDo");
                JSONArray dd = o.getJSONArray("doan");
                for (int k = 0; k < dd.length(); k++) x.doan.add(mangSo(dd.getJSONArray(k)));
                netViet.add(x);
            }
        }

        a = root.optJSONArray("hoiDap");
        if (a != null) {
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                HoiDap x = new HoiDap();
                x.ma = o.getString("ma"); x.ky = o.getString("ky"); x.chuDe = o.getString("chuDe");
                x.tieu = o.getString("tieu"); x.hinh = o.optString("hinh", ""); x.cau = o.getString("cau");
                x.doc = o.optString("doc", ""); x.dung = o.getString("dung"); x.capDo = o.getInt("capDo");
                JSONArray s = o.getJSONArray("sai");
                for (int k = 0; k < s.length(); k++) x.sai.add(s.getString(k));
                hoiDap.add(x);
            }
        }

        a = root.optJSONArray("van");
        if (a != null) {
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Van x = new Van();
                x.ma = o.getString("ma"); x.tieng = o.getString("tieng");
                x.hinh = o.optString("hinh", ""); x.capDo = o.getInt("capDo");
                van.add(x);
            }
        }
    }

    private static void docNet(JSONArray a, List<Net> out) throws Exception {
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i);
            Net n = new Net();
            n.t = o.getString("t");
            n.v = mangSo(o.getJSONArray("v"));
            out.add(n);
        }
    }

    private static float[] mangSo(JSONArray a) throws Exception {
        float[] r = new float[a.length()];
        for (int i = 0; i < r.length; i++) r[i] = (float) a.getDouble(i);
        return r;
    }

    private static String docAsset(Context c, String ten) throws Exception {
        try (InputStream in = c.getAssets().open(ten)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString("UTF-8");
        }
    }

    // ---- tra cứu ----
    public Mau mauTheoMa(String ma) { for (Mau m : mau) if (m.ma.equals(ma)) return m; return null; }
    public Hinh hinhTheoMa(String ma) { for (Hinh h : hinh) if (h.ma.equals(ma)) return h; return null; }
    public Tranh tranhTheoMa(String ma) { for (Tranh t : tranh) if (t.ma.equals(ma)) return t; return null; }
    public Chu chuTheoHoa(String hoa) { for (Chu c : chu) if (c.hoa.equals(hoa)) return c; return null; }
    public NetViet netTheoMa(String ma) { for (NetViet n : netViet) if (n.ma.equals(ma)) return n; return null; }
    public Puzzle puzzleTheoMa(String ma) { for (Puzzle p : puzzle) if (p.ma.equals(ma)) return p; return null; }

    /** Nhãn hiển thị của một mã: tên màu/hình (viết hoa chữ đầu) hoặc cặp hoa-thường của chữ cái; null nếu không phải. */
    public String nhan(String code) {
        Mau m = mauTheoMa(code);
        if (m != null) return hoaDau(m.ten);
        Hinh h = hinhTheoMa(code);
        if (h != null) return hoaDau(h.ten);
        Chu c = chuTheoHoa(code);                       // chữ cái: hiện cả hoa lẫn thường, vd "Ă ă"
        if (c != null) return c.hoa + " " + c.thuong;
        return null;
    }

    private static String hoaDau(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}

