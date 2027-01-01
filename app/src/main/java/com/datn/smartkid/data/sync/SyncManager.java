package com.datn.smartkid.data.sync;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.BePhanThuong;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.local.entity.KetQuaGame;
import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.data.local.entity.PhanThuong;
import com.datn.smartkid.data.local.entity.TienDoBai;
import com.datn.smartkid.data.local.model.IdMa;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.HuyHieuManager;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Sfx;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.Source;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Đăng nhập email (Firebase Auth) và đồng bộ dữ liệu lên Firestore.
 *
 * Room vẫn là nơi đọc/ghi chính, app chạy offline như cũ. Đồng bộ chỉ là bản sao lên mây:
 *   users/{uid}                          cài đặt phụ huynh (+ mã PIN đã băm)
 *   users/{uid}/kids/{kidUid}            hồ sơ bé (daXoa = true là "bia mộ" khi xóa)
 *       /results/{thoiDiem_maBai}        kết quả bài học
 *       /games/{thoiDiem_loai}           kết quả trò chơi
 *       /progress/{maBai}                hồ sơ ghi nhớ SM-2
 *       /badges/{loai_giaTri}            huy hiệu đã đạt
 * Id bé và id bài học khác nhau giữa các máy nên dùng uid (bé) và mã bài thay cho id.
 * Mọi tài liệu có id cố định nên đẩy lại nhiều lần không bị trùng.
 */
public final class SyncManager {
    private static final String TAG = "SmartKid.Sync";
    private static final long CHO_MS = 30_000;          // quá hạn thì coi như mất mạng
    private static final long TRE_MS = 15_000;          // gom nhiều thay đổi thành một lần đồng bộ
    private static final int TOI_DA_LENH = 400;         // một batch Firestore tối đa 500 thao tác

    public static final String K_CAI_DAT = "settings_updated";   // lần sửa cài đặt gần nhất (AppSettings / PinManager ghi)
    private static final String K_UID = "sync_uid";
    private static final String K_LAN_CUOI = "sync_lan_cuoi";
    private static final String K_XOA_CHO = "sync_xoa_cho";
    private static final String MOC = "sync_moc_";       // tiền tố các mốc thời gian, xóa hết khi đăng xuất

    private static final ExecutorService SYNC = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean DANG_CHAY = new AtomicBoolean(false);
    private static volatile Context appCtx;
    private static final Runnable LICH = () -> { if (appCtx != null) dongBo(appCtx, null); };

    private SyncManager() {}

    /** Kết quả trả về luồng chính. ok = true khi thao tác thành công. */
    public interface KetQua { void xong(boolean ok, String thongBao); }

    // ================================================================== tài khoản
    public static FirebaseUser nguoiDung() {
        try { return FirebaseAuth.getInstance().getCurrentUser(); }
        catch (Exception e) { return null; }      // chưa có google-services.json
    }

    public static boolean daDangNhap() { return nguoiDung() != null; }

    public static String email() {
        FirebaseUser u = nguoiDung();
        return (u == null || u.getEmail() == null) ? "" : u.getEmail();
    }

    public static long lanDongBoCuoi(Context c) { return sp(c).getLong(K_LAN_CUOI, 0); }

    public static void dangNhap(Context c, String email, String mk, KetQua kq) {
        try {
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, mk)
                    .addOnCompleteListener(t -> sauAuth(c, t, kq));
        } catch (Exception e) {
            tra(kq, false, loiAuth(e));
        }
    }

    public static void dangKy(Context c, String email, String mk, KetQua kq) {
        try {
            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, mk)
                    .addOnCompleteListener(t -> sauAuth(c, t, kq));
        } catch (Exception e) {
            tra(kq, false, loiAuth(e));
        }
    }

    public static void quenMatKhau(String email, KetQua kq) {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.setLanguageCode("vi");                   // mail đặt lại mật khẩu bằng tiếng Việt
            auth.sendPasswordResetEmail(email).addOnCompleteListener(t -> {
                if (t.isSuccessful()) tra(kq, true, "Nếu " + email + " đã đăng ký, thư đặt lại mật khẩu sẽ được gửi tới. "
                        + "Hãy xem cả mục Thư rác (Spam).");
                else {
                    Log.e(TAG, "Gửi mail đặt lại mật khẩu lỗi", t.getException());
                    tra(kq, false, loiAuth(t.getException()));
                }
            });
        } catch (Exception e) {
            tra(kq, false, loiAuth(e));
        }
    }

    /**
     * Đăng xuất an toàn: đồng bộ lần cuối lên tài khoản, rồi xóa hồ sơ bé và cài đặt phụ huynh khỏi máy.
     * Hồ sơ bé thuộc về tài khoản nên máy không được mang chúng sang một email khác.
     * Cần có mạng; nếu lưu lần cuối không thành công thì KHÔNG đăng xuất và KHÔNG xóa gì, tránh mất dữ liệu.
     */
    public static void dangXuat(Context c, KetQua kq) {
        final Context app = c.getApplicationContext();
        if (!daDangNhap()) { tra(kq, true, "Đã đăng xuất."); return; }
        if (!coMang(app)) {
            tra(kq, false, "Cần có mạng để đăng xuất: app phải lưu lần cuối lên tài khoản trước khi xóa dữ liệu trên máy.");
            return;
        }
        if (!DANG_CHAY.compareAndSet(false, true)) {
            tra(kq, false, "Đang đồng bộ, vui lòng thử lại sau ít giây.");
            return;
        }
        MAIN.removeCallbacks(LICH);
        SYNC.execute(() -> {
            try {
                chay(app);                                   // lưu lần cuối; lỗi ở đây thì dừng, chưa xóa gì
                xoaDuLieuMay(app);
                try { FirebaseAuth.getInstance().signOut(); } catch (Exception ignored) { }
                tra(kq, true, "Đã đăng xuất. Dữ liệu trên máy đã được xóa, vẫn còn trên tài khoản.");
            } catch (Exception e) {
                Log.e(TAG, "Đăng xuất lỗi", e);
                tra(kq, false, "Chưa lưu được dữ liệu lên tài khoản nên chưa đăng xuất. Hãy thử lại khi mạng ổn định.");
            } finally {
                DANG_CHAY.set(false);
            }
        });
    }

    /** Xóa hồ sơ bé (kết quả, huy hiệu... xóa theo nhờ CASCADE), mã PIN, cài đặt phụ huynh và các mốc đồng bộ. */
    private static void xoaDuLieuMay(Context app) {
        AppDatabase db = AppDatabase.getInstance(app);
        for (HoSoBe b : db.hoSoBeDao().tatCaSync()) db.hoSoBeDao().xoaTheoId(b.id);
        new SessionManager(app).setCurrentBeId(-1);
        SharedPreferences sp = sp(app);
        SharedPreferences.Editor e = sp.edit()
                .remove(K_UID).remove(K_LAN_CUOI).remove(K_XOA_CHO).remove(K_CAI_DAT)
                .remove("pin_hash").remove("pin_salt").remove("pin_sai").remove("pin_khoa_den")
                .remove("gioi_han_phut").remove("ai_bao_cao").remove("tro_ly").remove("tts_toc_do");
        for (String k : new ArrayList<>(sp.getAll().keySet())) {
            if (k.startsWith(MOC) || k.startsWith(AppSettings.K_GIOI_HAN_BE)) e.remove(k);
        }
        e.apply();
    }

    private static void sauAuth(Context c, Task<?> t, KetQua kq) {
        if (!t.isSuccessful()) { tra(kq, false, loiAuth(t.getException())); return; }
        dongBo(c, (ok, tb) -> tra(kq, true, ok ? tb : "Đã đăng nhập. " + tb));
    }

    private static String loiAuth(Exception e) {
        if (e instanceof FirebaseNetworkException) return "Không có kết nối mạng.";
        if (e instanceof FirebaseTooManyRequestsException) return "Thử quá nhiều lần, vui lòng đợi một lát.";
        if (e instanceof FirebaseAuthWeakPasswordException) return "Mật khẩu quá yếu (cần ít nhất 6 ký tự).";
        if (e instanceof FirebaseAuthUserCollisionException) return "Email này đã có tài khoản. Hãy đăng nhập.";
        if (e instanceof FirebaseAuthInvalidUserException) return "Không tìm thấy tài khoản với email này.";
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            String ma = ((FirebaseAuthInvalidCredentialsException) e).getErrorCode();
            return "ERROR_INVALID_EMAIL".equals(ma) ? "Email chưa đúng định dạng." : "Email hoặc mật khẩu chưa đúng.";
        }
        if (e instanceof IllegalStateException) return "Chưa cấu hình Firebase (thiếu google-services.json).";
        return "Có lỗi xảy ra, vui lòng thử lại.";
    }

    // ================================================================== kích hoạt đồng bộ
    /** Hẹn đồng bộ sau ít giây; gọi nhiều lần liên tiếp chỉ chạy một lần. Không làm gì nếu chưa đăng nhập. */
    public static void lenLich(Context c) {
        if (!daDangNhap()) return;
        appCtx = c.getApplicationContext();
        MAIN.removeCallbacks(LICH);
        MAIN.postDelayed(LICH, TRE_MS);
    }

    /** Ghi nhớ bé đã xóa để báo cho các máy khác (gửi ngay nếu có mạng, không thì gửi ở lần đồng bộ sau). */
    public static void xoaBe(Context c, String kidUid) {
        if (kidUid == null || kidUid.isEmpty()) return;
        SharedPreferences sp = sp(c);
        Set<String> cho = new HashSet<>(sp.getStringSet(K_XOA_CHO, Collections.emptySet()));
        cho.add(kidUid);
        sp.edit().putStringSet(K_XOA_CHO, cho).apply();
        lenLich(c);
    }

    /** Đồng bộ hai chiều ngay bây giờ. kq có thể null. */
    public static void dongBo(Context c, KetQua kq) {
        final Context app = c.getApplicationContext();
        if (!daDangNhap()) { tra(kq, false, "Chưa đăng nhập."); return; }
        if (!coMang(app)) { tra(kq, false, "Không có mạng. Dữ liệu vẫn được lưu trên máy."); return; }
        if (!DANG_CHAY.compareAndSet(false, true)) { tra(kq, false, "Đang đồng bộ, vui lòng đợi."); return; }
        SYNC.execute(() -> {
            boolean ok = false;
            String tb;
            try {
                boolean pinDoi = chay(app);
                sp(app).edit().putLong(K_LAN_CUOI, System.currentTimeMillis()).apply();
                ok = true;
                tb = pinDoi ? "Đã đồng bộ. Mã PIN phụ huynh được lấy từ tài khoản." : "Đã đồng bộ.";
            } catch (Exception e) {
                Log.e(TAG, "Đồng bộ lỗi", e);
                tb = "Chưa đồng bộ được, sẽ thử lại sau.";
            } finally {
                DANG_CHAY.set(false);
            }
            tra(kq, ok, tb);
        });
    }

    // ================================================================== thân đồng bộ (luồng nền)
    private static boolean chay(Context app) throws Exception {
        String uid = nguoiDung().getUid();
        DocumentReference goc = FirebaseFirestore.getInstance().collection("users").document(uid);
        AppDatabase db = AppDatabase.getInstance(app);
        SharedPreferences sp = sp(app);
        HuyHieuManager.nap(db);                          // cần danh mục huy hiệu để ghép huy hiệu của bé

        guiXoaCho(sp, goc);
        boolean pinDoi = dongBoCaiDat(sp, goc, uid);
        dongBoBe(app, db, sp, goc);
        sp.edit().putString(K_UID, uid).apply();
        return pinDoi;
    }

    /** Gửi "bia mộ" của các bé đã xóa trên máy này. Phải chạy trước khi kéo danh sách bé về. */
    private static void guiXoaCho(SharedPreferences sp, DocumentReference goc) throws Exception {
        Set<String> cho = new HashSet<>(sp.getStringSet(K_XOA_CHO, Collections.emptySet()));
        if (cho.isEmpty()) return;
        WriteBatch b = FirebaseFirestore.getInstance().batch();
        for (String k : cho) {
            Map<String, Object> m = new HashMap<>();
            m.put("daXoa", true);
            m.put("capNhat", System.currentTimeMillis());
            b.set(goc.collection("kids").document(k), m, SetOptions.merge());
        }
        cho(b.commit());
        sp.edit().remove(K_XOA_CHO).apply();
    }

    /**
     * Cài đặt phụ huynh: bản nào sửa sau thì thắng. Lần đồng bộ đầu tiên của một tài khoản trên máy này
     * thì luôn lấy bản trên mây (máy mới chưa từng chỉnh gì, không được đè cài đặt cũ bằng mặc định).
     * Trả về true nếu mã PIN trên máy bị thay bằng mã từ tài khoản.
     */
    private static boolean dongBoCaiDat(SharedPreferences sp, DocumentReference goc, String uid) throws Exception {
        DocumentSnapshot s = cho(goc.get(Source.SERVER));
        Long rc = s.exists() ? s.getLong("capNhat") : null;
        long remote = rc == null ? 0 : rc;
        long local = sp.getLong(K_CAI_DAT, 0);
        boolean lanDau = !uid.equals(sp.getString(K_UID, ""));

        if (s.exists() && (lanDau || remote > local)) {
            SharedPreferences.Editor e = sp.edit();
            Long g = s.getLong("gioiHanPhut");
            if (g != null) e.putInt("gioi_han_phut", g.intValue());
            Boolean ai = s.getBoolean("aiBaoCao");
            if (ai != null) e.putBoolean("ai_bao_cao", ai);
            Boolean tl = s.getBoolean("troLy");
            if (tl != null) e.putBoolean("tro_ly", tl);
            Boolean am = s.getBoolean("amThanh");
            if (am != null) { e.putBoolean("am_thanh", am); Sfx.setBat(am); }
            Double td = s.getDouble("tocDo");
            if (td != null) e.putFloat("tts_toc_do", td.floatValue());
            boolean pinDoi = false;
            String h = s.getString("pinHash"), m = s.getString("pinSalt");
            if (h != null && m != null) {
                pinDoi = !h.equals(sp.getString("pin_hash", null));
                e.putString("pin_hash", h).putString("pin_salt", m)
                        .putInt("pin_sai", 0).remove("pin_khoa_den");
            }
            e.putLong(K_CAI_DAT, remote).apply();
            return pinDoi;
        }
        if (!s.exists() || local > remote) {
            long moi = s.exists() ? local : Math.max(local, System.currentTimeMillis());
            Map<String, Object> d = new HashMap<>();
            d.put("gioiHanPhut", (long) sp.getInt("gioi_han_phut", 0));
            d.put("aiBaoCao", sp.getBoolean("ai_bao_cao", true));
            d.put("troLy", sp.getBoolean("tro_ly", false));
            d.put("amThanh", sp.getBoolean("am_thanh", true));
            d.put("tocDo", (double) sp.getFloat("tts_toc_do", 0.85f));
            String h = sp.getString("pin_hash", null), m = sp.getString("pin_salt", null);
            if (h != null && m != null) { d.put("pinHash", h); d.put("pinSalt", m); }
            d.put("capNhat", moi);
            cho(goc.set(d, SetOptions.merge()));
            sp.edit().putLong(K_CAI_DAT, moi).apply();
        }
        return false;
    }

    private static void dongBoBe(Context app, AppDatabase db, SharedPreferences sp,
                                 DocumentReference goc) throws Exception {
        QuerySnapshot qs = cho(goc.collection("kids").get(Source.SERVER));
        Map<String, Long> remoteCapNhat = new HashMap<>();
        SessionManager sm = new SessionManager(app);

        // 1) Kéo hồ sơ bé về
        for (DocumentSnapshot d : qs.getDocuments()) {
            String kid = d.getId();
            Long cn = d.getLong("capNhat");
            long rc = cn == null ? 0 : cn;
            HoSoBe local = db.hoSoBeDao().theoUid(kid);
            if (Boolean.TRUE.equals(d.getBoolean("daXoa"))) {
                if (local != null) {
                    if (sm.getCurrentBeId() == local.id) sm.setCurrentBeId(-1);
                    db.hoSoBeDao().xoaTheoId(local.id);
                }
                remoteCapNhat.put(kid, Long.MAX_VALUE);     // không đẩy lại bé đã xóa
                continue;
            }
            remoteCapNhat.put(kid, rc);
            String ten = d.getString("ten");
            if (ten == null || ten.isEmpty()) ten = "Bé";
            Long ns = d.getLong("ngaySinh"), av = d.getLong("avatar"), cd = d.getLong("capDo");
            int cChu = li(d.getLong("capChu")), cSo = li(d.getLong("capSo")),
                    cMau = li(d.getLong("capMau")), cHinh = li(d.getLong("capHinh")),
                    cNet = li(d.getLong("capNet")), cSong = li(d.getLong("capSong"));
            if (local == null) {
                HoSoBe b = new HoSoBe();
                b.uid = kid;
                b.ten = ten;
                b.ngaySinh = ns == null ? 0 : ns;
                b.avatar = av == null ? 0 : av.intValue();
                b.capDo = cd == null ? 1 : cd.intValue();
                b.capChu = cChu; b.capSo = cSo; b.capMau = cMau; b.capHinh = cHinh;
                b.capNet = cNet; b.capSong = cSong;
                b.capNhat = rc;
                db.hoSoBeDao().insert(b);
            } else if (rc > local.capNhat) {
                local.ten = ten;
                local.ngaySinh = ns == null ? 0 : ns;
                local.avatar = av == null ? 0 : av.intValue();
                local.capDo = cd == null ? 1 : cd.intValue();
                local.capChu = cChu; local.capSo = cSo; local.capMau = cMau; local.capHinh = cHinh;
                local.capNet = cNet; local.capSong = cSong;
                local.capNhat = rc;
                db.hoSoBeDao().update(local);
            }
            // Giới hạn giờ riêng của bé: chỉ lấy về khi bản trên mây mới hơn
            Long gh = d.getLong("gioiHanPhut");
            if (gh != null && (local == null || rc >= local.capNhat)) {
                HoSoBe b = db.hoSoBeDao().theoUid(kid);
                if (b != null) sp.edit().putInt(AppSettings.K_GIOI_HAN_BE + b.id, gh.intValue()).apply();
            }
        }

        // 2) Bảng đổi id <-> mã dùng chung cho mọi bé
        Map<Integer, String> idMa = new HashMap<>();
        Map<String, Integer> maId = new HashMap<>();
        for (IdMa x : db.baiHocDao().idMa()) { idMa.put(x.id, x.ma); maId.put(x.ma, x.id); }
        Map<Integer, String> ptKey = new HashMap<>();
        Map<String, Integer> keyPt = new HashMap<>();
        for (PhanThuong p : db.phanThuongDao().tatCa()) {
            String k = p.loaiDieuKien + "_" + p.giaTriDieuKien;
            ptKey.put(p.id, k);
            keyPt.put(k, p.id);
        }

        // 3) Từng bé: kéo kết quả mới về, rồi đẩy kết quả mới của máy này lên
        for (HoSoBe be : db.hoSoBeDao().tatCaSync()) {
            Long rc = remoteCapNhat.get(be.uid);
            DocumentReference kd = goc.collection("kids").document(be.uid);
            if (rc == null || be.capNhat > rc) {
                Map<String, Object> m = new HashMap<>();
                m.put("ten", be.ten);
                m.put("ngaySinh", be.ngaySinh);
                m.put("avatar", (long) be.avatar);
                m.put("capDo", (long) be.capDo);
                m.put("capChu", (long) be.capChu);
                m.put("capSo", (long) be.capSo);
                m.put("capMau", (long) be.capMau);
                m.put("capHinh", (long) be.capHinh);
                m.put("capNet", (long) be.capNet);
                m.put("capSong", (long) be.capSong);
                m.put("capNhat", be.capNhat);
                m.put("daXoa", false);
                String khoaGh = AppSettings.K_GIOI_HAN_BE + be.id;
                if (sp.contains(khoaGh)) m.put("gioiHanPhut", (long) sp.getInt(khoaGh, 0));
                cho(kd.set(m, SetOptions.merge()));
            }
            boolean coMoi = keoKetQua(db, sp, kd, be, maId);
            coMoi |= keoGame(db, sp, kd, be);
            if (coMoi) {
                keoTienDo(db, kd, be, maId);
                keoHuyHieu(db, kd, be, keyPt);
            }
            day(db, sp, kd, be, idMa, ptKey);
        }
    }

    // ------------------------------------------------------------------ kéo về
    private static boolean keoKetQua(AppDatabase db, SharedPreferences sp, DocumentReference kd,
                                     HoSoBe be, Map<String, Integer> maId) throws Exception {
        String khoa = MOC + "kq_keo_" + be.uid;
        long moc = sp.getLong(khoa, 0);
        QuerySnapshot r = cho(kd.collection("results").whereGreaterThan("thoiDiem", moc)
                .orderBy("thoiDiem").get(Source.SERVER));
        long max = moc;
        boolean thieuBai = false;
        for (DocumentSnapshot d : r.getDocuments()) {
            String ma = d.getString("baiMa");
            Long td = d.getLong("thoiDiem");
            if (ma == null || td == null) continue;
            max = Math.max(max, td);
            Integer baiId = maId.get(ma);
            if (baiId == null) { thieuBai = true; continue; }   // bài chưa nạp xong: lần sau kéo lại
            if (db.ketQuaHocDao().dem(be.id, baiId, td) > 0) continue;
            KetQuaHoc k = new KetQuaHoc();
            k.beId = be.id;
            k.baiHocId = baiId;
            k.thoiDiem = td;
            k.diem = so(d, "diem");
            k.soSao = so(d, "soSao");
            k.thoiGianGiay = so(d, "thoiGianGiay");
            k.soLanSai = so(d, "soLanSai");
            db.ketQuaHocDao().insert(k);
        }
        if (!thieuBai) sp.edit().putLong(khoa, max).apply();
        return !r.isEmpty();
    }

    private static boolean keoGame(AppDatabase db, SharedPreferences sp, DocumentReference kd,
                                   HoSoBe be) throws Exception {
        String khoa = MOC + "game_keo_" + be.uid;
        long moc = sp.getLong(khoa, 0);
        QuerySnapshot r = cho(kd.collection("games").whereGreaterThan("thoiDiem", moc)
                .orderBy("thoiDiem").get(Source.SERVER));
        long max = moc;
        for (DocumentSnapshot d : r.getDocuments()) {
            String loai = d.getString("loaiGame");
            Long td = d.getLong("thoiDiem");
            if (loai == null || td == null) continue;
            max = Math.max(max, td);
            if (db.ketQuaGameDao().dem(be.id, loai, td) > 0) continue;
            KetQuaGame g = new KetQuaGame();
            g.beId = be.id;
            g.loaiGame = loai;
            g.thoiDiem = td;
            g.diem = so(d, "diem");
            g.soSao = so(d, "soSao");
            g.thoiGianGiay = so(d, "thoiGianGiay");
            db.ketQuaGameDao().insert(g);
        }
        sp.edit().putLong(khoa, max).apply();
        return !r.isEmpty();
    }

    /** Chỉ bổ sung bài mà máy này chưa có hồ sơ ghi nhớ; bài đã có thì giữ bản trên máy. */
    private static void keoTienDo(AppDatabase db, DocumentReference kd, HoSoBe be,
                                  Map<String, Integer> maId) throws Exception {
        for (DocumentSnapshot d : cho(kd.collection("progress").get(Source.SERVER)).getDocuments()) {
            String ma = d.getString("baiMa");
            Integer baiId = ma == null ? null : maId.get(ma);
            if (baiId == null || db.tienDoBaiDao().get(be.id, baiId) != null) continue;
            TienDoBai t = new TienDoBai();
            t.beId = be.id;
            t.baiHocId = baiId;
            t.streak = so(d, "streak");
            Double ef = d.getDouble("ef");
            t.ef = ef == null ? 2.5f : ef.floatValue();
            t.khoangCach = Math.max(1, so(d, "khoangCach"));
            t.lanCuoi = so(d, "lanCuoi");
            db.tienDoBaiDao().luu(t);
        }
    }

    private static void keoHuyHieu(AppDatabase db, DocumentReference kd, HoSoBe be,
                                   Map<String, Integer> keyPt) throws Exception {
        for (DocumentSnapshot d : cho(kd.collection("badges").get(Source.SERVER)).getDocuments()) {
            Integer ptId = keyPt.get(d.getId());
            if (ptId == null) continue;
            Long nd = d.getLong("ngayDat");
            BePhanThuong bp = new BePhanThuong();
            bp.beId = be.id;
            bp.phanThuongId = ptId;
            bp.ngayDat = nd == null ? System.currentTimeMillis() : nd;
            db.bePhanThuongDao().insert(bp);             // IGNORE: đã có thì bỏ qua
        }
    }

    // ------------------------------------------------------------------ đẩy lên
    private static final class Lenh {
        final DocumentReference ref;
        final Map<String, Object> data;
        Lenh(DocumentReference r, Map<String, Object> d) { ref = r; data = d; }
    }

    private static void day(AppDatabase db, SharedPreferences sp, DocumentReference kd, HoSoBe be,
                            Map<Integer, String> idMa, Map<Integer, String> ptKey) throws Exception {
        // Kết quả bài học mới + hồ sơ ghi nhớ của đúng những bài đó
        String kKq = MOC + "kq_day_" + be.uid;
        long mocKq = sp.getLong(kKq, 0);
        List<KetQuaHoc> ds = db.ketQuaHocDao().tuThoiDiem(be.id, mocKq);
        List<Lenh> lenh = new ArrayList<>();
        Set<Integer> baiDaDung = new HashSet<>();
        long maxKq = mocKq;
        for (KetQuaHoc k : ds) {
            String ma = idMa.get(k.baiHocId);
            if (ma == null) continue;
            Map<String, Object> m = new HashMap<>();
            m.put("baiMa", ma);
            m.put("diem", (long) k.diem);
            m.put("soSao", (long) k.soSao);
            m.put("thoiGianGiay", (long) k.thoiGianGiay);
            m.put("soLanSai", (long) k.soLanSai);
            m.put("thoiDiem", k.thoiDiem);
            lenh.add(new Lenh(kd.collection("results").document(k.thoiDiem + "_" + an(ma)), m));
            baiDaDung.add(k.baiHocId);
            maxKq = Math.max(maxKq, k.thoiDiem);
        }
        for (int baiId : baiDaDung) {
            TienDoBai t = db.tienDoBaiDao().get(be.id, baiId);
            if (t == null) continue;
            String ma = idMa.get(baiId);
            Map<String, Object> m = new HashMap<>();
            m.put("baiMa", ma);
            m.put("streak", (long) t.streak);
            m.put("ef", (double) t.ef);
            m.put("khoangCach", (long) t.khoangCach);
            m.put("lanCuoi", (long) t.lanCuoi);
            lenh.add(new Lenh(kd.collection("progress").document(an(ma)), m));
        }
        ghi(lenh);
        if (maxKq > mocKq) sp.edit().putLong(kKq, maxKq).apply();

        // Kết quả trò chơi mới
        String kGame = MOC + "game_day_" + be.uid;
        long mocGame = sp.getLong(kGame, 0);
        lenh = new ArrayList<>();
        long maxGame = mocGame;
        for (KetQuaGame g : db.ketQuaGameDao().tuThoiDiem(be.id, mocGame)) {
            Map<String, Object> m = new HashMap<>();
            m.put("loaiGame", g.loaiGame);
            m.put("diem", (long) g.diem);
            m.put("soSao", (long) g.soSao);
            m.put("thoiGianGiay", (long) g.thoiGianGiay);
            m.put("thoiDiem", g.thoiDiem);
            lenh.add(new Lenh(kd.collection("games").document(g.thoiDiem + "_" + an(g.loaiGame)), m));
            maxGame = Math.max(maxGame, g.thoiDiem);
        }
        ghi(lenh);
        if (maxGame > mocGame) sp.edit().putLong(kGame, maxGame).apply();

        // Huy hiệu: rất ít nên đẩy toàn bộ mỗi lần
        lenh = new ArrayList<>();
        for (BePhanThuong bp : db.bePhanThuongDao().tatCa(be.id)) {
            String k = ptKey.get(bp.phanThuongId);
            if (k == null) continue;
            Map<String, Object> m = new HashMap<>();
            m.put("ngayDat", bp.ngayDat);
            lenh.add(new Lenh(kd.collection("badges").document(k), m));
        }
        ghi(lenh);
    }

    private static void ghi(List<Lenh> ds) throws Exception {
        for (int i = 0; i < ds.size(); i += TOI_DA_LENH) {
            WriteBatch b = FirebaseFirestore.getInstance().batch();
            for (Lenh l : ds.subList(i, Math.min(i + TOI_DA_LENH, ds.size()))) {
                b.set(l.ref, l.data, SetOptions.merge());
            }
            cho(b.commit());
        }
    }

    // ------------------------------------------------------------------ tiện ích
    /** Chờ một tác vụ Firebase trên luồng nền; quá hạn (mất mạng) thì ném lỗi để không treo mãi. */
    private static int li(Long v) { return v == null ? 0 : v.intValue(); }

    private static <T> T cho(Task<T> t) throws Exception {
        return Tasks.await(t, CHO_MS, TimeUnit.MILLISECONDS);
    }

    private static int so(DocumentSnapshot d, String f) {
        Long v = d.getLong(f);
        return v == null ? 0 : v.intValue();
    }

    /** Id tài liệu Firestore không được chứa dấu gạch chéo. */
    private static String an(String s) { return s.replace('/', '_'); }

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
    }

    private static boolean coMang(Context c) {
        ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network n = cm.getActiveNetwork();
        if (n == null) return false;
        NetworkCapabilities nc = cm.getNetworkCapabilities(n);
        return nc != null && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private static void tra(KetQua kq, boolean ok, String tb) {
        if (kq != null) MAIN.post(() -> kq.xong(ok, tb));
    }
}