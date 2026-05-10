package com.freemsc.app.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class UserPlaylist {

    @SerializedName("id")
    private String id;

    @SerializedName("user_id")
    private String userId;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("created_at")
    private String createdAt;

    private List<PlaylistTrack> tracks;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public List<PlaylistTrack> getTracks() { return tracks; }
    public void setTracks(List<PlaylistTrack> tracks) { this.tracks = tracks; }

    public int getTrackCount() {
        return tracks != null ? tracks.size() : 0;
    }

    public static class PlaylistTrack {

        @SerializedName("id")
        private String id;

        @SerializedName("playlist_id")
        private String playlistId;

        @SerializedName("spotify_track_id")
        private String spotifyTrackId;

        @SerializedName("title")
        private String title;

        @SerializedName("artist")
        private String artist;

        @SerializedName("image_url")
        private String imageUrl;

        @SerializedName("created_at")
        private String createdAt;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getPlaylistId() { return playlistId; }
        public void setPlaylistId(String playlistId) { this.playlistId = playlistId; }

        public String getSpotifyTrackId() { return spotifyTrackId; }
        public void setSpotifyTrackId(String spotifyTrackId) { this.spotifyTrackId = spotifyTrackId; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getArtist() { return artist; }
        public void setArtist(String artist) { this.artist = artist; }

        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }
}
