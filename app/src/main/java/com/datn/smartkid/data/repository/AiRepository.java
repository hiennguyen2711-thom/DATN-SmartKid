package com.datn.smartkid.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.KetQuaHocDao;
import com.datn.smartkid.data.local.entity.BaoCaoAI;
import com.datn.smartkid.data.local.entity.LichSuHoiThoai;
import com.datn.smartkid.data.remote.AiClient;
import com.datn.smartkid.data.remote.BaoCaoPhanHoi;
import com.datn.smartkid.data.remote.BaoCaoYeuCau;
import com.datn.smartkid.data.remote.TroLyPhanHoi;
import com.datn.smartkid.data.remote.TroLyYeuCau;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.Ngay;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import retrofit2.Response;

public class AiRepository {
    public interface KetQuaBaoCao {
        void xong(BaoCaoPhanHoi baoCao, long ngayTao);   // baoCao = null nghĩa là chưa có báo cáo nào
        void loi(String thongBao);
    }

    public interface KetQuaTroLy {
        void xong(String traLoi, boolean biLoc);
        void loi(String thongBao);
    }

    private final Context app;
    private final AppDatabase db;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Gson gson = new Gson();

    public AiRepository(Context c) {
        app = c.getApplicationContext();
        db = AppDatabase.getInstance(app);
    }

    /** Đọc báo cáo gần nhất đã lưu (xem được cả khi mất mạng). */
    public void baoCaoMoiNhat(int beId, KetQuaBaoCao cb) {
        AppDatabase.IO.execute(() -> {
            BaoCaoAI b = db.baoCaoAIDao().moiNhat(beId);
            BaoCaoPhanHoi bc = null;
            if (b != null) {
                try { bc = gson.fromJson(b.noiDung, BaoCaoPhanHoi.class); }
                catch (RuntimeException ignored) { }
            }
            BaoCaoPhanHoi kq = bc;
            long ngay = b == null ? 0 : b.ngayTao;
            ui.post(() -> cb.xong(kq, ngay));
        });
    }

    public void taoBaoCao(int beId, KetQuaBaoCao cb) {
        AppDatabase.IO.execute(() -> {
            if (!new AppSettings(app).aiBaoCao()) {
                loiBaoCao(cb, "Báo cáo AI đang tắt trong Cài đặt.");
                return;
            }
            if (!AiClient.daCauHinh()) {
                loiBaoCao(cb, "Chưa cấu hình máy chủ AI (xem local.properties).");
                return;
            }
            long tu = Ngay.dauNgayLui(7);
            KetQuaHocDao hoc = db.ketQuaHocDao();
            if (hoc.soLuotTu(beId, tu) < 5) {
                loiBaoCao(cb, "Bé cần học ít nhất 5 lượt trong tuần thì mới tạo được báo cáo.");
                return;
            }
            BaoCaoAI cu = db.baoCaoAIDao().moiNhat(beId);
            if (cu != null && cu.ngayTao >= Ngay.dauNgay()) {       // tối đa 1 báo cáo mỗi ngày
                loiBaoCao(cb, "Hôm nay đã tạo báo cáo rồi, mai thử lại nhé.");
                return;
            }

            // Gom số liệu ẩn danh: chỉ có số, không có tên hay ngày sinh
            BaoCaoYeuCau y = new BaoCaoYeuCau();
            for (KetQuaHocDao.ThongKeKyNang t : hoc.thongKeTu(beId, tu)) {
                BaoCaoYeuCau.KyNang k = new BaoCaoYeuCau.KyNang();
                k.kyNang = t.kyNang;
                k.soBai = t.soBai;
                k.diemTB = lam1(t.diemTB);
                k.saiTB = lam1(t.saiTB);
                k.giayTB = lam1(t.giayTB);
                y.theoKyNang.add(k);
                y.tuanNay.soBai += t.soBai;
            }
            y.tuanNay.tongSao = hoc.saoTu(beId, tu) + db.ketQuaGameDao().saoTu(beId, tu);
            y.tuanNay.phutHoc = (hoc.giayTu(beId, tu) + db.ketQuaGameDao().giayTu(beId, tu)) / 60;
            y.baiHaySai = hoc.baiHaySaiTu(beId, tu);

            try {
                Response<BaoCaoPhanHoi> r = AiClient.get().baoCao(y).execute();
                if (r.code() == 429) {
                    loiBaoCao(cb, "AI đang bận hoặc hết lượt hôm nay, bạn thử lại sau nhé.");
                    return;
                }
                if (!r.isSuccessful() || r.body() == null) {
                    loiBaoCao(cb, "Máy chủ AI chưa trả lời được (mã " + r.code() + ").");
                    return;
                }
                BaoCaoPhanHoi bc = r.body();
                BaoCaoAI b = new BaoCaoAI();
                b.beId = beId;
                b.noiDung = gson.toJson(bc);
                b.ngayTao = System.currentTimeMillis();
                db.baoCaoAIDao().insert(b);
                ui.post(() -> cb.xong(bc, b.ngayTao));
            } catch (IOException e) {
                loiBaoCao(cb, "Không có mạng hoặc mạng yếu. Vui lòng thử lại khi có mạng.");
            } catch (RuntimeException e) {
                loiBaoCao(cb, "Câu trả lời của AI bị lỗi, bạn thử lại sau nhé.");
            }
        });
    }

    /** Bé hỏi trợ lý. Cả câu hỏi lẫn câu trả lời được ghi vào lịch sử cho phụ huynh xem. */
    public void hoi(int beId, String tin, KetQuaTroLy cb) {
        AppDatabase.IO.execute(() -> {
            if (!new AppSettings(app).troLy()) {
                loiTroLy(cb, "Nhờ bố mẹ bật Trợ lý ảo nhé!");
                return;
            }
            if (!AiClient.daCauHinh()) {
                loiTroLy(cb, "Trợ lý chưa được cài đặt.");
                return;
            }
            TroLyYeuCau y = new TroLyYeuCau();
            y.tin = tin;
            List<LichSuHoiThoai> gan = db.lichSuHoiThoaiDao().ganNhat(beId, 6);
            Collections.reverse(gan);                            // cũ trước, mới sau
            for (LichSuHoiThoai m : gan) {
                if (m.biLoc) continue;                           // không đưa nội dung đã bị lọc quay lại AI
                TroLyYeuCau.Luot l = new TroLyYeuCau.Luot();
                l.vaiTro = m.vaiTro;
                l.noiDung = m.noiDung;
                y.lichSu.add(l);
            }
            try {
                Response<TroLyPhanHoi> r = AiClient.get().troLy(y).execute();
                if (r.code() == 429) {
                    loiTroLy(cb, "Mình mệt rồi, chút nữa mình chơi tiếp nhé!");
                    return;
                }
                if (!r.isSuccessful() || r.body() == null || r.body().traLoi == null) {
                    loiTroLy(cb, "Mình chưa nghe rõ, bé thử lại nhé!");
                    return;
                }
                String traLoi = r.body().traLoi;
                boolean loc = r.body().biLoc;
                luu(beId, "BE", tin, loc);
                luu(beId, "AI", traLoi, loc);
                ui.post(() -> cb.xong(traLoi, loc));
            } catch (IOException e) {
                loiTroLy(cb, "Bạn nhỏ đang nghỉ ngơi, mình chơi lại sau nhé!");   // mất mạng
            } catch (RuntimeException e) {
                loiTroLy(cb, "Mình chưa nghe rõ, bé thử lại nhé!");
            }
        });
    }

    private void luu(int beId, String vaiTro, String noiDung, boolean biLoc) {
        LichSuHoiThoai m = new LichSuHoiThoai();
        m.beId = beId;
        m.vaiTro = vaiTro;
        m.noiDung = noiDung;
        m.biLoc = biLoc;
        m.thoiDiem = System.currentTimeMillis();
        db.lichSuHoiThoaiDao().insert(m);
    }

    private static double lam1(double x) { return Math.round(x * 10) / 10.0; }
    private void loiBaoCao(KetQuaBaoCao cb, String s) { ui.post(() -> cb.loi(s)); }
    private void loiTroLy(KetQuaTroLy cb, String s) { ui.post(() -> cb.loi(s)); }
}