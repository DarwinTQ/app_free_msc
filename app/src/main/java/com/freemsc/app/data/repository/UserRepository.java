package com.freemsc.app.data.repository;

import android.content.Context;

import com.freemsc.app.data.api.ApiClient;
import com.freemsc.app.data.api.SupabaseApiService;
import com.freemsc.app.data.model.FavoriteTrack;
import com.freemsc.app.data.model.UserProfile;
import com.freemsc.app.util.Resource;
import com.freemsc.app.util.TokenManager;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {

    private final SupabaseApiService api;
    private final TokenManager tokenManager;

    public UserRepository(Context context) {
        this.api = ApiClient.getInstance(context).getSupabaseApi();
        this.tokenManager = new TokenManager(context);
    }

    private String getAuthHeader() {
        String token = tokenManager.getString("supabase_access_token", null);
        return token != null ? "Bearer " + token : "Bearer " + com.freemsc.app.util.Constants.SUPABASE_ANON_KEY;
    }

    private String getApiKey() {
        return com.freemsc.app.util.Constants.SUPABASE_ANON_KEY;
    }

    // === PERFIL ===

    public void getProfile(String userId, final RepositoryCallback<UserProfile> callback) {
        api.getProfile(getAuthHeader(), getApiKey(), userId)
                .enqueue(new Callback<List<UserProfile>>() {
                    @Override
                    public void onResponse(Call<List<UserProfile>> call, Response<List<UserProfile>> response) {
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            callback.onSuccess(response.body().get(0));
                        } else {
                            callback.onError("Perfil no encontrado");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<UserProfile>> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void createProfile(UserProfile profile, final RepositoryCallback<UserProfile> callback) {
        api.createProfile(getAuthHeader(), getApiKey(), "return=representation", profile)
                .enqueue(new Callback<UserProfile>() {
                    @Override
                    public void onResponse(Call<UserProfile> call, Response<UserProfile> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError("Error al crear perfil");
                        }
                    }

                    @Override
                    public void onFailure(Call<UserProfile> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void updateProfileName(String userId, String fullName, final RepositoryCallback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("full_name", fullName);

        api.updateProfile(getAuthHeader(), getApiKey(), userId, updates)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError("Error al actualizar perfil");
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    // === FAVORITOS ===

    public void getFavoriteTracks(String userId, final RepositoryCallback<List<FavoriteTrack>> callback) {
        api.getFavoriteTracks(getAuthHeader(), getApiKey(), userId, "created_at.desc")
                .enqueue(new Callback<List<FavoriteTrack>>() {
                    @Override
                    public void onResponse(Call<List<FavoriteTrack>> call, Response<List<FavoriteTrack>> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(response.body() != null ? response.body() : Collections.emptyList());
                        } else {
                            callback.onError("Error al obtener favoritos");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<FavoriteTrack>> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void addFavoriteTrack(String userId, FavoriteTrack track, final RepositoryCallback<FavoriteTrack> callback) {
        track.setUserId(userId);

        api.addFavoriteTrack(getAuthHeader(), getApiKey(), "return=representation", track)
                .enqueue(new Callback<FavoriteTrack>() {
                    @Override
                    public void onResponse(Call<FavoriteTrack> call, Response<FavoriteTrack> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError("Error al añadir favorito");
                        }
                    }

                    @Override
                    public void onFailure(Call<FavoriteTrack> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void removeFavoriteTrack(String spotifyTrackId, String userId, final RepositoryCallback<Void> callback) {
        api.removeFavoriteTrack(getAuthHeader(), getApiKey(), spotifyTrackId, userId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError("Error al quitar favorito");
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void isFavorite(String spotifyTrackId, String userId, final RepositoryCallback<Boolean> callback) {
        api.checkFavoriteTrack(getAuthHeader(), getApiKey(), spotifyTrackId, userId)
                .enqueue(new Callback<List<FavoriteTrack>>() {
                    @Override
                    public void onResponse(Call<List<FavoriteTrack>> call, Response<List<FavoriteTrack>> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(response.body() != null && !response.body().isEmpty());
                        } else {
                            callback.onSuccess(false);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<FavoriteTrack>> call, Throwable t) {
                        callback.onSuccess(false);
                    }
                });
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }
}
