package com.freemsc.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.freemsc.app.R;
import com.freemsc.app.data.model.UserProfile;
import com.freemsc.app.data.repository.AuthRepository;
import com.freemsc.app.data.repository.UserRepository;
import com.freemsc.app.ui.auth.LoginActivity;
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

        setupClickListeners();
        loadProfile();
    }

    private void setupClickListeners() {
        View editIcon = requireView().findViewById(R.id.profile_edit_name);
        editIcon.setOnClickListener(v -> toggleNameEdit(true));

        saveNameButton.setOnClickListener(v -> saveName());

        logoutButton.setOnClickListener(v -> showLogoutConfirm());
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
