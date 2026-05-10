package com.freemsc.app.ui.player;

import android.content.Context;

import com.freemsc.app.data.model.PlaybackState;
import com.freemsc.app.data.model.Track;

import java.util.ArrayList;
import java.util.List;

public class PlayerManager {

    private static PlayerManager instance;
    private final Context context;

    private PlaybackState playbackState;
    private List<Track> currentQueue;
    private int currentQueueIndex;

    private List<PlaybackListener> listeners;

    private PlayerManager(Context context) {
        this.context = context.getApplicationContext();
        this.playbackState = new PlaybackState();
        this.currentQueue = new ArrayList<>();
        this.currentQueueIndex = -1;
        this.listeners = new ArrayList<>();
    }

    public static synchronized PlayerManager getInstance(Context context) {
        if (instance == null) {
            instance = new PlayerManager(context);
        }
        return instance;
    }

    public void playTrack(Track track) {
        playbackState.setCurrentTrack(track);
        playbackState.setPlaying(true);
        playbackState.setCurrentPosition(0);
        playbackState.setTotalDuration(track.getDurationMs());
        notifyListeners();
    }

    public void playTrackInQueue(List<Track> queue, int index) {
        this.currentQueue = new ArrayList<>(queue);
        this.currentQueueIndex = index;
        if (index >= 0 && index < queue.size()) {
            playTrack(queue.get(index));
        }
    }

    public void togglePlayPause() {
        if (playbackState.hasTrack()) {
            playbackState.setPlaying(!playbackState.isPlaying());
            notifyListeners();
        }
    }

    public void playNext() {
        if (currentQueue.isEmpty() || currentQueueIndex < 0) return;
        int nextIndex = (currentQueueIndex + 1) % currentQueue.size();
        currentQueueIndex = nextIndex;
        playTrack(currentQueue.get(nextIndex));
    }

    public void playPrevious() {
        if (currentQueue.isEmpty() || currentQueueIndex < 0) return;
        int prevIndex = (currentQueueIndex - 1 + currentQueue.size()) % currentQueue.size();
        currentQueueIndex = prevIndex;
        playTrack(currentQueue.get(prevIndex));
    }

    public void seekTo(long position) {
        if (playbackState.hasTrack()) {
            playbackState.setCurrentPosition(position);
            notifyListeners();
        }
    }

    public void stop() {
        playbackState.setCurrentTrack(null);
        playbackState.setPlaying(false);
        playbackState.setCurrentPosition(0);
        playbackState.setTotalDuration(0);
        notifyListeners();
    }

    public PlaybackState getPlaybackState() {
        return playbackState;
    }

    public boolean isPlaying() {
        return playbackState.isPlaying();
    }

    public Track getCurrentTrack() {
        return playbackState.getCurrentTrack();
    }

    public void addListener(PlaybackListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(PlaybackListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (PlaybackListener listener : listeners) {
            listener.onPlaybackStateChanged(playbackState);
        }
    }

    public interface PlaybackListener {
        void onPlaybackStateChanged(PlaybackState state);
    }
}
