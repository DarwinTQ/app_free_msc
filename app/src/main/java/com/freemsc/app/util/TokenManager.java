package com.freemsc.app.util;

import android.content.Context;

public class TokenManager {

    private final SecurePrefs securePrefs;

    public TokenManager(Context context) {
        this.securePrefs = new SecurePrefs(context);
    }

    // === Spotify Tokens ===

    public void saveSpotifyTokens(String accessToken, String refreshToken, long expiresIn) {
        securePrefs.putString(Constants.KEY_SPOTIFY_ACCESS_TOKEN, accessToken);
        securePrefs.putString(Constants.KEY_SPOTIFY_REFRESH_TOKEN, refreshToken);
        long expiryTime = System.currentTimeMillis() + (expiresIn * 1000L);
        securePrefs.putLong(Constants.KEY_SPOTIFY_TOKEN_EXPIRY, expiryTime);
    }

    public String getSpotifyAccessToken() {
        return securePrefs.getString(Constants.KEY_SPOTIFY_ACCESS_TOKEN, null);
    }

    public String getSpotifyRefreshToken() {
        return securePrefs.getString(Constants.KEY_SPOTIFY_REFRESH_TOKEN, null);
    }

    public boolean isSpotifyTokenExpired() {
        long expiry = securePrefs.getLong(Constants.KEY_SPOTIFY_TOKEN_EXPIRY, 0L);
        return System.currentTimeMillis() >= expiry;
    }

    public boolean hasSpotifyToken() {
        return getSpotifyAccessToken() != null;
    }

    public void clearSpotifyTokens() {
        securePrefs.remove(Constants.KEY_SPOTIFY_ACCESS_TOKEN);
        securePrefs.remove(Constants.KEY_SPOTIFY_REFRESH_TOKEN);
        securePrefs.remove(Constants.KEY_SPOTIFY_TOKEN_EXPIRY);
    }

    // === Generic secure storage access ===

    public void putString(String key, String value) {
        securePrefs.putString(key, value);
    }

    public String getString(String key, String defaultValue) {
        return securePrefs.getString(key, defaultValue);
    }

    public void putLong(String key, long value) {
        securePrefs.putLong(key, value);
    }

    public long getLong(String key, long defaultValue) {
        return securePrefs.getLong(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        securePrefs.putBoolean(key, value);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return securePrefs.getBoolean(key, defaultValue);
    }

    // === Supabase Session ===

    public boolean hasSupabaseSession() {
        return getBoolean("supabase_session_active", false);
    }

    public void setSupabaseSessionActive(boolean active) {
        putBoolean("supabase_session_active", active);
    }

    public void clearAll() {
        securePrefs.clear();
    }
}
