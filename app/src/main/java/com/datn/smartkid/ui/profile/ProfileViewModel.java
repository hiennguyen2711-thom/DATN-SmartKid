package com.datn.smartkid.ui.profile;

import com.datn.smartkid.data.sync.SyncManager;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.util.CapDo;
import com.datn.smartkid.data.repository.HoSoBeRepository;
public class ProfileViewModel extends AndroidViewModel {
    private final HoSoBeRepository repo;
    private final LiveData<List<HoSoBe>> danhSach;
    private final MutableLiveData<Long> hoSoMoiId = new MutableLiveData<>();

    public ProfileViewModel(@NonNull Application app) {
        super(app);
        repo = new HoSoBeRepository(app);
        danhSach = repo.getAll();
    }

    public LiveData<List<HoSoBe>> getDanhSach() { return danhSach; }
    public LiveData<Long> getHoSoMoiId() { return hoSoMoiId; }

    public void taoHoSo(String ten, int avatar, int tuoi) {
        HoSoBe be = new HoSoBe();
        be.ten = ten;
        be.avatar = avatar;
        be.ngaySinh = CapDo.ngaySinhTuTuoi(tuoi);
        be.datCapTheoTuoi();                      // cấp khởi điểm theo tuổi cho cả 4 kỹ năng
        repo.insert(be, id -> {
            hoSoMoiId.postValue(id);   // postValue: gọi được từ luồng nền
            SyncManager.lenLich(getApplication());
        });
    }
}