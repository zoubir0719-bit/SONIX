
package com.sonix.music;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.ContentUris;
import android.content.pm.PackageManager;
import android.Manifest;
import android.os.Build;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.media.MediaPlayer;
import android.os.Handler;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private LinearLayout list;
    private TextView songTitle, artist, playButton;
    private SeekBar progress;
    private MediaPlayer player;
    private ArrayList<Song> songs = new ArrayList<>();
    private int current = -1;
    private boolean prepared = false;
    private final int RED = Color.rgb(255,48,64);
    private final Handler handler = new Handler();

    static class Song {
        long id;
        String title, artist;

        Song(long id, String title, String artist) {
            this.id = id;
            this.title = title;
            this.artist = artist;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(9,9,9));
        getWindow().setNavigationBarColor(Color.rgb(9,9,9));

        createInterface();
        requestMusicPermission();
    }

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void createInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(20,25,20,15);
        root.setBackgroundColor(Color.rgb(9,9,9));

        setContentView(root);

        TextView logo = makeText("SONIX  ♫", 30, RED);
        logo.setTypeface(null, Typeface.BOLD);
        root.addView(logo);

        TextView subtitle = makeText(
            "YOUR MUSIC. YOUR MOMENT.", 11,
            Color.LTGRAY
        );
        root.addView(subtitle);

        TextView heading = makeText(
            "مكتبتي الموسيقية", 21, Color.WHITE
        );
        heading.setPadding(0,30,0,10);
        root.addView(heading);

        ScrollView scroll = new ScrollView(this);

        list = new LinearLayout(this);
        list.setOrientation(1);

        scroll.addView(list);

        root.addView(scroll,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(1);
        panel.setPadding(12,15,12,10);
        panel.setBackgroundColor(Color.rgb(27,27,27));

        songTitle = makeText(
            "اختر أغنية للبدء", 17, Color.WHITE
        );

        artist = makeText(
            "SONIX MUSIC PLAYER", 12, Color.LTGRAY
        );

        progress = new SeekBar(this);
        progress.setProgressTintList(
            android.content.res.ColorStateList.valueOf(RED)
        );
        progress.setThumbTintList(
            android.content.res.ColorStateList.valueOf(RED)
        );

        progress.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar s, int p, boolean user
                ) {
                    if (user && player != null && prepared) {
                        player.seekTo(p);
                    }
                }

                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            }
        );

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);

        TextView previous = makeText("⏮", 27, Color.WHITE);
        playButton = makeText("▶", 30, RED);
        TextView next = makeText("⏭", 27, Color.WHITE);

        previous.setPadding(25,10,25,10);
        playButton.setPadding(25,10,25,10);
        next.setPadding(25,10,25,10);

        previous.setOnClickListener(v -> playAt(current - 1));
        next.setOnClickListener(v -> playAt(current + 1));
        playButton.setOnClickListener(v -> togglePlay());

        controls.addView(previous);
        controls.addView(playButton);
        controls.addView(next);

        panel.addView(songTitle);
        panel.addView(artist);
        panel.addView(progress);
        panel.addView(controls);

        root.addView(panel);

    }

    private void requestMusicPermission() {

        String permission =
            Build.VERSION.SDK_INT >= 33
            ? Manifest.permission.READ_MEDIA_AUDIO
            : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (Build.VERSION.SDK_INT >= 23 &&
            checkSelfPermission(permission)
            != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                new String[]{permission}, 100
            );

        } else {
            loadSongs();
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int requestCode, String[] permissions, int[] results
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, results
        );

        if (requestCode == 100 && results.length > 0 &&
            results[0] == PackageManager.PERMISSION_GRANTED) {
            loadSongs();
        }
    }

    private void loadSongs() {

        songs.clear();

        Uri uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

        String[] columns = {
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST
        };

        String selection =
            MediaStore.Audio.Media.IS_MUSIC + " != 0";

        try (Cursor cursor = getContentResolver().query(
            uri, columns, selection, null,
            MediaStore.Audio.Media.TITLE + " ASC"
        )) {

            if (cursor != null) {
                while (cursor.moveToNext()) {

                    long id = cursor.getLong(0);
                    String title = cursor.getString(1);
                    String artistName = cursor.getString(2);

                    if (artistName == null) {
                        artistName = "Unknown Artist";
                    }

                    songs.add(
                        new Song(id, title, artistName)
                    );
                }
            }

        } catch (Exception e) {
            Toast.makeText(this,
                "تعذر قراءة الموسيقى",
                Toast.LENGTH_SHORT).show();
        }

        displaySongs();
    }

    private void displaySongs() {

        list.removeAllViews();

        if (songs.isEmpty()) {
            TextView empty = makeText(
                "لا توجد أغاني على جهازك حالياً",
                15, Color.LTGRAY
            );
            empty.setPadding(10,30,10,30);
            list.addView(empty);
            return;
        }

        for (int i = 0; i < songs.size(); i++) {

            final int index = i;

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(12,15,12,15);
            row.setBackgroundColor(Color.rgb(25,25,25));

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1,-2);
            params.setMargins(0,0,0,8);

            TextView icon = makeText("♫", 25, RED);
            row.addView(icon);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(1);
            info.setPadding(15,0,0,0);

            TextView title = makeText(
                songs.get(i).title, 15, Color.WHITE
            );

            TextView name = makeText(
                songs.get(i).artist, 12, Color.LTGRAY
            );

            info.addView(title);
            info.addView(name);

            row.addView(info,
                new LinearLayout.LayoutParams(0,-2,1));

            row.setOnClickListener(
                v -> playAt(index)
            );

            list.addView(row,params);
        }
    }

    private void playAt(int index) {

        if (songs.isEmpty()) return;

        if (index < 0) index = songs.size()-1;
        if (index >= songs.size()) index = 0;

        current = index;
        prepared = false;

        try {

            if (player != null) {
                player.release();
            }

            player = new MediaPlayer();

            Uri songUri = ContentUris.withAppendedId(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                songs.get(current).id
            );

            player.setDataSource(this,songUri);

            player.setOnPreparedListener(mp -> {
                prepared = true;
                mp.start();

                playButton.setText("Ⅱ");
                songTitle.setText(songs.get(current).title);
                artist.setText(songs.get(current).artist);
                progress.setMax(mp.getDuration());

                updateProgress();
            });

            player.setOnCompletionListener(
                mp -> playAt(current+1)
            );

            player.prepareAsync();

            songTitle.setText("جارٍ تشغيل الأغنية...");
            artist.setText(songs.get(current).title);

        } catch (Exception e) {
            Toast.makeText(this,
                "تعذر تشغيل الأغنية",
                Toast.LENGTH_SHORT).show();
        }
    }

    private void togglePlay() {

        if (player == null || !prepared) {
            if (current >= 0) playAt(current);
            else if (!songs.isEmpty()) playAt(0);
            return;
        }

        if (player.isPlaying()) {
            player.pause();
            playButton.setText("▶");
        } else {
            player.start();
            playButton.setText("Ⅱ");
        }
    }

    private void updateProgress() {

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {

                if (player != null && prepared) {
                    try {
                        if (player.isPlaying()) {
                            progress.setProgress(
                                player.getCurrentPosition()
                            );
                        }
                    } catch (Exception ignored) {}
                }

                if (!isFinishing()) {
                    handler.postDelayed(this,500);
                }
            }
        },500);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        if (player != null) {
            player.release();
            player = null;
        }

        super.onDestroy();
    }
}
