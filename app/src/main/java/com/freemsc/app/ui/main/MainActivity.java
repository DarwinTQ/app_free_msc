package com.freemsc.app.ui.main;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.freemsc.app.R;
import com.freemsc.app.data.model.PlaybackState;
import com.freemsc.app.ui.auth.LoginActivity;
import com.freemsc.app.ui.home.HomeFragment;
import com.freemsc.app.ui.library.LibraryFragment;
import com.freemsc.app.ui.player.PlayerBottomSheetFragment;
import com.freemsc.app.ui.player.PlayerManager;
import com.freemsc.app.ui.profile.ProfileFragment;
import com.freemsc.app.ui.search.SearchFragment;
import com.freemsc.app.util.Constants;
import com.freemsc.app.util.TokenManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity implements PlayerManager.PlaybackListener {

    private static final String TAG = "MainActivity";

    private BottomNavigationView bottomNavigation;
    private MaterialCardView miniPlayerCard;
    private ImageView miniPlayerImage;
    private TextView miniPlayerTitle;
    private TextView miniPlayerArtist;
    private ImageView miniPlayerPlayPause;
    private View miniPlayerContainer;

    private PlayerManager playerManager;
    private PlayerBottomSheetFragment playerBottomSheet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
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

            handleSpotifyRedirect(getIntent());
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleSpotifyRedirect(intent);
    }

    private void handleSpotifyRedirect(Intent intent) {
        if (intent == null || intent.getData() == null) return;

        Uri data = intent.getData();
        if (!"freemsc".equals(data.getScheme()) || !"callback".equals(data.getHost())) return;

        String code = data.getQueryParameter("code");
        if (code == null || code.isEmpty()) {
            Log.e(TAG, "Spotify auth error: " + data.getQueryParameter("error"));
            return;
        }

        String verifier = getSharedPreferences("spotify_pkce", MODE_PRIVATE)
                .getString("code_verifier", null);
        if (verifier == null) {
            Log.e(TAG, "No code verifier found");
            Toast.makeText(this, "Error: sesi\u00f3n expirada, intenta de nuevo", Toast.LENGTH_LONG).show();
            return;
        }

        exchangeSpotifyCode(code, verifier);
    }

    private void exchangeSpotifyCode(String code, String verifier) {
        Toast.makeText(this, "Conectando con Spotify...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                        .build();

                FormBody body = new FormBody.Builder()
                        .add("grant_type", "authorization_code")
                        .add("code", code)
                        .add("redirect_uri", Constants.SPOTIFY_REDIRECT_URI)
                        .add("client_id", Constants.SPOTIFY_CLIENT_ID)
                        .add("code_verifier", verifier)
                        .build();

                Request request = new Request.Builder()
                        .url(Constants.SPOTIFY_ACCOUNTS_BASE_URL + "api/token")
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .post(body)
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    String jsonStr = response.body() != null ? response.body().string() : "";
                    if (!response.isSuccessful()) {
                        Log.e(TAG, "Token exchange failed: " + jsonStr);
                        runOnUiThread(() -> Toast.makeText(this,
                                "Error al conectar Spotify: " + response.code(), Toast.LENGTH_LONG).show());
                        return;
                    }

                    JSONObject json = new JSONObject(jsonStr);
                    String accessToken = json.optString("access_token");
                    String refreshToken = json.optString("refresh_token");
                    long expiresIn = json.optLong("expires_in", 3600);

                    if (accessToken != null && !accessToken.isEmpty()) {
                        TokenManager tokenManager = new TokenManager(this);
                        tokenManager.saveSpotifyTokens(accessToken, refreshToken, expiresIn);
                        Log.d(TAG, "Spotify tokens saved successfully");
                    }

                    getSharedPreferences("spotify_pkce", MODE_PRIVATE)
                            .edit()
                            .remove("code_verifier")
                            .apply();

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Spotify conectado!", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Token exchange error", e);
                runOnUiThread(() -> Toast.makeText(this,
                        "Error de red: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_search) {
                fragment = new SearchFragment();
            } else if (id == R.id.nav_library) {
                fragment = new LibraryFragment();
            } else if (id == R.id.nav_profile) {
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
        try {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
            transaction.replace(R.id.main_container, fragment);
            transaction.commit();
        } catch (Exception e) {
            Log.e("MainActivity", "Error loading fragment", e);
        }
    }

    private void setupMiniPlayer() {
        if (miniPlayerCard == null) return;
        miniPlayerCard.setOnClickListener(v -> openPlayerBottomSheet());
        if (miniPlayerPlayPause != null) {
            miniPlayerPlayPause.setOnClickListener(v -> {
                playerManager.togglePlayPause();
                updateMiniPlayerPlayPauseIcon();
            });
        }
    }

    public void openPlayerBottomSheet() {
        try {
            if (playerManager.getCurrentTrack() != null) {
                if (playerBottomSheet == null) {
                    playerBottomSheet = new PlayerBottomSheetFragment();
                }
                if (!playerBottomSheet.isAdded()) {
                    playerBottomSheet.show(getSupportFragmentManager(), "player_bottom_sheet");
                }
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Error opening player sheet", e);
        }
    }

    @Override
    public void onPlaybackStateChanged(PlaybackState state) {
        try {
            updateMiniPlayer(state);
        } catch (Exception e) {
            Log.e("MainActivity", "Error updating player", e);
        }
    }

    private void updateMiniPlayer(PlaybackState state) {
        if (state.hasTrack()) {
            if (miniPlayerContainer != null) {
                miniPlayerContainer.setVisibility(View.VISIBLE);
            }
            if (miniPlayerTitle != null) {
                miniPlayerTitle.setText(state.getCurrentTrack().getName());
            }
            if (miniPlayerArtist != null) {
                miniPlayerArtist.setText(state.getCurrentTrack().getArtistName());
            }

            String imageUrl = state.getCurrentTrack().getImageUrl();
            if (imageUrl != null && miniPlayerImage != null) {
                com.bumptech.glide.Glide.with(this)
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_track)
                        .into(miniPlayerImage);
            }

            updateMiniPlayerPlayPauseIcon();
        } else {
            if (miniPlayerContainer != null) {
                miniPlayerContainer.setVisibility(View.GONE);
            }
        }
    }

    private void updateMiniPlayerPlayPauseIcon() {
        if (miniPlayerPlayPause == null) return;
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
        if (playerManager != null) {
            playerManager.removeListener(this);
        }
    }
}
