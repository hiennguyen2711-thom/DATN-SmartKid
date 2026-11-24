package com.datn.smartkid.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.dao.BaiHocDao;
import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;

import com.datn.smartkid.data.local.dao.KetQuaHocDao;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BaiHocRepository {
    private final BaiHocDao dao;
    private final KetQuaHocDao ketQuaDao;

    public BaiHocRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        dao = db.baiHocDao();
        ketQuaDao = db.ketQuaHocDao();
    }

    /** Bài kế tiếp sau khi xong một bài; sangCapMoi = bài đó thuộc cấp cao hơn cấp bài vừa xong. */
    public static class TiepTheo {
        public final BaiHoc bai;
        public final boolean sangCapMoi;
        TiepTheo(BaiHoc bai, boolean sangCapMoi) { this.bai = bai; this.sangCapMoi = sangCapMoi; }
    }

    /**
     * Bài tiếp theo = bài ĐẦU TIÊN bé chưa học trong cùng kỹ năng, tính từ cấp của bài vừa xong
     * (đúng thứ tự danh sách, nên luôn là bài đang mở, không bị khóa). Cấp xong hết thì sang bài đầu của
     * cấp kế (cấp đó mở vì bé đã học xong cấp trước). Không còn bài nào: trả null. Chạy ở luồng nền.
     * Bài vừa xong được tính là đã học (kết quả có thể chưa kịp ghi vào DB).
     */
    public TiepTheo baiTiepTheo(int beId, int baiHocId) {
        BaiHoc cur = dao.theoIdSync(baiHocId);
        if (cur == null || cur.kyNang == null) return null;
        List<BaiHoc> ds = dao.theoKyNangSync(cur.kyNang);
        Set<Integer> xong = new HashSet<>(ketQuaDao.idDaHoc(beId));
        xong.add(baiHocId);
        for (int cap = cur.capDo; cap <= 3; cap++) {
            for (BaiHoc b : ds) {
                if (b.capDo == cap && !xong.contains(b.id)) return new TiepTheo(b, cap > cur.capDo);
            }
        }
        return null;
    }
    public LiveData<List<BaiHoc>> getByKyNang(String ky) { return dao.getByKyNang(ky); }
    public LiveData<BaiHoc> getById(int id) { return dao.getById(id); }
    public LiveData<List<BaiHocItem>> danhSachVoiTienDo(String ky, int beId) {
        return dao.danhSachVoiTienDo(ky, beId);
    }
}
