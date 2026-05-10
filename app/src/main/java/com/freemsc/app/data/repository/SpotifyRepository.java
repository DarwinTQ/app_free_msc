package com.freemsc.app.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.freemsc.app.data.api.ApiClient;
import com.freemsc.app.data.api.SpotifyApiService;
import com.freemsc.app.data.model.Album;
import com.freemsc.app.data.model.Artist;
import com.freemsc.app.data.model.Playlist;
import com.freemsc.app.data.model.SearchResponse;
import com.freemsc.app.data.model.Track;
import com.freemsc.app.util.TokenManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpotifyRepository {

    private final SpotifyApiService api;
    private final boolean demoMode;
    private final Handler mainHandler;

    public SpotifyRepository(Context context) {
        TokenManager tm = new TokenManager(context);
        boolean hasRealToken = tm.hasSpotifyToken() && !tm.isSpotifyTokenExpired();
        AuthRepository authRepo = new AuthRepository(context);
        this.demoMode = authRepo.isDemoMode() && !hasRealToken;
        this.api = ApiClient.getInstance(context).getSpotifyApi();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    // ======================== DEMO MODE HELPERS ========================

    private void postSuccess(Runnable action) {
        if (demoMode) {
            mainHandler.post(action);
        } else {
            action.run();
        }
    }

    private List<Track> createMockTracks() {
        String[][] trackData = {
            {"1", "Blinding Lights", "The Weeknd", "After Hours", "200000"},
            {"2", "Shape of You", "Ed Sheeran", "\u00f7 (Divide)", "233000"},
            {"3", "Bohemian Rhapsody", "Queen", "A Night at the Opera", "354000"},
            {"4", "Rolling in the Deep", "Adele", "21", "228000"},
            {"5", "Stairway to Heaven", "Led Zeppelin", "Led Zeppelin IV", "482000"},
            {"6", "Billie Jean", "Michael Jackson", "Thriller", "294000"},
            {"7", "Smells Like Teen Spirit", "Nirvana", "Nevermind", "301000"},
            {"8", "Hotel California", "Eagles", "Hotel California", "391000"},
            {"9", "Imagine", "John Lennon", "Imagine", "187000"},
            {"10", "Sweet Child O' Mine", "Guns N' Roses", "Appetite for Destruction", "356000"}
        };

        List<Track> tracks = new ArrayList<>();
        for (String[] d : trackData) {
            Track t = new Track();
            try {
                java.lang.reflect.Field idField = Track.class.getDeclaredField("id");
                idField.setAccessible(true); idField.set(t, d[0]);
                java.lang.reflect.Field nameField = Track.class.getDeclaredField("name");
                nameField.setAccessible(true); nameField.set(t, d[1]);
                java.lang.reflect.Field artistsField = Track.class.getDeclaredField("artists");
                artistsField.setAccessible(true); artistsField.set(t, createMockArtists(d[2]));
                java.lang.reflect.Field albumField = Track.class.getDeclaredField("album");
                albumField.setAccessible(true); albumField.set(t, createMockAlbum(d[4], d[3], d[2]));
                java.lang.reflect.Field durField = Track.class.getDeclaredField("durationMs");
                durField.setAccessible(true); durField.set(t, Long.parseLong(d[5]));
            } catch (Exception ignored) {}
            tracks.add(t);
        }
        return tracks;
    }

    private List<Album> createMockAlbums() {
        String[][] albumData = {
            {"a1", "After Hours", "The Weeknd", "2020"},
            {"a2", "\u00f7 (Divide)", "Ed Sheeran", "2017"},
            {"a3", "A Night at the Opera", "Queen", "1975"},
            {"a4", "21", "Adele", "2011"},
            {"a5", "Led Zeppelin IV", "Led Zeppelin", "1971"},
            {"a6", "Thriller", "Michael Jackson", "1982"},
            {"a7", "Nevermind", "Nirvana", "1991"},
            {"a8", "Hotel California", "Eagles", "1976"},
            {"a9", "Imagine", "John Lennon", "1971"},
            {"a10", "Appetite for Destruction", "Guns N' Roses", "1987"}
        };

        List<Album> albums = new ArrayList<>();
        for (String[] d : albumData) {
            Album a = new Album();
            try {
                java.lang.reflect.Field idField = Album.class.getDeclaredField("id");
                idField.setAccessible(true); idField.set(a, d[0]);
                java.lang.reflect.Field nameField = Album.class.getDeclaredField("name");
                nameField.setAccessible(true); nameField.set(a, d[1]);
                java.lang.reflect.Field artistsField = Album.class.getDeclaredField("artists");
                artistsField.setAccessible(true); artistsField.set(a, createMockArtists(d[2]));
                java.lang.reflect.Field dateField = Album.class.getDeclaredField("releaseDate");
                dateField.setAccessible(true); dateField.set(a, d[3]);
                java.lang.reflect.Field totalField = Album.class.getDeclaredField("totalTracks");
                totalField.setAccessible(true); totalField.set(a, 12);
            } catch (Exception ignored) {}
            albums.add(a);
        }
        return albums;
    }

    private List<Playlist> createMockPlaylists() {
        String[][] plData = {
            {"p1", "Top Hits 2024", "Las canciones m\u00e1s populares del momento"},
            {"p2", "Rock Classics", "Los himnos del rock que nunca pasan de moda"},
            {"p3", "Pop Rising", "Nuevos lanzamientos del pop mundial"},
            {"p4", "Chill Vibes", "M\u00fasica relajante para tu d\u00eda a d\u00eda"},
            {"p5", "Workout Energy", "Energ\u00eda pura para tu entrenamiento"},
            {"p6", "Latin Hits", "Lo mejor del g\u00e9nero latino"},
            {"p7", "Electronic Focus", "Electr\u00f3nica para concentrarte"},
            {"p8", "R&B Weekly", "Los mejores temas de R&B esta semana"},
            {"p9", "Acoustic Mornings", "Ma\u00f1anas ac\u00fasticas con sabor a caf\u00e9"},
            {"p10", "Party Mix", "La fiesta no para con estos \u00e9xitos"}
        };

        List<Playlist> playlists = new ArrayList<>();
        for (String[] d : plData) {
            Playlist p = new Playlist();
            try {
                java.lang.reflect.Field idField = Playlist.class.getDeclaredField("id");
                idField.setAccessible(true); idField.set(p, d[0]);
                java.lang.reflect.Field nameField = Playlist.class.getDeclaredField("name");
                nameField.setAccessible(true); nameField.set(p, d[1]);
                java.lang.reflect.Field descField = Playlist.class.getDeclaredField("description");
                descField.setAccessible(true); descField.set(p, d[2]);
                Playlist.PlaylistTracks ptracks = new Playlist.PlaylistTracks();
                java.lang.reflect.Field totalField = Playlist.PlaylistTracks.class.getDeclaredField("total");
                totalField.setAccessible(true); totalField.set(ptracks, 50);
                java.lang.reflect.Field tracksField = Playlist.class.getDeclaredField("tracks");
                tracksField.setAccessible(true); tracksField.set(p, ptracks);
            } catch (Exception ignored) {}
            playlists.add(p);
        }
        return playlists;
    }

    private List<Artist> createMockArtists(String name) {
        Artist a = new Artist();
        try {
            java.lang.reflect.Field idField = Artist.class.getDeclaredField("id");
            idField.setAccessible(true); idField.set(a, "art_" + name.hashCode());
            java.lang.reflect.Field nameField = Artist.class.getDeclaredField("name");
            nameField.setAccessible(true); nameField.set(a, name);
        } catch (Exception ignored) {}
        return Collections.singletonList(a);
    }

    private Album createMockAlbum(String name, String albumName, String artistName) {
        Album a = new Album();
        try {
            java.lang.reflect.Field idField = Album.class.getDeclaredField("id");
            idField.setAccessible(true); idField.set(a, "alb_" + name.hashCode());
            java.lang.reflect.Field nameField = Album.class.getDeclaredField("name");
            nameField.setAccessible(true); nameField.set(a, albumName);
            java.lang.reflect.Field artistsField = Album.class.getDeclaredField("artists");
            artistsField.setAccessible(true); artistsField.set(a, createMockArtists(artistName));
        } catch (Exception ignored) {}
        return a;
    }

    // ======================== PUBLIC METHODS ========================

    public void search(String query, String types, int limit, int offset,
                       final RepositoryCallback<SearchResponse> callback) {
        if (demoMode) {
            postSuccess(() -> {
                SearchResponse resp = new SearchResponse();
                List<Track> tracks = createMockTracks();
                List<Album> albums = createMockAlbums();
                List<Artist> artists = createMockArtists("Artist");

                SearchResponse.Tracks st = new SearchResponse.Tracks();
                try {
                    java.lang.reflect.Field f = SearchResponse.Tracks.class.getDeclaredField("items");
                    f.setAccessible(true); f.set(st, tracks);
                    f = SearchResponse.Tracks.class.getDeclaredField("total");
                    f.setAccessible(true); f.set(st, tracks.size());
                } catch (Exception ignored) {}

                SearchResponse.Albums sa = new SearchResponse.Albums();
                try {
                    java.lang.reflect.Field f = SearchResponse.Albums.class.getDeclaredField("items");
                    f.setAccessible(true); f.set(sa, albums);
                    f = SearchResponse.Albums.class.getDeclaredField("total");
                    f.setAccessible(true); f.set(sa, albums.size());
                } catch (Exception ignored) {}

                SearchResponse.Artists sar = new SearchResponse.Artists();
                try {
                    java.lang.reflect.Field f = SearchResponse.Artists.class.getDeclaredField("items");
                    f.setAccessible(true); f.set(sar, artists);
                    f = SearchResponse.Artists.class.getDeclaredField("total");
                    f.setAccessible(true); f.set(sar, artists.size());
                } catch (Exception ignored) {}

                try {
                    java.lang.reflect.Field f = SearchResponse.class.getDeclaredField("tracks");
                    f.setAccessible(true); f.set(resp, st);
                    f = SearchResponse.class.getDeclaredField("albums");
                    f.setAccessible(true); f.set(resp, sa);
                    f = SearchResponse.class.getDeclaredField("artists");
                    f.setAccessible(true); f.set(resp, sar);
                } catch (Exception ignored) {}

                callback.onSuccess(resp);
            });
            return;
        }
        api.search(query, types, limit, offset)
                .enqueue(new Callback<SearchResponse>() {
                    @Override
                    public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            callback.onSuccess(response.body());
                        } else {
                            callback.onError(parseError(response.code(), response.message()));
                        }
                    }

                    @Override
                    public void onFailure(Call<SearchResponse> call, Throwable t) {
                        callback.onError("Error de red: " + t.getMessage());
                    }
                });
    }

    public void getTrack(String trackId, final RepositoryCallback<Track> callback) {
        if (demoMode) {
            postSuccess(() -> {
                List<Track> tracks = createMockTracks();
                callback.onSuccess(!tracks.isEmpty() ? tracks.get(0) : new Track());
            });
            return;
        }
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
        if (demoMode) {
            postSuccess(() -> {
                List<Album> albums = createMockAlbums();
                callback.onSuccess(!albums.isEmpty() ? albums.get(0) : new Album());
            });
            return;
        }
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
        if (demoMode) {
            postSuccess(() -> callback.onSuccess(createMockArtists("Artist Demo").get(0)));
            return;
        }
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
        if (demoMode) {
            postSuccess(() -> callback.onSuccess(createMockAlbums()));
            return;
        }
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
        if (demoMode) {
            postSuccess(() -> callback.onSuccess(createMockPlaylists()));
            return;
        }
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
        if (demoMode) {
            postSuccess(() -> callback.onSuccess(createMockTracks()));
            return;
        }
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
