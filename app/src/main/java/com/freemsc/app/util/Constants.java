package com.freemsc.app.util;

import com.freemsc.app.BuildConfig;

public final class Constants {

    private Constants() {}

    // === SPOTIFY ===
    // Estas variables se inyectan desde build.gradle vía BuildConfig.
    // Registra tu app en https://developer.spotify.com/dashboard
    public static final String SPOTIFY_CLIENT_ID = BuildConfig.SPOTIFY_CLIENT_ID;
    public static final String SPOTIFY_REDIRECT_URI = BuildConfig.SPOTIFY_REDIRECT_URI;

    // === SUPABASE ===
    // Crea un proyecto en https://supabase.com y copia los valores.
    public static final String SUPABASE_URL = BuildConfig.SUPABASE_URL;
    public static final String SUPABASE_ANON_KEY = BuildConfig.SUPABASE_ANON_KEY;

    // === SPOTIFY API ===
    public static final String SPOTIFY_API_BASE_URL = "https://api.spotify.com/v1/";
    public static final String SPOTIFY_ACCOUNTS_BASE_URL = "https://accounts.spotify.com/";

    // === SUPABASE ENDPOINTS ===
    public static final String SUPABASE_REST_URL = SUPABASE_URL + "/rest/v1/";

    // === TEMPORIZADORES ===
    public static final int SEARCH_DEBOUNCE_MS = 500;
    public static final int CONNECTION_TIMEOUT_SECONDS = 30;
    public static final int READ_TIMEOUT_SECONDS = 30;

    // === PAGINACIÓN ===
    public static final int PAGE_SIZE = 20;

    // === PREFERENCIAS ===
    public static final String PREFS_NAME = "freemsc_secure_prefs";
    public static final String KEY_SPOTIFY_ACCESS_TOKEN = "spotify_access_token";
    public static final String KEY_SPOTIFY_REFRESH_TOKEN = "spotify_refresh_token";
    public static final String KEY_SPOTIFY_TOKEN_EXPIRY = "spotify_token_expiry";
}
