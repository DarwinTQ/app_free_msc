package com.freemsc.app.data.api;

import com.freemsc.app.data.model.FavoriteTrack;
import com.freemsc.app.data.model.UserPlaylist;
import com.freemsc.app.data.model.UserProfile;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SupabaseApiService {

    // === PERFILES ===

    @GET("profiles")
    Call<List<UserProfile>> getProfile(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("id") String userId
    );

    @POST("profiles")
    Call<UserProfile> createProfile(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Header("Prefer") String prefer,
            @Body UserProfile profile
    );

    @PATCH("profiles")
    Call<Void> updateProfile(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("id") String userId,
            @Body Map<String, Object> updates
    );

    // === FAVORITE TRACKS ===

    @GET("favorite_tracks")
    Call<List<FavoriteTrack>> getFavoriteTracks(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("user_id") String userId,
            @Query("order") String order
    );

    @POST("favorite_tracks")
    Call<FavoriteTrack> addFavoriteTrack(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Header("Prefer") String prefer,
            @Body FavoriteTrack track
    );

    @DELETE("favorite_tracks")
    Call<Void> removeFavoriteTrack(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("spotify_track_id") String spotifyTrackId,
            @Query("user_id") String userId
    );

    @GET("favorite_tracks")
    Call<List<FavoriteTrack>> checkFavoriteTrack(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("spotify_track_id") String spotifyTrackId,
            @Query("user_id") String userId
    );

    // === USER PLAYLISTS ===

    @GET("user_playlists")
    Call<List<UserPlaylist>> getUserPlaylists(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("user_id") String userId,
            @Query("order") String order
    );

    @POST("user_playlists")
    Call<UserPlaylist> createPlaylist(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Header("Prefer") String prefer,
            @Body UserPlaylist playlist
    );

    @DELETE("user_playlists")
    Call<Void> deletePlaylist(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("id") String playlistId
    );

    // === PLAYLIST TRACKS ===

    @GET("playlist_tracks")
    Call<List<UserPlaylist.PlaylistTrack>> getPlaylistTracks(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("playlist_id") String playlistId,
            @Query("order") String order
    );

    @POST("playlist_tracks")
    Call<UserPlaylist.PlaylistTrack> addPlaylistTrack(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Header("Prefer") String prefer,
            @Body UserPlaylist.PlaylistTrack track
    );

    @DELETE("playlist_tracks")
    Call<Void> removePlaylistTrack(
            @Header("Authorization") String authHeader,
            @Header("apikey") String apiKey,
            @Query("id") String trackId
    );
}
