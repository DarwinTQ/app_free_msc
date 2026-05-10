package com.freemsc.app.ui.library;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freemsc.app.R;
import com.freemsc.app.data.model.FavoriteTrack;
import com.freemsc.app.data.repository.AuthRepository;
import com.freemsc.app.data.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class LibraryFragment extends Fragment {

    private RecyclerView favoritesList;
    private View emptyState;
    private View errorContainer;
    private TextView errorText;
    private Button retryButton;
    private ProgressBar progressBar;

    private UserRepository userRepository;
    private AuthRepository authRepository;
    private FavoriteAdapter favoriteAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_library, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userRepository = new UserRepository(requireContext());
        authRepository = new AuthRepository(requireContext());

        favoritesList = view.findViewById(R.id.library_favorites_list);
        emptyState = view.findViewById(R.id.library_empty);
        errorContainer = view.findViewById(R.id.library_error);
        errorText = view.findViewById(R.id.library_error_text);
        retryButton = view.findViewById(R.id.library_retry);
        progressBar = view.findViewById(R.id.library_progress);

        favoritesList.setLayoutManager(new LinearLayoutManager(requireContext()));

        favoriteAdapter = new FavoriteAdapter(new ArrayList<>(), new FavoriteAdapter.OnFavoriteActionListener() {
            @Override
            public void onRemoveFavorite(FavoriteTrack track) {
                removeFavorite(track);
            }

            @Override
            public void onPlay(FavoriteTrack track) {
            }
        });

        favoritesList.setAdapter(favoriteAdapter);

        retryButton.setOnClickListener(v -> loadFavorites());
        loadFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        String userId = authRepository.getCurrentUserId();
        if (userId == null) {
            showError("Usuario no autenticado");
            return;
        }

        showLoading();

        userRepository.getFavoriteTracks(userId, new UserRepository.RepositoryCallback<List<FavoriteTrack>>() {
            @Override
            public void onSuccess(List<FavoriteTrack> result) {
                if (result.isEmpty()) {
                    showEmpty();
                } else {
                    showFavorites(result);
                }
            }

            @Override
            public void onError(String errorMessage) {
                showError(errorMessage);
            }
        });
    }

    private void removeFavorite(FavoriteTrack track) {
        String userId = authRepository.getCurrentUserId();
        if (userId == null) return;

        userRepository.removeFavoriteTrack(track.getSpotifyTrackId(), userId,
                new UserRepository.RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        loadFavorites();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        loadFavorites();
                    }
                });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        favoritesList.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
    }

    private void showFavorites(List<FavoriteTrack> tracks) {
        progressBar.setVisibility(View.GONE);
        favoritesList.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
        favoriteAdapter.updateData(tracks);
    }

    private void showEmpty() {
        progressBar.setVisibility(View.GONE);
        favoritesList.setVisibility(View.GONE);
        emptyState.setVisibility(View.VISIBLE);
        errorContainer.setVisibility(View.GONE);
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        favoritesList.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        errorContainer.setVisibility(View.VISIBLE);
        errorText.setText(message);
    }
}
