package com.freemsc.app.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.freemsc.app.R;
import com.freemsc.app.data.api.SpotifyPkceAuth;
import com.freemsc.app.data.model.UserProfile;
import com.freemsc.app.data.repository.AuthRepository;
import com.freemsc.app.data.repository.UserRepository;
import com.freemsc.app.ui.auth.LoginActivity;
import com.freemsc.app.util.Constants;
import com.freemsc.app.util.TokenManager;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileFragment extends Fragment {

    private TextView avatarText;
    private TextView nameText;
    private TextView emailText;
    private TextView statFavorites;
    private TextView statPlaylists;
    private TextInputLayout nameEditLayout;
    private EditText nameEditInput;
    private Button saveNameButton;
    private Button logoutButton;
    private MaterialCardView spotifyCard;
    private TextView spotifyStatus;
    private TextView spotifyAction;
    private ImageView spotifyIcon;

    private AuthRepository authRepository;
    private UserRepository userRepository;
    private UserProfile currentProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authRepository = new AuthRepository(requireContext());
        userRepository = new UserRepository(requireContext());

        avatarText = view.findViewById(R.id.profile_avatar);
        nameText = view.findViewById(R.id.profile_name);
        emailText = view.findViewById(R.id.profile_email);
        statFavorites = view.findViewById(R.id.profile_stat_favorites);
        statPlaylists = view.findViewById(R.id.profile_stat_playlists);
        nameEditLayout = view.findViewById(R.id.profile_name_edit_layout);
        nameEditInput = view.findViewById(R.id.profile_name_input);
        saveNameButton = view.findViewById(R.id.profile_save_name);
        logoutButton = view.findViewById(R.id.profile_logout);
        spotifyCard = view.findViewById(R.id.profile_spotify_card);
        spotifyStatus = view.findViewById(R.id.profile_spotify_status);
        spotifyAction = view.findViewById(R.id.profile_spotify_action);
        spotifyIcon = view.findViewById(R.id.profile_spotify_icon);

        setupClickListeners();
        loadProfile();
    }

    @Override
    public void onResume() {
        super.onResume();
        updateSpotifyStatus();
    }

    private void setupClickListeners() {
        View editIcon = requireView().findViewById(R.id.profile_edit_name);
        editIcon.setOnClickListener(v -> toggleNameEdit(true));

        saveNameButton.setOnClickListener(v -> saveName());

        logoutButton.setOnClickListener(v -> showLogoutConfirm());

        spotifyCard.setOnClickListener(v -> onSpotifyClick());
    }

    private void updateSpotifyStatus() {
        TokenManager tm = new TokenManager(requireContext());
        if (tm.hasSpotifyToken() && !tm.isSpotifyTokenExpired()) {
            spotifyStatus.setText(R.string.spotify_connected);
            spotifyAction.setText(R.string.disconnect);
            spotifyAction.setTextColor(getResources().getColor(R.color.error, null));
        } else {
            spotifyStatus.setText(R.string.spotify_not_connected);
            spotifyAction.setText(R.string.connect);
            spotifyAction.setTextColor(getResources().getColor(R.color.spotifyGreen, null));
        }
    }

    private void onSpotifyClick() {
        TokenManager tm = new TokenManager(requireContext());
        if (tm.hasSpotifyToken() && !tm.isSpotifyTokenExpired()) {
            tm.clearSpotifyTokens();
            updateSpotifyStatus();
            Toast.makeText(requireContext(), "Spotify desconectado", Toast.LENGTH_SHORT).show();
            return;
        }

        String verifier = SpotifyPkceAuth.generateCodeVerifier();
        String challenge = SpotifyPkceAuth.generateCodeChallenge(verifier);

        requireContext().getSharedPreferences("spotify_pkce", android.content.Context.MODE_PRIVATE)
                .edit()
                .putString("code_verifier", verifier)
                .apply();

        String authUrl = SpotifyPkceAuth.buildAuthorizationUrl(
                Constants.SPOTIFY_CLIENT_ID,
                Constants.SPOTIFY_REDIRECT_URI,
                challenge
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(authUrl));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    private void loadProfile() {
        String userId = authRepository.getCurrentUserId();
        String email = authRepository.getTokenManager().getString("supabase_email", null);

        if (email != null) {
            emailText.setText(email);
        }

        if (userId != null) {
            userRepository.getProfile(userId, new UserRepository.RepositoryCallback<UserProfile>() {
                @Override
                public void onSuccess(UserProfile result) {
                    currentProfile = result;
                    updateUI();
                }

                @Override
                public void onError(String errorMessage) {
                    nameText.setText("Usuario");
                    avatarText.setText("U");
                }
            });

            userRepository.getFavoriteTracks(userId, new UserRepository.RepositoryCallback<java.util.List<com.freemsc.app.data.model.FavoriteTrack>>() {
                @Override
                public void onSuccess(java.util.List<com.freemsc.app.data.model.FavoriteTrack> result) {
                    statFavorites.setText(String.valueOf(result.size()));
                }

                @Override
                public void onError(String errorMessage) {
                    statFavorites.setText("0");
                }
            });
        }
    }

    private void updateUI() {
        if (currentProfile != null) {
            nameText.setText(currentProfile.getFullName() != null ? currentProfile.getFullName() : "Usuario");
            avatarText.setText(currentProfile.getInitials());
            if (currentProfile.getEmail() != null) {
                emailText.setText(currentProfile.getEmail());
            }
        }
    }

    private void toggleNameEdit(boolean show) {
        nameEditLayout.setVisibility(show ? View.VISIBLE : View.GONE);
        saveNameButton.setVisibility(show ? View.VISIBLE : View.GONE);

        if (show && currentProfile != null) {
            nameEditInput.setText(currentProfile.getFullName());
            nameEditInput.requestFocus();
        }
    }

    private void saveName() {
        String newName = nameEditInput.getText().toString().trim();
        if (newName.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.invalid_name), Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = authRepository.getCurrentUserId();
        if (userId == null) return;

        saveNameButton.setEnabled(false);

        userRepository.updateProfileName(userId, newName, new UserRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (currentProfile != null) {
                    currentProfile.setFullName(newName);
                }
                updateUI();
                toggleNameEdit(false);
                saveNameButton.setEnabled(true);
                Toast.makeText(requireContext(), "Nombre actualizado", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String errorMessage) {
                saveNameButton.setEnabled(true);
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLogoutConfirm() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Cerrar sesión")
                .setMessage(getString(R.string.profile_logout_confirm))
                .setPositiveButton(getString(R.string.confirm), (dialog, which) -> logout())
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void logout() {
        authRepository.logout();

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
