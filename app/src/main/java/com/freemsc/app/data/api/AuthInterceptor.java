package com.freemsc.app.data.api;

import com.freemsc.app.util.TokenManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final TokenManager tokenManager;

    public AuthInterceptor(TokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        String accessToken = tokenManager.getSpotifyAccessToken();

        if (accessToken == null || tokenManager.isSpotifyTokenExpired()) {
            return chain.proceed(original);
        }

        Request.Builder builder = original.newBuilder()
                .header("Authorization", "Bearer " + accessToken);

        if (original.header("Content-Type") == null) {
            builder.header("Content-Type", "application/json");
        }

        return chain.proceed(builder.build());
    }
}
