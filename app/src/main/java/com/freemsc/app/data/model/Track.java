package com.freemsc.app.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Track {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("artists")
    private List<Artist> artists;

    @SerializedName("album")
    private Album album;

    @SerializedName("duration_ms")
    private long durationMs;

    @SerializedName("preview_url")
    private String previewUrl;

    @SerializedName("external_urls")
    private ExternalUrls externalUrls;

    @SerializedName("uri")
    private String uri;

    @SerializedName("popularity")
    private int popularity;

    @SerializedName("track_number")
    private int trackNumber;

    @SerializedName("explicit")
    private boolean explicit;

    @SerializedName("disc_number")
    private int discNumber;

    public String getId() { return id; }
    public String getName() { return name; }
    public List<Artist> getArtists() { return artists; }
    public Album getAlbum() { return album; }
    public long getDurationMs() { return durationMs; }
    public String getPreviewUrl() { return previewUrl; }
    public ExternalUrls getExternalUrls() { return externalUrls; }
    public String getUri() { return uri; }
    public int getPopularity() { return popularity; }
    public int getTrackNumber() { return trackNumber; }
    public boolean isExplicit() { return explicit; }
    public int getDiscNumber() { return discNumber; }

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

    public String getAlbumName() {
        return album != null ? album.getName() : "Álbum desconocido";
    }

    public String getImageUrl() {
        if (album != null && album.getImages() != null && !album.getImages().isEmpty()) {
            return album.getImages().get(0).getUrl();
        }
        return null;
    }

    public String getFormattedDuration() {
        long totalSeconds = durationMs / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public static class ExternalUrls {
        @SerializedName("spotify")
        private String spotify;

        public String getSpotify() { return spotify; }
    }
}
