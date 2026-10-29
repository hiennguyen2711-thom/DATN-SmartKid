package com.datn.smartkid.ui.lesson;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.datn.smartkid.data.local.AppDatabase;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.data.repository.BaiHocRepository;
import com.datn.smartkid.data.repository.KetQuaRepository;
import com.datn.smartkid.util.AdaptiveEngine;
import com.datn.smartkid.util.SessionManager;

import java.util.List;

public class LessonListViewModel extends AndroidViewModel {
    private final BaiHocRepository baiRepo;
    private final KetQuaRepository kqRepo;
    private final int beId;
    private final MutableLiveData<String> deXuat = new MutableLiveData<>("");

    public LessonListViewModel(@NonNull Application app) {
        super(app);
        baiRepo = new BaiHocRepository(app);
        kqRepo = new KetQuaRepository(app);
        beId = new SessionManager(app).getCurrentBeId();
    }

    public LiveData<List<BaiHocItem>> danhSach(String ky) {
        return baiRepo.danhSachVoiTienDo(ky, beId);
    }
    public LiveData<String> getDeXuat() { return deXuat; }

    /** Tính gợi ý độ khó ở luồng nền rồi đẩy kết quả lên UI. */
    public void tinhDeXuat(String ky) {
        AppDatabase.IO.execute(() -> {
            int d = AdaptiveEngine.deXuat(kqRepo.gan5(beId, ky));
            String msg = "";
            if (d == AdaptiveEngine.TANG)
                msg = "🚀 Bé làm rất tốt! Thử các bài cấp cao hơn nhé.";
            else if (d == AdaptiveEngine.GIAM)
                msg = "🌱 Mình ôn lại các bài cấp dễ hơn một chút nhé.";
            deXuat.postValue(msg);
        });
    }
}
