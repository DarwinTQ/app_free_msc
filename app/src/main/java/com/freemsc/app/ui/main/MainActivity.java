package com.freemsc.app.ui.main;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.freemsc.app.R;
import com.freemsc.app.data.model.PlaybackState;
import com.freemsc.app.data.model.Track;
import com.freemsc.app.ui.home.HomeFragment;
import com.freemsc.app.ui.library.LibraryFragment;
import com.freemsc.app.ui.player.MiniPlayerView;
import com.freemsc.app.ui.player.PlayerBottomSheetFragment;
import com.freemsc.app.ui.player.PlayerManager;
import com.freemsc.app.ui.profile.ProfileFragment;
import com.freemsc.app.ui.search.SearchFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity implements PlayerManager.PlaybackListener {

    private BottomNavigationView bottomNavigation;
    private MaterialCardView miniPlayerCard;
    private ImageView miniPlayerImage;
    private TextView miniPlayerTitle;
    private TextView miniPlayerArtist;
    private ImageView miniPlayerPlayPause;
    private View miniPlayerContainer;

    private PlayerManager playerManager;
    private PlayerBottomSheetFragment playerBottomSheet;

    private Fragment currentFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        playerManager = PlayerManager.getInstance(this);
        playerManager.addListener(this);

        bottomNavigation = findViewById(R.id.bottom_navigation);
        miniPlayerContainer = findViewById(R.id.mini_player_container);
        miniPlayerCard = findViewById(R.id.mini_player_card);
        miniPlayerImage = findViewById(R.id.mini_player_image);
        miniPlayerTitle = findViewById(R.id.mini_player_title);
        miniPlayerArtist = findViewById(R.id.mini_player_artist);
        miniPlayerPlayPause = findViewById(R.id.mini_player_play_pause);

        setupBottomNavigation();
        setupMiniPlayer();

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (itemId == R.id.nav_search) {
                fragment = new SearchFragment();
            } else if (itemId == R.id.nav_library) {
                fragment = new LibraryFragment();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        currentFragment = fragment;
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        transaction.replace(R.id.main_container, fragment);
        transaction.commit();
    }

    private void setupMiniPlayer() {
        miniPlayerCard.setOnClickListener(v -> openPlayerBottomSheet());
        miniPlayerPlayPause.setOnClickListener(v -> {
            playerManager.togglePlayPause();
            updateMiniPlayerPlayPauseIcon();
        });
    }

    public void openPlayerBottomSheet() {
        if (playerManager.getCurrentTrack() != null) {
            if (playerBottomSheet == null) {
                playerBottomSheet = new PlayerBottomSheetFragment();
            }
            if (!playerBottomSheet.isAdded()) {
                playerBottomSheet.show(getSupportFragmentManager(), "player_bottom_sheet");
            }
        }
    }

    @Override
    public void onPlaybackStateChanged(PlaybackState state) {
        updateMiniPlayer(state);
    }

    private void updateMiniPlayer(PlaybackState state) {
        if (state.hasTrack()) {
            miniPlayerContainer.setVisibility(View.VISIBLE);
            miniPlayerTitle.setText(state.getCurrentTrack().getName());
            miniPlayerArtist.setText(state.getCurrentTrack().getArtistName());

            String imageUrl = state.getCurrentTrack().getImageUrl();
            if (imageUrl != null) {
                com.bumptech.glide.Glide.with(this)
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_track)
                        .into(miniPlayerImage);
            }

            updateMiniPlayerPlayPauseIcon();
        } else {
            miniPlayerContainer.setVisibility(View.GONE);
        }
    }

    private void updateMiniPlayerPlayPauseIcon() {
        if (playerManager.isPlaying()) {
            miniPlayerPlayPause.setImageResource(R.drawable.ic_pause);
        } else {
            miniPlayerPlayPause.setImageResource(R.drawable.ic_play);
        }
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        playerManager.removeListener(this);
    }
}
