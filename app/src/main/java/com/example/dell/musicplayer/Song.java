package com.example.dell.musicplayer;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

public class Song implements Parcelable {
    private final String title;
    private final String artist;
    private final String path;
    private final byte[] albumArt;

    public Song(String title, String artist, String path, byte[] albumArt) {
        this.title = title;
        this.artist = artist;
        this.path = path;
        this.albumArt = albumArt;
    }

    protected Song(Parcel in) {
        title = in.readString();
        artist = in.readString();
        path = in.readString();
        albumArt = in.createByteArray();
    }

    public static final Creator<Song> CREATOR = new Creator<Song>() {
        @Override
        public Song createFromParcel(Parcel in) {
            return new Song(in);
        }

        @Override
        public Song[] newArray(int size) {
            return new Song[size];
        }
    };

    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getPath() { return path; }
    public byte[] getAlbumArt() { return albumArt; }
    public Uri getUri() { return Uri.parse(path); }

    @Override
    public int describeContents() { return 0; }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(title);
        dest.writeString(artist);
        dest.writeString(path);
        dest.writeByteArray(albumArt);
    }
}