package com.freemsc.app.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.freemsc.app.R;
import com.freemsc.app.data.model.Album;
import com.freemsc.app.data.model.Artist;
import com.freemsc.app.data.model.SearchResponse;
import com.freemsc.app.data.model.Track;
import com.freemsc.app.data.repository.SpotifyRepository;
import com.freemsc.app.ui.player.PlayerManager;
import com.freemsc.app.util.Debouncer;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {

    private EditText searchInput;
    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private View emptyState;
    private View resultsContainer;
    private ProgressBar progressBar;

    private SpotifyRepository spotifyRepository;
    private Debouncer debouncer;
    private TrackAdapter trackAdapter;
    private AlbumAdapter albumAdapter;
    private ArtistAdapter artistAdapter;

    private String currentQuery = "";
    private int currentTab = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spotifyRepository = new SpotifyRepository(requireContext());
        debouncer = new Debouncer(500);

        searchInput = view.findViewById(R.id.search_input);
        tabLayout = view.findViewById(R.id.search_tabs);
        recyclerView = view.findViewById(R.id.search_recycler);
        emptyState = view.findViewById(R.id.search_empty);
        resultsContainer = view.findViewById(R.id.search_results);
        progressBar = view.findViewById(R.id.search_progress);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        trackAdapter = new TrackAdapter(new ArrayList<>(), new TrackAdapter.OnTrackActionListener() {
            @Override
            public void onPlay(Track track) {
                PlayerManager.getInstance(requireContext()).playTrack(track);
            }

            @Override
            public void onFavorite(Track track, boolean isFavorite) {
            }
        });

        albumAdapter = new AlbumAdapter(new ArrayList<>(), album -> {
        });

        artistAdapter = new ArtistAdapter(new ArrayList<>(), artist -> {
        });

        setupSearchInput();
        setupTabs();

        recyclerView.setAdapter(trackAdapter);
    }

    private void setupSearchInput() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                debouncer.debounce(() -> {
                    String query = s.toString().trim();
                    if (query.length() >= 2) {
                        currentQuery = query;
                        performSearch(query, currentTab);
                    } else {
                        showEmptyState();
                    }
                });
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                if (currentQuery.length() >= 2) {
                    performSearch(currentQuery, currentTab);
                }
                switchAdapter(currentTab);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void switchAdapter(int tab) {
        switch (tab) {
            case 0:
                recyclerView.setAdapter(trackAdapter);
                break;
            case 1:
                recyclerView.setAdapter(albumAdapter);
                break;
            case 2:
                recyclerView.setAdapter(artistAdapter);
                break;
        }
    }

    private void performSearch(String query, int tab) {
        showLoading();

        String types;
        switch (tab) {
            case 0: types = "track"; break;
            case 1: types = "album"; break;
            case 2: types = "artist"; break;
            default: types = "track,album,artist"; break;
        }

        spotifyRepository.search(query, types, 20, 0, new SpotifyRepository.RepositoryCallback<SearchResponse>() {
            @Override
            public void onSuccess(SearchResponse result) {
                showResults();
                switch (tab) {
                    case 0:
                        List<Track> tracks = result.getTracks() != null
                                ? result.getTracks().getItems() : new ArrayList<>();
                        trackAdapter.updateData(tracks);
                        break;
                    case 1:
                        List<Album> albums = result.getAlbums() != null
                                ? result.getAlbums().getItems() : new ArrayList<>();
                        albumAdapter.updateData(albums);
                        break;
                    case 2:
                        List<Artist> artists = result.getArtists() != null
                                ? result.getArtists().getItems() : new ArrayList<>();
                        artistAdapter.updateData(artists);
                        break;
                }

                RecyclerView.Adapter currentAdapter = recyclerView.getAdapter();
                if (currentAdapter != null && currentAdapter.getItemCount() == 0) {
                    showEmptyState();
                }
            }

            @Override
            public void onError(String errorMessage) {
                showResults();
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                RecyclerView.Adapter currentAdapter = recyclerView.getAdapter();
                if (currentAdapter instanceof TrackAdapter) {
                    ((TrackAdapter) currentAdapter).updateData(new ArrayList<>());
                } else if (currentAdapter instanceof AlbumAdapter) {
                    ((AlbumAdapter) currentAdapter).updateData(new ArrayList<>());
                } else if (currentAdapter instanceof ArtistAdapter) {
                    ((ArtistAdapter) currentAdapter).updateData(new ArrayList<>());
                }
            }
        });
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        emptyState.setVisibility(View.GONE);
        resultsContainer.setVisibility(View.GONE);
    }

    private void showResults() {
        progressBar.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);
        resultsContainer.setVisibility(View.VISIBLE);
    }

    private void showEmptyState() {
        progressBar.setVisibility(View.GONE);
        emptyState.setVisibility(View.VISIBLE);
        resultsContainer.setVisibility(View.GONE);
    }
}
