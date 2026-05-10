package com.freemsc.app.data.api;

import android.content.Context;

import com.freemsc.app.util.Constants;
import com.freemsc.app.util.TokenManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static ApiClient instance;
    private final SpotifyApiService spotifyApiService;
    private final SupabaseApiService supabaseApiService;

    private ApiClient(Context context) {
        TokenManager tokenManager = new TokenManager(context);

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient spotifyClient = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(tokenManager))
                .addInterceptor(logging)
                .connectTimeout(Constants.CONNECTION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    okhttp3.Request request = chain.request();
                    okhttp3.Response response = chain.proceed(request);

                    if (response.code() == 401) {
                        synchronized (this) {
                            okhttp3.Response newResponse = chain.proceed(request.newBuilder()
                                    .header("Authorization", "Bearer " + tokenManager.getSpotifyAccessToken())
                                    .build());
                            return newResponse;
                        }
                    }

                    if (response.code() == 429) {
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException ignored) {}
                        return chain.proceed(request);
                    }

                    return response;
                })
                .build();

        Retrofit spotifyRetrofit = new Retrofit.Builder()
                .baseUrl(Constants.SPOTIFY_API_BASE_URL)
                .client(spotifyClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        spotifyApiService = spotifyRetrofit.create(SpotifyApiService.class);

        OkHttpClient supabaseClient = new OkHttpClient.Builder()
                .connectTimeout(Constants.CONNECTION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(Constants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .build();

        Retrofit supabaseRetrofit = new Retrofit.Builder()
                .baseUrl(Constants.SUPABASE_REST_URL)
                .client(supabaseClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        supabaseApiService = supabaseRetrofit.create(SupabaseApiService.class);
    }

    public static synchronized ApiClient getInstance(Context context) {
        if (instance == null) {
            instance = new ApiClient(context.getApplicationContext());
        }
        return instance;
    }

    public SpotifyApiService getSpotifyApi() {
        return spotifyApiService;
    }

    public SupabaseApiService getSupabaseApi() {
        return supabaseApiService;
    }
}
