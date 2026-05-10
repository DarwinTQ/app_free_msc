package com.freemsc.app.data.model;

public class PlaybackState {

    private Track currentTrack;
    private boolean isPlaying;
    private long currentPosition;
    private long totalDuration;

    public PlaybackState() {
        this.isPlaying = false;
        this.currentPosition = 0;
        this.totalDuration = 0;
    }

    public PlaybackState(Track currentTrack, boolean isPlaying, long currentPosition, long totalDuration) {
        this.currentTrack = currentTrack;
        this.isPlaying = isPlaying;
        this.currentPosition = currentPosition;
        this.totalDuration = totalDuration;
    }

    public Track getCurrentTrack() { return currentTrack; }
    public void setCurrentTrack(Track currentTrack) { this.currentTrack = currentTrack; }

    public boolean isPlaying() { return isPlaying; }
    public void setPlaying(boolean playing) { isPlaying = playing; }

    public long getCurrentPosition() { return currentPosition; }
    public void setCurrentPosition(long currentPosition) { this.currentPosition = currentPosition; }

    public long getTotalDuration() { return totalDuration; }
    public void setTotalDuration(long totalDuration) { this.totalDuration = totalDuration; }

    public boolean hasTrack() {
        return currentTrack != null;
    }

    public int getProgressPercent() {
        if (totalDuration <= 0) return 0;
        return (int) ((currentPosition * 100) / totalDuration);
    }
}
