package com.freemsc.app.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.Date;
import java.util.List;

public class Album {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("artists")
    private List<Artist> artists;

    @SerializedName("images")
    private List<Image> images;

    @SerializedName("release_date")
    private String releaseDate;

    @SerializedName("total_tracks")
    private int totalTracks;

    @SerializedName("album_type")
    private String albumType;

    @SerializedName("uri")
    private String uri;

    @SerializedName("external_urls")
    private Track.ExternalUrls externalUrls;

    @SerializedName("label")
    private String label;

    @SerializedName("popularity")
    private int popularity;

    @SerializedName("tracks")
    private TrackList tracks;

    @SerializedName("genres")
    private List<String> genres;

    public String getId() { return id; }
    public String getName() { return name; }
    public List<Artist> getArtists() { return artists; }
    public List<Image> getImages() { return images; }
    public String getReleaseDate() { return releaseDate; }
    public int getTotalTracks() { return totalTracks; }
    public String getAlbumType() { return albumType; }
    public String getUri() { return uri; }
    public Track.ExternalUrls getExternalUrls() { return externalUrls; }
    public String getLabel() { return label; }
    public int getPopularity() { return popularity; }
    public TrackList getTracks() { return tracks; }
    public List<String> getGenres() { return genres; }

    public String getArtistName() {
        if (artists != null && !artists.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < artists.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(artists.get(i).getName());
            }
            return sb.toString();
        }
        return "Artista desconocido";
    }

    public String getImageUrl() {
        if (images != null && !images.isEmpty()) {
            return images.get(0).getUrl();
        }
        return null;
    }

    public String getReleaseYear() {
        if (releaseDate != null && releaseDate.length() >= 4) {
            return releaseDate.substring(0, 4);
        }
        return "";
    }

    public static class Image {
        @SerializedName("url")
        private String url;

        @SerializedName("height")
        private int height;

        @SerializedName("width")
        private int width;

        public String getUrl() { return url; }
        public int getHeight() { return height; }
        public int getWidth() { return width; }
    }

    public static class TrackList {
        @SerializedName("items")
        private List<Track> items;

        @SerializedName("total")
        private int total;

        public List<Track> getItems() { return items; }
        public int getTotal() { return total; }
    }
}
