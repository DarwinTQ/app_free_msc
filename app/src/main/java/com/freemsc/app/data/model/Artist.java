package com.freemsc.app.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Artist {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("images")
    private List<Album.Image> images;

    @SerializedName("genres")
    private List<String> genres;

    @SerializedName("popularity")
    private int popularity;

    @SerializedName("followers")
    private Followers followers;

    @SerializedName("uri")
    private String uri;

    @SerializedName("external_urls")
    private Track.ExternalUrls externalUrls;

    @SerializedName("type")
    private String type;

    public String getId() { return id; }
    public String getName() { return name; }
    public List<Album.Image> getImages() { return images; }
    public List<String> getGenres() { return genres; }
    public int getPopularity() { return popularity; }
    public Followers getFollowers() { return followers; }
    public String getUri() { return uri; }
    public Track.ExternalUrls getExternalUrls() { return externalUrls; }
    public String getType() { return type; }

    public String getImageUrl() {
        if (images != null && !images.isEmpty()) {
            return images.get(0).getUrl();
        }
        return null;
    }

    public String getFormattedFollowers() {
        if (followers == null) return "";
        long count = followers.getTotal();
        if (count >= 1_000_000) {
            return String.format("%.1fM", count / 1_000_000.0);
        } else if (count >= 1_000) {
            return String.format("%.1fK", count / 1_000.0);
        }
        return String.valueOf(count);
    }

    public static class Followers {
        @SerializedName("href")
        private String href;

        @SerializedName("total")
        private long total;

        public String getHref() { return href; }
        public long getTotal() { return total; }
    }
}
