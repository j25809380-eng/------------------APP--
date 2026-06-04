package com.example.sportsvenuebooking.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // ============================================================
    // 后端地址配置 - 作业展示用
    //
    // Android 模拟器: http://10.0.2.2:3000/  (10.0.2.2 = 宿主机 localhost)
    // 真机 USB 调试:  http://你的电脑IP:3000/  (如 http://192.168.1.100:3000/)
    // 真机同一 WiFi:  http://你的电脑IP:3000/
    // ============================================================
    private static final String BASE_URL = "http://10.0.2.2:3000/";

    private static Retrofit retrofit;
    private static ApiService apiService;

    public static ApiService getApiService() {
        if (apiService == null) {
            // 日志拦截器 - 在 Logcat 中可以看到请求和响应
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(ApiService.class);
        }
        return apiService;
    }

    /**
     * 获取当前使用的后端地址
     */
    public static String getBaseUrl() {
        return BASE_URL;
    }
}
