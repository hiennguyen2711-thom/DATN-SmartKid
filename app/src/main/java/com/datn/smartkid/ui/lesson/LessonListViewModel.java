package com.datn.smartkid.ui.lesson;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.repository.BaiHocRepository;

import java.util.List;

public class LessonListViewModel extends AndroidViewModel {
    private final BaiHocRepository repo;

    public LessonListViewModel(@NonNull Application app) {
        super(app);
        repo = new BaiHocRepository(app);
    }
    public LiveData<List<BaiHoc>> danhSach(String ky) { return repo.getByKyNang(ky); }
}
