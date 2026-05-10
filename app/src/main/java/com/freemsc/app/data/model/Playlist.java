package com.freemsc.app.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Playlist {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("images")
    private List<Album.Image> images;

    @SerializedName("owner")
    private Owner owner;

    @SerializedName("public")
    private boolean isPublic;

    @SerializedName("collaborative")
    private boolean collaborative;

    @SerializedName("uri")
    private String uri;

    @SerializedName("tracks")
    private PlaylistTracks tracks;

    @SerializedName("external_urls")
    private Track.ExternalUrls externalUrls;

    @SerializedName("followers")
    private Artist.Followers followers;

    @SerializedName("snapshot_id")
    private String snapshotId;

    @SerializedName("type")
    private String type;

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<Album.Image> getImages() { return images; }
    public Owner getOwner() { return owner; }
    public boolean isPublic() { return isPublic; }
    public boolean isCollaborative() { return collaborative; }
    public String getUri() { return uri; }
    public PlaylistTracks getTracks() { return tracks; }
    public Track.ExternalUrls getExternalUrls() { return externalUrls; }
    public Artist.Followers getFollowers() { return followers; }
    public String getSnapshotId() { return snapshotId; }
    public String getType() { return type; }

    public String getImageUrl() {
        if (images != null && !images.isEmpty()) {
            return images.get(0).getUrl();
        }
        return null;
    }

    public int getTrackCount() {
        return tracks != null ? tracks.getTotal() : 0;
    }

    public static class Owner {
        @SerializedName("id")
        private String id;

        @SerializedName("display_name")
        private String displayName;

        @SerializedName("uri")
        private String uri;

        public String getId() { return id; }
        public String getDisplayName() { return displayName; }
        public String getUri() { return uri; }
    }

    public static class PlaylistTracks {
        @SerializedName("href")
        private String href;

        @SerializedName("total")
        private int total;

        @SerializedName("items")
        private List<PlaylistTrackItem> items;

        public String getHref() { return href; }
        public int getTotal() { return total; }
        public List<PlaylistTrackItem> getItems() { return items; }
    }

    public static class PlaylistTrackItem {
        @SerializedName("added_at")
        private String addedAt;

        @SerializedName("track")
        private Track track;

        public String getAddedAt() { return addedAt; }
        public Track getTrack() { return track; }
    }
}
