package com.freemsc.app.data.api;

import android.content.Context;

import com.freemsc.app.util.Constants;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseAuthClient {

    private static final String SUPABASE_AUTH_URL = Constants.SUPABASE_URL + "/auth/v1/";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client;
    private final String apiKey;

    public SupabaseAuthClient() {
        this.client = new OkHttpClient();
        this.apiKey = Constants.SUPABASE_ANON_KEY;
    }

    public JSONObject signUp(String email, String password) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("email", email);
        body.put("password", password);

        Request request = new Request.Builder()
                .url(SUPABASE_AUTH_URL + "signup")
                .header("apikey", apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            JSONObject json = new JSONObject(responseBody);
            if (!response.isSuccessful()) {
                String msg = json.optString("error_description",
                        json.optString("msg", "Error al registrar usuario"));
                throw new IOException(msg);
            }
            return json;
        }
    }

    public JSONObject signInWithEmail(String email, String password) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("email", email);
        body.put("password", password);

        Request request = new Request.Builder()
                .url(SUPABASE_AUTH_URL + "token?grant_type=password")
                .header("apikey", apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            JSONObject json = new JSONObject(responseBody);
            if (!response.isSuccessful()) {
                String msg = json.optString("error_description",
                        json.optString("msg", "Credenciales inválidas"));
                throw new IOException(msg);
            }
            return json;
        }
    }

    public JSONObject refreshToken(String refreshToken) throws IOException, JSONException {
        JSONObject body = new JSONObject();
        body.put("refresh_token", refreshToken);

        Request request = new Request.Builder()
                .url(SUPABASE_AUTH_URL + "token?grant_type=refresh_token")
                .header("apikey", apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "{}";
            JSONObject json = new JSONObject(responseBody);
            if (!response.isSuccessful()) {
                throw new IOException("Error al refrescar sesión");
            }
            return json;
        }
    }

    public void signOut(String accessToken) throws IOException {
        Request request = new Request.Builder()
                .url(SUPABASE_AUTH_URL + "logout")
                .header("apikey", apiKey)
                .header("Authorization", "Bearer " + accessToken)
                .post(RequestBody.create("{}", JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Error al cerrar sesión");
            }
        }
    }
}
