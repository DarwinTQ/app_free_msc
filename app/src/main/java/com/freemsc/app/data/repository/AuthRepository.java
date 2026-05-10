package com.freemsc.app.data.repository;

import android.content.Context;

import com.freemsc.app.data.api.SupabaseAuthClient;
import com.freemsc.app.data.model.UserProfile;
import com.freemsc.app.util.Resource;
import com.freemsc.app.util.TokenManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

public class AuthRepository {

    private final SupabaseAuthClient authClient;
    private final TokenManager tokenManager;

    public AuthRepository(Context context) {
        this.authClient = new SupabaseAuthClient();
        this.tokenManager = new TokenManager(context);
    }

    public Resource<UserProfile> login(String email, String password) {
        try {
            JSONObject response = authClient.signInWithEmail(email, password);

            String accessToken = response.optString("access_token", null);
            String refreshToken = response.optString("refresh_token", null);
            long expiresIn = response.optLong("expires_in", 3600);

            if (accessToken == null) {
                return Resource.error("Error al iniciar sesión: respuesta inválida");
            }

            tokenManager.putString("supabase_access_token", accessToken);
            tokenManager.putString("supabase_refresh_token", refreshToken);
            tokenManager.putLong("supabase_token_expiry", System.currentTimeMillis() + (expiresIn * 1000L));
            tokenManager.setSupabaseSessionActive(true);

            JSONObject userJson = response.optJSONObject("user");
            UserProfile profile = new UserProfile();
            if (userJson != null) {
                profile.setId(userJson.optString("id"));
                profile.setEmail(userJson.optString("email"));

                JSONObject userMeta = userJson.optJSONObject("user_metadata");
                if (userMeta != null) {
                    profile.setFullName(userMeta.optString("full_name", ""));
                }
            }

            return Resource.success(profile);

        } catch (IOException | JSONException e) {
            return Resource.error(e.getMessage() != null ? e.getMessage() : "Error de conexión");
        }
    }

    public Resource<UserProfile> register(String email, String password, String fullName) {
        try {
            JSONObject response = authClient.signUp(email, password);

            String accessToken = response.optString("access_token", null);

            if (accessToken == null) {
                return Resource.error("Error al crear la cuenta: respuesta inválida");
            }

            String refreshToken = response.optString("refresh_token", null);
            long expiresIn = response.optLong("expires_in", 3600);

            tokenManager.putString("supabase_access_token", accessToken);
            tokenManager.putString("supabase_refresh_token", refreshToken);
            tokenManager.putLong("supabase_token_expiry", System.currentTimeMillis() + (expiresIn * 1000L));
            tokenManager.setSupabaseSessionActive(true);

            JSONObject userJson = response.optJSONObject("user");
            UserProfile profile = new UserProfile();
            if (userJson != null) {
                profile.setId(userJson.optString("id"));
                profile.setEmail(email);
                profile.setFullName(fullName);
            }

            return Resource.success(profile);

        } catch (IOException | JSONException e) {
            return Resource.error(e.getMessage() != null ? e.getMessage() : "Error de conexión");
        }
    }

    public Resource<Void> logout() {
        try {
            String accessToken = tokenManager.getString("supabase_access_token", null);
            if (accessToken != null) {
                authClient.signOut(accessToken);
            }
        } catch (IOException ignored) {}

        tokenManager.clearAll();
        return Resource.success(null);
    }

    public boolean isLoggedIn() {
        return tokenManager.hasSupabaseSession();
    }

    public String getCurrentUserId() {
        return tokenManager.getString("supabase_user_id", null);
    }

    public TokenManager getTokenManager() {
        return tokenManager;
    }
}
