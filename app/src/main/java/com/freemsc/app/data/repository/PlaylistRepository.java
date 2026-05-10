package com.freemsc.app.data.repository;

import android.content.Context;

import com.freemsc.app.data.api.ApiClient;
import com.freemsc.app.data.api.SupabaseApiService;
import com.freemsc.app.data.model.UserPlaylist;
import com.freemsc.app.util.TokenManager;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlaylistRepository {

    private final SupabaseApiService api;
    private final TokenManager tokenManager;

    public PlaylistRepository(Context context) {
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

    public void getUserPlaylists(String userId, final RepositoryCallback<List<UserPlaylist>> callback) {
        api.getUserPlaylists(getAuthHeader(), getApiKey(), userId, "created_at.desc")
                .enqueue(new Callback<List<UserPlaylist>>() {
                    @Override
                    public void onResponse(Call<List<UserPlaylist>> call, Response<List<UserPlaylist>> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(response.body() != null ? response.body() : Collections.emptyList());
                        } else {
                            callback.onError("Error al obtener playlists");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<UserPlaylist>> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void createPlaylist(String userId, String name, String description,
                               final RepositoryCallback<UserPlaylist> callback) {
        UserPlaylist playlist = new UserPlaylist();
        playlist.setUserId(userId);
        playlist.setName(name);
        playlist.setDescription(description);

        api.createPlaylist(getAuthHeader(), getApiKey(), "return=representation", playlist)
                .enqueue(new Callback<UserPlaylist>() {
                    @Override
                    public void onResponse(Call<UserPlaylist> call, Response<UserPlaylist> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError("Error al crear playlist");
                        }
                    }

                    @Override
                    public void onFailure(Call<UserPlaylist> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void deletePlaylist(String playlistId, final RepositoryCallback<Void> callback) {
        api.deletePlaylist(getAuthHeader(), getApiKey(), playlistId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError("Error al eliminar playlist");
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getPlaylistTracks(String playlistId, final RepositoryCallback<List<UserPlaylist.PlaylistTrack>> callback) {
        api.getPlaylistTracks(getAuthHeader(), getApiKey(), playlistId, "created_at.desc")
                .enqueue(new Callback<List<UserPlaylist.PlaylistTrack>>() {
                    @Override
                    public void onResponse(Call<List<UserPlaylist.PlaylistTrack>> call,
                                           Response<List<UserPlaylist.PlaylistTrack>> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(response.body() != null ? response.body() : Collections.emptyList());
                        } else {
                            callback.onError("Error al obtener tracks");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<UserPlaylist.PlaylistTrack>> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void addTrackToPlaylist(String playlistId, UserPlaylist.PlaylistTrack track,
                                   final RepositoryCallback<UserPlaylist.PlaylistTrack> callback) {
        track.setPlaylistId(playlistId);

        api.addPlaylistTrack(getAuthHeader(), getApiKey(), "return=representation", track)
                .enqueue(new Callback<UserPlaylist.PlaylistTrack>() {
                    @Override
                    public void onResponse(Call<UserPlaylist.PlaylistTrack> call,
                                           Response<UserPlaylist.PlaylistTrack> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError("Error al añadir track");
                        }
                    }

                    @Override
                    public void onFailure(Call<UserPlaylist.PlaylistTrack> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void removeTrackFromPlaylist(String trackId, final RepositoryCallback<Void> callback) {
        api.removePlaylistTrack(getAuthHeader(), getApiKey(), trackId)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            callback.onSuccess(null);
                        } else {
                            callback.onError("Error al quitar track");
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }
}
