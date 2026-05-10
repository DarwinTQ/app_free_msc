package com.freemsc.app.ui.search;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freemsc.app.R;
import com.freemsc.app.data.model.Track;

import java.util.ArrayList;
import java.util.List;

public class TrackAdapter extends ListAdapter<Track, TrackAdapter.ViewHolder> {

    private List<Track> trackList;
    private final OnTrackActionListener listener;

    public interface OnTrackActionListener {
        void onPlay(Track track);
        void onFavorite(Track track, boolean isFavorite);
    }

    public TrackAdapter(List<Track> tracks, OnTrackActionListener listener) {
        super(new DiffUtil.ItemCallback<Track>() {
            @Override
            public boolean areItemsTheSame(@NonNull Track oldItem, @NonNull Track newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Track oldItem, @NonNull Track newItem) {
                return oldItem.getId().equals(newItem.getId());
            }
        });
        this.trackList = tracks != null ? tracks : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Track> newList) {
        trackList = newList != null ? newList : new ArrayList<>();
        submitList(new ArrayList<>(trackList));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_track, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Track track = trackList.get(position);
        holder.bind(track, listener);
    }

    @Override
    public int getItemCount() {
        return trackList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title;
        TextView artist;
        TextView duration;
        ImageView favoriteButton;
        ImageView playButton;

        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.track_image);
            title = itemView.findViewById(R.id.track_title);
            artist = itemView.findViewById(R.id.track_artist);
            duration = itemView.findViewById(R.id.track_duration);
            favoriteButton = itemView.findViewById(R.id.track_favorite);
            playButton = itemView.findViewById(R.id.track_play);
        }

        void bind(Track track, OnTrackActionListener listener) {
            title.setText(track.getName());
            artist.setText(track.getArtistName());
            duration.setText(track.getFormattedDuration());

            String imageUrl = track.getImageUrl();
            if (imageUrl != null) {
                Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_track)
                        .into(image);
            } else {
                image.setImageResource(R.drawable.placeholder_track);
            }

            playButton.setOnClickListener(v -> listener.onPlay(track));
            favoriteButton.setOnClickListener(v -> listener.onFavorite(track, false));

            itemView.setOnClickListener(v -> listener.onPlay(track));
        }
    }
}
