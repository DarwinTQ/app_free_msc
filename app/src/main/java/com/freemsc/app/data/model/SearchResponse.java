package com.freemsc.app.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SearchResponse {

    @SerializedName("tracks")
    private Tracks tracks;

    @SerializedName("albums")
    private Albums albums;

    @SerializedName("artists")
    private Artists artists;

    @SerializedName("playlists")
    private Playlists playlists;

    public Tracks getTracks() { return tracks; }
    public Albums getAlbums() { return albums; }
    public Artists getArtists() { return artists; }
    public Playlists getPlaylists() { return playlists; }

    public static class Tracks {
        @SerializedName("href")
        private String href;

        @SerializedName("items")
        private List<Track> items;

        @SerializedName("limit")
        private int limit;

        @SerializedName("next")
        private String next;

        @SerializedName("offset")
        private int offset;

        @SerializedName("total")
        private int total;

        public String getHref() { return href; }
        public List<Track> getItems() { return items; }
        public int getLimit() { return limit; }
        public String getNext() { return next; }
        public int getOffset() { return offset; }
        public int getTotal() { return total; }
    }

    public static class Albums {
        @SerializedName("href")
        private String href;

        @SerializedName("items")
        private List<Album> items;

        @SerializedName("limit")
        private int limit;

        @SerializedName("next")
        private String next;

        @SerializedName("offset")
        private int offset;

        @SerializedName("total")
        private int total;

        public String getHref() { return href; }
        public List<Album> getItems() { return items; }
        public int getLimit() { return limit; }
        public String getNext() { return next; }
        public int getOffset() { return offset; }
        public int getTotal() { return total; }
    }

    public static class Artists {
        @SerializedName("href")
        private String href;

        @SerializedName("items")
        private List<Artist> items;

        @SerializedName("limit")
        private int limit;

        @SerializedName("next")
        private String next;

        @SerializedName("offset")
        private int offset;

        @SerializedName("total")
        private int total;

        public String getHref() { return href; }
        public List<Artist> getItems() { return items; }
        public int getLimit() { return limit; }
        public String getNext() { return next; }
        public int getOffset() { return offset; }
        public int getTotal() { return total; }
    }

    public static class Playlists {
        @SerializedName("href")
        private String href;

        @SerializedName("items")
        private List<Playlist> items;

        @SerializedName("limit")
        private int limit;

        @SerializedName("next")
        private String next;

        @SerializedName("offset")
        private int offset;

        @SerializedName("total")
        private int total;

        public String getHref() { return href; }
        public List<Playlist> getItems() { return items; }
        public int getLimit() { return limit; }
        public String getNext() { return next; }
        public int getOffset() { return offset; }
        public int getTotal() { return total; }
    }
}
