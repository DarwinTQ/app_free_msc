package com.freemsc.app.ui.player;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.freemsc.app.R;
import com.freemsc.app.data.model.PlaybackState;

public class MiniPlayerView extends FrameLayout implements PlayerManager.PlaybackListener {

    private ImageView trackImage;
    private TextView trackTitle;
    private TextView trackArtist;
    private ImageView playPauseButton;

    private PlayerManager playerManager;

    public MiniPlayerView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public MiniPlayerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public MiniPlayerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.layout_mini_player, this, true);
        setVisibility(GONE);

        trackImage = findViewById(R.id.mini_player_image);
        trackTitle = findViewById(R.id.mini_player_title);
        trackArtist = findViewById(R.id.mini_player_artist);
        playPauseButton = findViewById(R.id.mini_player_play_pause);

        playerManager = PlayerManager.getInstance(context);
        playerManager.addListener(this);

        playPauseButton.setOnClickListener(v -> {
            playerManager.togglePlayPause();
            updatePlayPauseIcon();
        });

        setOnClickListener(v -> {
            if (getContext() instanceof com.freemsc.app.ui.main.MainActivity) {
                ((com.freemsc.app.ui.main.MainActivity) getContext()).openPlayerBottomSheet();
            }
        });
    }

    @Override
    public void onPlaybackStateChanged(PlaybackState state) {
        if (state.hasTrack()) {
            setVisibility(VISIBLE);
            trackTitle.setText(state.getCurrentTrack().getName());
            trackArtist.setText(state.getCurrentTrack().getArtistName());

            String imageUrl = state.getCurrentTrack().getImageUrl();
            if (imageUrl != null) {
                Glide.with(getContext())
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_track)
                        .into(trackImage);
            }

            updatePlayPauseIcon();
        } else {
            setVisibility(GONE);
        }
    }

    private void updatePlayPauseIcon() {
        if (playerManager.isPlaying()) {
            playPauseButton.setImageResource(R.drawable.ic_pause);
        } else {
            playPauseButton.setImageResource(R.drawable.ic_play);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        playerManager.removeListener(this);
    }
}
