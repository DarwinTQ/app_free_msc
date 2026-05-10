package com.freemsc.app.ui.library;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freemsc.app.R;
import com.freemsc.app.data.model.FavoriteTrack;

import java.util.ArrayList;
import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.ViewHolder> {

    private List<FavoriteTrack> tracks;
    private final OnFavoriteActionListener listener;

    public interface OnFavoriteActionListener {
        void onRemoveFavorite(FavoriteTrack track);
        void onPlay(FavoriteTrack track);
    }

    public FavoriteAdapter(List<FavoriteTrack> tracks, OnFavoriteActionListener listener) {
        this.tracks = tracks != null ? tracks : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<FavoriteTrack> newTracks) {
        this.tracks = newTracks != null ? newTracks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(tracks.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return tracks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title;
        TextView artist;
        ImageView removeButton;

        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.favorite_image);
            title = itemView.findViewById(R.id.favorite_title);
            artist = itemView.findViewById(R.id.favorite_artist);
            removeButton = itemView.findViewById(R.id.favorite_remove);
        }

        void bind(FavoriteTrack track, OnFavoriteActionListener listener) {
            title.setText(track.getTitle());
            artist.setText(track.getArtist());

            if (track.getImageUrl() != null) {
                Glide.with(itemView.getContext())
                        .load(track.getImageUrl())
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_track)
                        .into(image);
            } else {
                image.setImageResource(R.drawable.placeholder_track);
            }

            removeButton.setOnClickListener(v -> listener.onRemoveFavorite(track));
            itemView.setOnClickListener(v -> listener.onPlay(track));
        }
    }
}
