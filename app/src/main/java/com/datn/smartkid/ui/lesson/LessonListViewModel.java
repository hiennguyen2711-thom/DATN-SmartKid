package com.datn.smartkid.ui.lesson;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.datn.smartkid.data.local.AppDatabase;
import android.content.Context;
import android.content.SharedPreferences;

import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.data.repository.HoSoBeRepository;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.data.repository.BaiHocRepository;
import com.datn.smartkid.data.repository.KetQuaRepository;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class LessonListViewModel extends AndroidViewModel {
    private final BaiHocRepository baiRepo;
    private final KetQuaRepository kqRepo;
    private final int beId;
    private final MutableLiveData<String> deXuat = new MutableLiveData<>();
    private final LiveData<HoSoBe> be;

    public LessonListViewModel(@NonNull Application app) {
        super(app);
        baiRepo = new BaiHocRepository(app);
        kqRepo = new KetQuaRepository(app);
        beId = new SessionManager(app).getCurrentBeId();
        be = new HoSoBeRepository(app).getById(beId);
    }

    public LiveData<HoSoBe> be() { return be; }

    /** Toàn bộ bài của kỹ năng kèm tiến độ; màn hình tự lọc theo cấp và tự tính khóa. */
    public LiveData<List<BaiHocItem>> danhSach(String ky) {
        return baiRepo.danhSachVoiTienDo(ky, beId);
    }

    /**
     * Lọc đúng 1 cấp rồi sắp xếp: bài mở theo thứ tự (bài sau mở khi xong bài trước),
     * sau đó đưa các bài "cần ôn" (SM-2) lên đầu để bé ôn trước khi học tiếp.
     */
    public static List<BaiHocItem> locTheoCap(List<BaiHocItem> tatCa, int cap) {
        List<BaiHocItem> ds = new ArrayList<>();
        if (tatCa == null) return ds;
        for (BaiHocItem it : tatCa) if (it.bai.capDo == cap) ds.add(it);

        boolean truocXong = true;                       // coi như "bài thứ 0" đã xong
        for (BaiHocItem it : ds) {
            it.khoa = Constants.KHOA_BAI_THEO_THU_TU && !truocXong && it.soLanLam == 0;
            truocXong = it.soLanLam > 0;
        }
        List<BaiHocItem> on = new ArrayList<>(), con = new ArrayList<>();
        for (BaiHocItem it : ds) (it.canOn == 1 && !it.khoa ? on : con).add(it);
        on.addAll(con);
        return on;
    }

    /** Số bài của một cấp và số bài bé đã làm ít nhất một lần. */
    public static int[] tienDoCap(List<BaiHocItem> tatCa, int cap) {
        int tong = 0, xong = 0;
        if (tatCa != null) for (BaiHocItem it : tatCa) if (it.bai.capDo == cap) { tong++; if (it.soLanLam > 0) xong++; }
        return new int[]{tong, xong};
    }

    public LiveData<String> getDeXuat() {
        return deXuat;
    }

    public void tinhDeXuat(String ky) {
        AppDatabase.IO.execute(() -> {
            // Vừa được hệ thống tăng/giảm cấp (AdaptiveEngine)? Báo cho bé một lần rồi xóa cờ.
            SharedPreferences sp = getApplication().getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
            String khoa = KetQuaRepository.CAP_TB + beId + "_" + ky;
            int doi = sp.getInt(khoa, 0);
            if (doi != 0) {
                sp.edit().remove(khoa).apply();
                deXuat.postValue(doi > 0
                        ? "Giỏi quá! Bé được mở cấp mới rồi, thử sức nhé!"
                        : "Mình quay lại cấp dễ hơn để luyện cho chắc nhé!");
                return;
            }
            List<KetQuaHoc> gan5 = kqRepo.gan5(beId, ky);
            if (gan5.isEmpty()) {
                deXuat.postValue("Hãy bắt đầu bài học đầu tiên nhé!");
                return;
            }
            float tbs = 0;
            for (KetQuaHoc k : gan5) tbs += k.soSao;
            tbs /= gan5.size();

            if (tbs < 2.0f) {
                deXuat.postValue("Cố gắng lên! Bé hãy ôn lại các bài vừa làm nhé.");
            } else if (tbs >= 2.8f) {
                deXuat.postValue("Xuất sắc! Bé hãy thử sức với bài học mới nào.");
            } else {
                deXuat.postValue(null);
            }
        });
    }
}
