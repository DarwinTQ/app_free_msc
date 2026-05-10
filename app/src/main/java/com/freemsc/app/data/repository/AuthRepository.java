package com.freemsc.app.data.repository;

import android.content.Context;
import android.text.TextUtils;

import com.freemsc.app.data.api.SupabaseAuthClient;
import com.freemsc.app.data.model.UserProfile;
import com.freemsc.app.util.Resource;
import com.freemsc.app.util.TokenManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

public class AuthRepository {

    private static final String DEMO_EMAIL = "demo@freemsc.app";
    private static final String DEMO_PASSWORD = "demo123";
    private static final String DEMO_USER_ID = "demo-user-0000-0000-000000000001";
    private static final String DEMO_NAME = "Usuario Demo";

    private final SupabaseAuthClient authClient;
    private final TokenManager tokenManager;
    private boolean useDemoMode = false;

    public AuthRepository(Context context) {
        this.authClient = new SupabaseAuthClient();
        this.tokenManager = new TokenManager(context);
    }

    public Resource<UserProfile> login(String email, String password) {
        if (DEMO_EMAIL.equals(email) && DEMO_PASSWORD.equals(password)) {
            return demoLogin();
        }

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
            useDemoMode = false;

            JSONObject userJson = response.optJSONObject("user");
            UserProfile profile = new UserProfile();
            if (userJson != null) {
                profile.setId(userJson.optString("id"));
                profile.setEmail(userJson.optString("email"));
                tokenManager.putString("supabase_user_id", profile.getId());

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

    private Resource<UserProfile> demoLogin() {
        useDemoMode = true;
        tokenManager.putString("supabase_access_token", "demo_access_token");
        tokenManager.putString("supabase_refresh_token", "demo_refresh_token");
        tokenManager.putString("supabase_user_id", DEMO_USER_ID);
        tokenManager.putLong("supabase_token_expiry", System.currentTimeMillis() + 86400000L);
        tokenManager.setSupabaseSessionActive(true);

        UserProfile profile = new UserProfile();
        profile.setId(DEMO_USER_ID);
        profile.setEmail(DEMO_EMAIL);
        profile.setFullName(DEMO_NAME);

        return Resource.success(profile);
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
                tokenManager.putString("supabase_user_id", profile.getId());
            }

            return Resource.success(profile);

        } catch (IOException | JSONException e) {
            return Resource.error(e.getMessage() != null ? e.getMessage() : "Error de conexión");
        }
    }

    public Resource<Void> logout() {
        if (!useDemoMode) {
            try {
                String accessToken = tokenManager.getString("supabase_access_token", null);
                if (accessToken != null) {
                    authClient.signOut(accessToken);
                }
            } catch (IOException ignored) {}
        }

        tokenManager.clearAll();
        useDemoMode = false;
        return Resource.success(null);
    }

    public boolean isLoggedIn() {
        return tokenManager.hasSupabaseSession();
    }

    public boolean isDemoMode() {
        return useDemoMode || DEMO_USER_ID.equals(getCurrentUserId());
    }

    public String getCurrentUserId() {
        String id = tokenManager.getString("supabase_user_id", null);
        if (id == null && isLoggedIn()) {
            return DEMO_USER_ID;
        }
        return id;
    }

    public TokenManager getTokenManager() {
        return tokenManager;
    }
}
