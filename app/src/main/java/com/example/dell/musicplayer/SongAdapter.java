package com.example.dell.musicplayer;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.dell.musicplayer.databinding.SongItemBinding;

public class SongAdapter extends ListAdapter<Song, SongAdapter.SongViewHolder> {
    private final OnSongClickListener listener;

    public interface OnSongClickListener {
        void onSongClick(int position);
    }

    protected SongAdapter(OnSongClickListener listener) {
        super(new DiffUtil.ItemCallback<Song>() {
            @Override
            public boolean areItemsTheSame(@NonNull Song oldItem, @NonNull Song newItem) {
                return oldItem.getPath().equals(newItem.getPath());
            }

            @Override
            public boolean areContentsTheSame(@NonNull Song oldItem, @NonNull Song newItem) {
                return oldItem.getTitle().equals(newItem.getTitle()) && 
                       oldItem.getArtist().equals(newItem.getArtist());
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SongViewHolder(SongItemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        holder.bind(getItem(position), listener, position);
    }

    static class SongViewHolder extends RecyclerView.ViewHolder {
        private final SongItemBinding binding;

        public SongViewHolder(SongItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Song song, OnSongClickListener listener, int position) {
            binding.tvSongName.setText(song.getTitle());
            binding.tvArtist.setText(song.getArtist());
            
            if (song.getAlbumArt() != null) {
                Glide.with(binding.ivAlbumArt.getContext())
                        .load(song.getAlbumArt())
                        .placeholder(R.mipmap.ic_launcher)
                        .into(binding.ivAlbumArt);
            } else {
                binding.ivAlbumArt.setImageResource(R.mipmap.ic_launcher);
            }

            binding.getRoot().setOnClickListener(v -> listener.onSongClick(position));
        }
    }
}