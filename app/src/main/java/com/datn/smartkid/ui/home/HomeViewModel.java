package com.datn.smartkid.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.data.repository.HoSoBeRepository;
import com.datn.smartkid.data.repository.KetQuaRepository;
import com.datn.smartkid.util.SessionManager;
public class HomeViewModel extends AndroidViewModel {
    public final LiveData<HoSoBe> be;
    public final LiveData<Integer> tongSao;

    public HomeViewModel(@NonNull Application app) {
        super(app);
        int beId = new SessionManager(app).getCurrentBeId();
        be = new HoSoBeRepository(app).getById(beId);
        tongSao = new KetQuaRepository(app).tongSao(beId);
    }
}
