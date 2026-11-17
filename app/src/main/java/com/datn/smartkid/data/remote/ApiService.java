package com.datn.smartkid.data.remote;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("bao-cao")
    Call<BaoCaoPhanHoi> baoCao(@Body BaoCaoYeuCau yeuCau);

    @POST("tro-ly")
    Call<TroLyPhanHoi> troLy(@Body TroLyYeuCau yeuCau);
}