package com.example.dell.musicplayer;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.dell.musicplayer.databinding.ActivityPlayerBinding;

import java.util.ArrayList;

public class player extends AppCompatActivity implements SensorEventListener {
    private ActivityPlayerBinding binding;
    private static MediaPlayer mp;
    private ArrayList<Song> mysongs;
    private int position;
    private SensorManager sm;
    private Sensor proximitySensor, accelSensor;
    private AudioManager am;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int flag = 0;
    private int d = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPlayerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Now Playing");
        }

        sm = (SensorManager) getSystemService(SENSOR_SERVICE);
        proximitySensor = sm.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        accelSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        am = (AudioManager) getSystemService(AUDIO_SERVICE);

        Intent i = getIntent();
        mysongs = i.getParcelableArrayListExtra("songlist");
        position = i.getIntExtra("pos", 0);

        setupPlayer();
        setupListeners();
        startSeekBarUpdate();
    }

    private void setupPlayer() {
        if (mp != null) {
            try {
                if (mp.isPlaying()) {
                    mp.stop();
                }
            } catch (Exception ignored) {}
            mp.release();
            mp = null;
        }

        Song currentSong = mysongs.get(position);
        binding.tvPlayerSongName.setText(currentSong.getTitle());
        binding.tvPlayerArtist.setText(currentSong.getArtist());
        
        if (currentSong.getAlbumArt() != null) {
            Glide.with(this).load(currentSong.getAlbumArt()).into(binding.ivBigAlbumArt);
        } else {
            binding.ivBigAlbumArt.setImageResource(R.mipmap.ic_launcher);
        }

        mp = MediaPlayer.create(getApplicationContext(), currentSong.getUri());
        if (mp != null) {
            mp.start();
            binding.btPlay.setImageResource(android.R.drawable.ic_media_pause);
            binding.sb.setMax(mp.getDuration());
        } else {
            Toast.makeText(this, "Error playing song", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupListeners() {
        binding.btPlay.setOnClickListener(v -> {
            if (mp != null) {
                if (mp.isPlaying()) {
                    mp.pause();
                    binding.btPlay.setImageResource(android.R.drawable.ic_media_play);
                } else {
                    mp.start();
                    binding.btPlay.setImageResource(android.R.drawable.ic_media_pause);
                }
            }
        });

        binding.btNxt.setOnClickListener(v -> playNext());
        binding.btPv.setOnClickListener(v -> playPrev());
        binding.btFF.setOnClickListener(v -> {
            if (mp != null) mp.seekTo(mp.getCurrentPosition() + 5000);
        });
        binding.btFB.setOnClickListener(v -> {
            if (mp != null) mp.seekTo(mp.getCurrentPosition() - 5000);
        });

        binding.sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mp != null) mp.seekTo(progress);
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void startSeekBarUpdate() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mp != null) {
                    try {
                        binding.sb.setProgress(mp.getCurrentPosition());
                    } catch (Exception ignored) {}
                }
                handler.postDelayed(this, 500);
            }
        }, 500);
    }

    private void playNext() {
        position = (position + 1) % mysongs.size();
        setupPlayer();
        Toast.makeText(this, "Next Song", Toast.LENGTH_SHORT).show();
    }

    private void playPrev() {
        position = (position - 1 < 0 ? mysongs.size() - 1 : position - 1);
        setupPlayer();
        Toast.makeText(this, "Previous Song", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];

            if (y >= 5 && d == 0) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0);
                d = 1;
            } else if (y <= -5 && d == 0) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0);
                d = 1;
            } else if (Math.abs(y) < 2) {
                d = 0;
            }

            if (flag == 0) {
                if (x <= -5) {
                    flag = 1;
                    playNext();
                } else if (x >= 5) {
                    flag = 1;
                    playPrev();
                }
            } else if (Math.abs(x) < 1) {
                flag = 0;
            }
        } else if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            if (event.values[0] == 0) {
                if (mp != null) {
                    if (mp.isPlaying()) {
                        mp.pause();
                        binding.btPlay.setImageResource(android.R.drawable.ic_media_play);
                    } else {
                        mp.start();
                        binding.btPlay.setImageResource(android.R.drawable.ic_media_pause);
                    }
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onPause() {
        super.onPause();
        sm.unregisterListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sm.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        sm.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mp != null) {
            mp.release();
            mp = null;
        }
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}