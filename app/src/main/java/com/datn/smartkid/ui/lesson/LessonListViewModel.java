package com.datn.smartkid.ui.lesson;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.entity.KetQuaHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.data.repository.BaiHocRepository;
import com.datn.smartkid.data.repository.KetQuaRepository;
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
        return baiRepo.danhSachVoiTienDo(ky, beId);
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
