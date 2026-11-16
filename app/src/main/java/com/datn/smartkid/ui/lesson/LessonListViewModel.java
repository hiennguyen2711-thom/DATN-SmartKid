package com.datn.smartkid.ui.lesson;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.data.repository.BaiHocRepository;
import com.datn.smartkid.data.repository.KetQuaRepository;
import com.datn.smartkid.util.Constants;
import com.datn.smartkid.util.SessionManager;

import java.util.List;

public class LessonListViewModel extends AndroidViewModel {
    private final BaiHocRepository baiRepo;
    private final KetQuaRepository kqRepo;
    private final int beId;
    private final MutableLiveData<String> deXuat = new MutableLiveData<>();

    public LessonListViewModel(@NonNull Application app) {
        super(app);
        baiRepo = new BaiHocRepository(app);
        kqRepo = new KetQuaRepository(app);
        beId = new SessionManager(app).getCurrentBeId();
    }

    public LiveData<List<BaiHocItem>> danhSach(String ky) {
        return Transformations.map(baiRepo.danhSachVoiTienDo(ky, beId), LessonListViewModel::danhDauKhoa);
    }

    /**
     * Danh sách đã sắp theo cấp -> thứ tự. Bài đầu tiên luôn mở; mỗi bài sau chỉ mở
     * khi bài ngay trước nó đã được hoàn thành ít nhất một lần.
     */
    private static List<BaiHocItem> danhDauKhoa(List<BaiHocItem> ds) {
        boolean truocXong = true;                       // coi như "bài thứ 0" đã xong
        for (BaiHocItem it : ds) {
            it.khoa = Constants.KHOA_BAI_THEO_THU_TU && !truocXong && it.soLanLam == 0;   // bài đã làm rồi thì không khóa
            truocXong = it.soLanLam > 0;
        }
        return ds;
    }

    public LiveData<String> getDeXuat() {
        return deXuat;
    }

    public void tinhDeXuat(String ky) {
        AppDatabase.IO.execute(() -> {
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
