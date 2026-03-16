package com.pipe.avi.network;

import android.content.Context;
import android.content.SharedPreferences;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static final String BASE_URL = "https://avibackcopia2-production.up.railway.app/api/";
    private static Retrofit retrofit;
    private static Context context;

    public static void init(Context ctx) {
        context = ctx.getApplicationContext();
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(chain -> {
                        Request original = chain.request();
                        Request.Builder requestBuilder = original.newBuilder();
                        
                        // Si tenemos un token guardado, lo añadimos al Header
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