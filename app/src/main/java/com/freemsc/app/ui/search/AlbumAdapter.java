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
import com.freemsc.app.data.model.Album;

import java.util.ArrayList;
import java.util.List;

public class AlbumAdapter extends ListAdapter<Album, AlbumAdapter.ViewHolder> {

    private List<Album> albumList;
    private final OnAlbumClickListener listener;

    public interface OnAlbumClickListener {
        void onAlbumClick(Album album);
    }

    public AlbumAdapter(List<Album> albums, OnAlbumClickListener listener) {
        super(new DiffUtil.ItemCallback<Album>() {
            @Override
            public boolean areItemsTheSame(@NonNull Album oldItem, @NonNull Album newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Album oldItem, @NonNull Album newItem) {
                return oldItem.getId().equals(newItem.getId());
            }
        });
        this.albumList = albums != null ? albums : new ArrayList<>();
        this.listener = listener;
    }

    public void updateData(List<Album> newList) {
        albumList = newList != null ? newList : new ArrayList<>();
        submitList(new ArrayList<>(albumList));
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_album, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(albumList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return albumList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title;
        TextView artist;
        TextView info;

        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.album_image);
            title = itemView.findViewById(R.id.album_title);
            artist = itemView.findViewById(R.id.album_artist);
            info = itemView.findViewById(R.id.album_info);
        }

        void bind(Album album, OnAlbumClickListener listener) {
            title.setText(album.getName());
            artist.setText(album.getArtistName());
            info.setText(album.getAlbumType() + " · " + album.getTotalTracks() + " canciones · " + album.getReleaseYear());

            String imageUrl = album.getImageUrl();
            if (imageUrl != null) {
                Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_track)
                        .into(image);
            } else {
                image.setImageResource(R.drawable.placeholder_track);
            }

            itemView.setOnClickListener(v -> listener.onAlbumClick(album));
        }
    }
}
