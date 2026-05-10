package com.freemsc.app.ui.player;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.freemsc.app.R;
import com.freemsc.app.data.model.PlaybackState;
import com.freemsc.app.data.model.Track;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.slider.Slider;

public class PlayerBottomSheetFragment extends BottomSheetDialogFragment
        implements PlayerManager.PlaybackListener {

    private ImageView coverImage;
    private TextView trackTitle;
    private TextView trackArtist;
    private ImageView favoriteButton;
    private Slider progressSlider;
    private TextView currentTime;
    private TextView totalTime;
    private ImageView previousButton;
    private ImageView playPauseButton;
    private ImageView nextButton;
    private View playContainer;
    private TextView spotifyMessage;

    private PlayerManager playerManager;
    private Handler progressHandler;
    private Runnable progressRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_player_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        playerManager = PlayerManager.getInstance(requireContext());
        playerManager.addListener(this);

        coverImage = view.findViewById(R.id.player_cover);
        trackTitle = view.findViewById(R.id.player_track_title);
        trackArtist = view.findViewById(R.id.player_track_artist);
        favoriteButton = view.findViewById(R.id.player_favorite);
        progressSlider = view.findViewById(R.id.player_progress);
        currentTime = view.findViewById(R.id.player_current_time);
        totalTime = view.findViewById(R.id.player_total_time);
        previousButton = view.findViewById(R.id.player_previous);
        playPauseButton = view.findViewById(R.id.player_play_pause);
        nextButton = view.findViewById(R.id.player_next);
        playContainer = view.findViewById(R.id.player_play_container);
        spotifyMessage = view.findViewById(R.id.player_spotify_message);

        progressHandler = new Handler();

        setupListeners();
        updateUI(playerManager.getPlaybackState());
    }

    private void setupListeners() {
        playContainer.setOnClickListener(v -> {
            playerManager.togglePlayPause();
            updatePlayPauseIcon();
        });

        playPauseButton.setOnClickListener(v -> {
            playerManager.togglePlayPause();
            updatePlayPauseIcon();
        });

        previousButton.setOnClickListener(v -> playerManager.playPrevious());
        nextButton.setOnClickListener(v -> playerManager.playNext());

        progressSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                playerManager.seekTo((long) value);
            }
        });

        favoriteButton.setOnClickListener(v -> {
        });
    }

    @Override
    public void onPlaybackStateChanged(PlaybackState state) {
        updateUI(state);
    }

    private void updateUI(PlaybackState state) {
        if (!state.hasTrack()) {
            dismiss();
            return;
        }

        Track track = state.getCurrentTrack();
        trackTitle.setText(track.getName());
        trackArtist.setText(track.getArtistName());

        String imageUrl = track.getImageUrl();
        if (imageUrl != null) {
            Glide.with(requireContext())
                    .load(imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.placeholder_track)
                    .into(coverImage);
        }

        progressSlider.setValueTo(track.getDurationMs());
        progressSlider.setValue(state.getCurrentPosition());
        totalTime.setText(formatDuration(track.getDurationMs()));
        currentTime.setText(formatDuration(state.getCurrentPosition()));

        updatePlayPauseIcon();

        boolean hasPreview = track.getPreviewUrl() != null;
        spotifyMessage.setVisibility(hasPreview ? View.GONE : View.VISIBLE);

        startProgressUpdates();
    }

    private void updatePlayPauseIcon() {
        if (playerManager.isPlaying()) {
            playPauseButton.setImageResource(R.drawable.ic_pause);
        } else {
            playPauseButton.setImageResource(R.drawable.ic_play);
        }
    }

    private void startProgressUpdates() {
        progressHandler.removeCallbacks(progressRunnable);
        progressRunnable = new Runnable() {
            @Override
            public void run() {
                PlaybackState state = playerManager.getPlaybackState();
                if (state.isPlaying()) {
                    long newPosition = state.getCurrentPosition() + 1000;
                    if (newPosition <= state.getTotalDuration()) {
                        state.setCurrentPosition(newPosition);
                        progressSlider.setValue(newPosition);
                        currentTime.setText(formatDuration(newPosition));
                    }
                    progressHandler.postDelayed(this, 1000);
                }
            }
        };
        progressHandler.postDelayed(progressRunnable, 1000);
    }

    private String formatDuration(long ms) {
        long totalSeconds = ms / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        playerManager.removeListener(this);
        progressHandler.removeCallbacks(progressRunnable);
    }
}
