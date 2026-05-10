package com.freemsc.app.data.api;

import com.freemsc.app.data.model.Album;
import com.freemsc.app.data.model.Artist;
import com.freemsc.app.data.model.Playlist;
import com.freemsc.app.data.model.SearchResponse;
import com.freemsc.app.data.model.Track;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface SpotifyApiService {

    // === BÚSQUEDA ===
    @GET("search")
    Call<SearchResponse> search(
            @Query("q") String query,
            @Query("type") String type,
            @Query("limit") int limit,
            @Query("offset") int offset
    );

    // === TRACKS ===
    @GET("tracks/{id}")
    Call<Track> getTrack(@Path("id") String trackId);

    @GET("tracks")
    Call<Map<String, Object>> getSeveralTracks(@Query("ids") String ids);

    // === ÁLBUMES ===
    @GET("albums/{id}")
    Call<Album> getAlbum(@Path("id") String albumId);

    @GET("albums/{id}/tracks")
    Call<Album.TrackList> getAlbumTracks(
            @Path("id") String albumId,
            @Query("limit") int limit,
            @Query("offset") int offset
    );

    // === ARTISTAS ===
    @GET("artists/{id}")
    Call<Artist> getArtist(@Path("id") String artistId);

    @GET("artists/{id}/top-tracks")
    Call<Map<String, Object>> getArtistTopTracks(
            @Path("id") String artistId,
            @Query("country") String country
    );

    @GET("artists/{id}/albums")
    Call<SearchResponse.Albums> getArtistAlbums(
            @Path("id") String artistId,
            @Query("include_groups") String includeGroups,
            @Query("limit") int limit
    );

    // === PLAYLISTS ===
    @GET("playlists/{id}")
    Call<Playlist> getPlaylist(@Path("id") String playlistId);

    @GET("playlists/{id}/tracks")
    Call<Playlist.PlaylistTracks> getPlaylistTracks(
            @Path("id") String playlistId,
            @Query("limit") int limit,
            @Query("offset") int offset
    );

    // === NUEVOS Lanzamientos ===
    @GET("browse/new-releases")
    Call<Map<String, Object>> getNewReleases(
            @Query("limit") int limit,
            @Query("offset") int offset
    );

    // === CATEGORÍAS (featured playlists) ===
    @GET("browse/featured-playlists")
    Call<Map<String, Object>> getFeaturedPlaylists(
            @Query("limit") int limit
    );

    // === RECOMENDACIONES ===
    @GET("recommendations")
    Call<Map<String, Object>> getRecommendations(
            @Query("seed_artists") String seedArtists,
            @Query("seed_genres") String seedGenres,
            @Query("seed_tracks") String seedTracks,
            @Query("limit") int limit
    );

    // === PERFIL ===
    @GET("me")
    Call<Map<String, Object>> getCurrentUserProfile();

    @GET("me/playlists")
    Call<SearchResponse.Playlists> getCurrentUserPlaylists(
            @Query("limit") int limit,
            @Query("offset") int offset
    );

    // === REPRODUCCIÓN (requiere Spotify Premium / App Remote) ===
    @GET("me/player/currently-playing")
    Call<Map<String, Object>> getCurrentlyPlaying();

    @retrofit2.http.PUT("me/player/play")
    Call<Void> resumePlayback(@retrofit2.http.Body Map<String, Object> body);

    @retrofit2.http.PUT("me/player/pause")
    Call<Void> pausePlayback();
}
