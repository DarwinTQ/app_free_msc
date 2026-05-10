package com.freemsc.app.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freemsc.app.R;
import com.freemsc.app.data.model.Album;
import com.freemsc.app.data.model.Playlist;
import com.freemsc.app.data.model.Track;

import java.util.List;

public class FeaturedAdapter extends RecyclerView.Adapter<FeaturedAdapter.ViewHolder> {

    private List<?> items;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Object item);
    }

    public FeaturedAdapter(List<?> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_featured_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Object item = items.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title;
        TextView subtitle;

        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.featured_image);
            title = itemView.findViewById(R.id.featured_title);
            subtitle = itemView.findViewById(R.id.featured_subtitle);
        }

        void bind(Object item, OnItemClickListener listener) {
            String imageUrl = null;
            String titleText = "";
            String subtitleText = "";

            if (item instanceof Track) {
                Track track = (Track) item;
                imageUrl = track.getImageUrl();
                titleText = track.getName();
                subtitleText = track.getArtistName();
            } else if (item instanceof Album) {
                Album album = (Album) item;
                imageUrl = album.getImageUrl();
                titleText = album.getName();
                subtitleText = album.getArtistName();
            } else if (item instanceof Playlist) {
                Playlist playlist = (Playlist) item;
                imageUrl = playlist.getImageUrl();
                titleText = playlist.getName();
                int trackCount = playlist.getTrackCount();
                subtitleText = trackCount + " canciones";
            }

            title.setText(titleText);
            subtitle.setText(subtitleText);

            if (imageUrl != null) {
                Glide.with(itemView.getContext())
                        .load(imageUrl)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_track)
                        .into(image);
            } else {
                image.setImageResource(R.drawable.placeholder_track);
            }

            itemView.setOnClickListener(v -> listener.onItemClick(item));
        }
    }
}
