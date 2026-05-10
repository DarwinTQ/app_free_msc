package com.freemsc.app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.freemsc.app.R;
import com.freemsc.app.data.model.Album;
import com.freemsc.app.data.model.Playlist;
import com.freemsc.app.data.model.Track;
import com.freemsc.app.data.repository.AuthRepository;
import com.freemsc.app.data.repository.SpotifyRepository;

import java.util.List;

public class HomeFragment extends Fragment {

    private SwipeRefreshLayout swipeRefresh;
    private View loadingContainer;
    private ShimmerFrameLayout shimmer;
    private View contentContainer;
    private View errorContainer;
    private TextView errorText;
    private Button retryButton;
    private TextView greetingText;

    private RecyclerView trendingList;
    private RecyclerView albumsList;
    private RecyclerView playlistsList;

    private SpotifyRepository spotifyRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spotifyRepository = new SpotifyRepository(requireContext());

        greetingText = view.findViewById(R.id.home_greeting);
        swipeRefresh = view.findViewById(R.id.home_swipe_refresh);
        loadingContainer = view.findViewById(R.id.home_loading_container);
        shimmer = view.findViewById(R.id.home_shimmer);
        contentContainer = view.findViewById(R.id.home_content);
        errorContainer = view.findViewById(R.id.home_error_container);
        errorText = view.findViewById(R.id.home_error_text);
        retryButton = view.findViewById(R.id.home_retry_button);

        trendingList = view.findViewById(R.id.home_trending_list);
        albumsList = view.findViewById(R.id.home_albums_list);
        playlistsList = view.findViewById(R.id.home_playlists_list);

        trendingList.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        albumsList.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        playlistsList.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        setupGreeting();
        setupListeners();
        loadData();
    }

    private void setupGreeting() {
        AuthRepository authRepository = new AuthRepository(requireContext());
        String userId = authRepository.getCurrentUserId();
        greetingText.setText(String.format(getString(R.string.home_greeting),
                userId != null ? "Usuario" : "Invitado"));
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(this::loadData);
        retryButton.setOnClickListener(v -> loadData());
    }

    private void loadData() {
        showLoading();

        spotifyRepository.getNewReleases(10, new SpotifyRepository.RepositoryCallback<List<Album>>() {
            @Override
            public void onSuccess(List<Album> result) {
                if (!result.isEmpty()) {
                    albumsList.setAdapter(new FeaturedAdapter(result, album -> {
                    }));
                }
                loadTrending();
            }

            @Override
            public void onError(String errorMessage) {
                loadTrending();
            }
        });

        spotifyRepository.getFeaturedPlaylists(10, new SpotifyRepository.RepositoryCallback<List<Playlist>>() {
            @Override
            public void onSuccess(List<Playlist> result) {
                if (!result.isEmpty()) {
                    playlistsList.setAdapter(new FeaturedAdapter(result, playlist -> {
                    }));
                }
                checkDone();
            }

            @Override
            public void onError(String errorMessage) {
                checkDone();
            }
        });
    }

    private int pendingCalls = 0;

    private void loadTrending() {
        pendingCalls++;
        spotifyRepository.getRecommendations(null, "pop,rock,electronic", null, 10,
                new SpotifyRepository.RepositoryCallback<List<Track>>() {
                    @Override
                    public void onSuccess(List<Track> result) {
                        if (!result.isEmpty()) {
                            trendingList.setAdapter(new FeaturedAdapter(result, item -> {
                                if (getActivity() != null && item instanceof Track) {
                                    com.freemsc.app.ui.player.PlayerManager.getInstance(requireContext())
                                            .playTrack((Track) item);
                                }
                            }));
                        }
                        checkDone();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        checkDone();
                    }
                });
    }

    private void checkDone() {
        pendingCalls--;
        if (pendingCalls <= 0) {
            showContent();
        }
    }

    private void showLoading() {
        swipeRefresh.setRefreshing(false);
        loadingContainer.setVisibility(View.VISIBLE);
        shimmer.startShimmer();
        contentContainer.setVisibility(View.GONE);
        errorContainer.setVisibility(View.GONE);
    }

    private void showContent() {
        loadingContainer.setVisibility(View.GONE);
        shimmer.stopShimmer();
        contentContainer.setVisibility(View.VISIBLE);
        errorContainer.setVisibility(View.GONE);
    }

    private void showError(String message) {
        loadingContainer.setVisibility(View.GONE);
        shimmer.stopShimmer();
        contentContainer.setVisibility(View.GONE);
        errorContainer.setVisibility(View.VISIBLE);
        errorText.setText(message);
    }
}
