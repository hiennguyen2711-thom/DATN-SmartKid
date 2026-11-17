package com.datn.smartkid.data.remote;

import com.datn.smartkid.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class AiClient {
    private AiClient() {}
    private static ApiService api;

    /** false khi local.properties chưa có địa chỉ hoặc mã (ví dụ máy khác vừa clone repo). */
    public static boolean daCauHinh() {
        return !BuildConfig.AI_BASE_URL.isEmpty() && !BuildConfig.AI_APP_TOKEN.isEmpty();
    }

    public static synchronized ApiService get() {
        if (api == null) {
            OkHttpClient http = new OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .readTimeout(40, TimeUnit.SECONDS)      // AI trả lời có thể mất vài giây
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                            .header("X-App-Token", BuildConfig.AI_APP_TOKEN).build()))
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(BuildConfig.AI_BASE_URL)
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiService.class);
        }
        return api;
    }
}