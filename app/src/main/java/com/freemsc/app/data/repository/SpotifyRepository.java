package com.freemsc.app.data.repository;

import android.content.Context;

import com.freemsc.app.data.api.ApiClient;
import com.freemsc.app.data.api.SpotifyApiService;
import com.freemsc.app.data.model.Album;
import com.freemsc.app.data.model.Artist;
import com.freemsc.app.data.model.Playlist;
import com.freemsc.app.data.model.SearchResponse;
import com.freemsc.app.data.model.Track;
import com.freemsc.app.util.Resource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpotifyRepository {

    private final SpotifyApiService api;

    public SpotifyRepository(Context context) {
        this.api = ApiClient.getInstance(context).getSpotifyApi();
    }

    public void search(String query, String types, int limit, int offset,
                       final RepositoryCallback<SearchResponse> callback) {
        api.search(query, types, limit, offset)
                .enqueue(new Callback<SearchResponse>() {
                    @Override
                    public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            String msg = parseError(response.code(), response.message());
                            callback.onError(msg);
                        }
                    }

                    @Override
                    public void onFailure(Call<SearchResponse> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getTrack(String trackId, final RepositoryCallback<Track> callback) {
        api.getTrack(trackId)
                .enqueue(new Callback<Track>() {
                    @Override
                    public void onResponse(Call<Track> call, Response<Track> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError(parseError(response.code(), response.message()));
                        }
                    }

                    @Override
                    public void onFailure(Call<Track> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getAlbum(String albumId, final RepositoryCallback<Album> callback) {
        api.getAlbum(albumId)
                .enqueue(new Callback<Album>() {
                    @Override
                    public void onResponse(Call<Album> call, Response<Album> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError(parseError(response.code(), response.message()));
                        }
                    }

                    @Override
                    public void onFailure(Call<Album> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getArtist(String artistId, final RepositoryCallback<Artist> callback) {
        api.getArtist(artistId)
                .enqueue(new Callback<Artist>() {
                    @Override
                    public void onResponse(Call<Artist> call, Response<Artist> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError(parseError(response.code(), response.message()));
                        }
                    }

                    @Override
                    public void onFailure(Call<Artist> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getNewReleases(int limit, final RepositoryCallback<List<Album>> callback) {
        api.getNewReleases(limit, 0)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                Map<String, Object> body = response.body();
                                if (body.containsKey("albums")) {
                                    Map<String, Object> albumsMap = (Map<String, Object>) body.get("albums");
                                    List<Map<String, Object>> items = (List<Map<String, Object>>) albumsMap.get("items");
                                    List<Album> albums = new ArrayList<>();
                                    for (Map<String, Object> item : items) {
                                        String json = new com.google.gson.Gson().toJson(item);
                                        Album album = new com.google.gson.Gson().fromJson(json, Album.class);
                                        albums.add(album);
                                    }
                                    callback.onSuccess(albums);
                                } else {
                                    callback.onSuccess(Collections.emptyList());
                                }
                            } catch (Exception e) {
                                callback.onError("Error al procesar datos");
                            }
                        } else {
                            callback.onError(parseError(response.code(), response.message()));
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getFeaturedPlaylists(int limit, final RepositoryCallback<List<Playlist>> callback) {
        api.getFeaturedPlaylists(limit)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                Map<String, Object> body = response.body();
                                if (body.containsKey("playlists")) {
                                    Map<String, Object> playlistsMap = (Map<String, Object>) body.get("playlists");
                                    List<Map<String, Object>> items = (List<Map<String, Object>>) playlistsMap.get("items");
                                    List<Playlist> playlists = new ArrayList<>();
                                    for (Map<String, Object> item : items) {
                                        String json = new com.google.gson.Gson().toJson(item);
                                        Playlist playlist = new com.google.gson.Gson().fromJson(json, Playlist.class);
                                        playlists.add(playlist);
                                    }
                                    callback.onSuccess(playlists);
                                } else {
                                    callback.onSuccess(Collections.emptyList());
                                }
                            } catch (Exception e) {
                                callback.onError("Error al procesar datos");
                            }
                        } else {
                            callback.onError(parseError(response.code(), response.message()));
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getRecommendations(String seedArtists, String seedGenres, String seedTracks,
                                   int limit, final RepositoryCallback<List<Track>> callback) {
        api.getRecommendations(seedArtists, seedGenres, seedTracks, limit)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                Map<String, Object> body = response.body();
                                List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("tracks");
                                List<Track> tracks = new ArrayList<>();
                                if (items != null) {
                                    for (Map<String, Object> item : items) {
                                        String json = new com.google.gson.Gson().toJson(item);
                                        Track track = new com.google.gson.Gson().fromJson(json, Track.class);
                                        tracks.add(track);
                                    }
                                }
                                callback.onSuccess(tracks);
                            } catch (Exception e) {
                                callback.onSuccess(Collections.emptyList());
                            }
                        } else {
                            callback.onError(parseError(response.code(), response.message()));
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    private String parseError(int code, String message) {
        switch (code) {
            case 401: return "Token expirado. Inicia sesión de nuevo.";
            case 403: return "No tienes permiso para acceder a este recurso.";
            case 429: return "Demasiadas solicitudes. Intenta de nuevo en unos segundos.";
            case 500: return "Error del servidor de Spotify. Intenta más tarde.";
            default:  return message != null ? message : "Error desconocido (" + code + ")";
        }
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(String errorMessage);
    }
}
