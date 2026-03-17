package com.pipe.avi.network;

import android.content.Context;
import android.content.SharedPreferences;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static final String BASE_URL = "https://avibackcopia2-production.up.railway.app/api/";
    private static Retrofit retrofit = null;
    private static Context context;

    public static void init(Context ctx) {
        context = ctx.getApplicationContext();
        retrofit = null;
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(chain -> {
                        Request.Builder requestBuilder = chain.request().newBuilder();
                        if (context != null) {
                            SharedPreferences prefs = context.getSharedPreferences("AVI_SESSION", Context.MODE_PRIVATE);
                            String token = prefs.getString("token", null);
                            if (token != null) {
                                requestBuilder.header("Authorization", "Bearer " + token);
                            }
                        }
                        return chain.proceed(requestBuilder.build());
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }
}