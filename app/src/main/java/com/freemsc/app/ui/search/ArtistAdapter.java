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
import com.freemsc.app.data.model.Artist;

import java.util.ArrayList;
import java.util.List;

public class ArtistAdapter extends ListAdapter<Artist, ArtistAdapter.ViewHolder> {

    private List<Artist> artistList;
    private final OnArtistClickListener listener;

    public interface OnArtistClickListener {
        void onArtistClick(Artist artist);
    }

    public ArtistAdapter(List<Artist> artists, OnArtistClickListener listener) {
        super(new DiffUtil.ItemCallback<Artist>() {
            @Override
            public boolean areItemsTheSame(@NonNull Artist oldItem, @NonNull Artist newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Artist oldItem, @NonNull Artist newItem) {
                return oldItem.getId().equals(newItem.getId());
            }
        });
        this.artistList = artists != null ? artists : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Artist> newList) {
        artistList = newList != null ? newList : new ArrayList<>();
        submitList(new ArrayList<>(artistList));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_artist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(artistList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return artistList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name;

        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.artist_image);
            name = itemView.findViewById(R.id.artist_name);
        }

        void bind(Artist artist, OnArtistClickListener listener) {
            name.setText(artist.getName());

            String imageUrl = artist.getImageUrl();
            if (imageUrl != null) {
                Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_artist)
                        .circleCrop()
                        .into(image);
            } else {
                image.setImageResource(R.drawable.placeholder_artist);
            }

            itemView.setOnClickListener(v -> listener.onArtistClick(artist));
        }
    }
}
