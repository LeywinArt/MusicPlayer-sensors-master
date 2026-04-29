package com.example.dell.musicplayer;

import android.app.Application;
import android.media.MediaMetadataRetriever;
import android.os.Environment;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MusicViewModel extends AndroidViewModel {
    private final MutableLiveData<List<Song>> songs = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public MusicViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Song>> getSongs() {
        return songs;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void loadSongs() {
        if (isLoading.getValue() != null && isLoading.getValue()) return;
        isLoading.postValue(true);
        executor.execute(() -> {
            ArrayList<File> songFiles = findSongs(Environment.getExternalStorageDirectory());
            List<Song> songList = new ArrayList<>();
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();

            for (File file : songFiles) {
                try {
                    retriever.setDataSource(file.getAbsolutePath());
                    String title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);
                    String artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
                    byte[] art = retriever.getEmbeddedPicture();

                    if (title == null) title = file.getName().replace(".mp3", "").replace(".wav", "");
                    if (artist == null) artist = "Unknown Artist";

                    songList.add(new Song(title, artist, file.getAbsolutePath(), art));
                } catch (Exception e) {
                    songList.add(new Song(file.getName().replace(".mp3", "").replace(".wav", ""), 
                            "Unknown Artist", file.getAbsolutePath(), null));
                }
            }
            try { retriever.release(); } catch (Exception ignored) {}
            songs.postValue(songList);
            isLoading.postValue(false);
        });
    }

    public void addSongByUri(android.net.Uri uri) {
        executor.execute(() -> {
            try (MediaMetadataRetriever retriever = new MediaMetadataRetriever()) {
                retriever.setDataSource(getApplication(), uri);
                String title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);
                String artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
                byte[] art = retriever.getEmbeddedPicture();

                if (title == null) {
                    // Try to get display name from URI if title is null
                    title = "Selected Song";
                }
                if (artist == null) artist = "Unknown Artist";

                Song newSong = new Song(title, artist, uri.toString(), art);
                List<Song> currentSongs = new ArrayList<>(songs.getValue() != null ? songs.getValue() : new ArrayList<>());
                currentSongs.add(0, newSong); // Add to top
                songs.postValue(currentSongs);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private ArrayList<File> findSongs(File root) {
        ArrayList<File> al = new ArrayList<>();
        File[] files = root.listFiles();
        if (files == null) return al;
        for (File singlefile : files) {
            if (singlefile.isDirectory() && !singlefile.isHidden()) {
                al.addAll(findSongs(singlefile));
            } else {
                if (singlefile.getName().endsWith(".mp3") || singlefile.getName().endsWith(".wav")) {
                    al.add(singlefile);
                }
            }
        }
        return al;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}