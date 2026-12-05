package com.potionrush.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class MusicManager {

    private Music backgroundMusic;
    private boolean musicEnabled = true;
    private float volume = 0.3f;

    public MusicManager() {
        backgroundMusic = Gdx.audio.newMusic(
            Gdx.files.internal("music/bgm-main.mp3")
        );

        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(volume);
    }

    public void play() {
        if (musicEnabled && backgroundMusic != null
            && !backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void pause() {
        if (backgroundMusic != null) {
            backgroundMusic.pause();
        }
    }

    public void stop() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(1f, volume));

        if (backgroundMusic != null) {
            backgroundMusic.setVolume(this.volume);
        }
    }

    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;

        if (enabled) {
            play();
        } else {
            stop();
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public void dispose() {
        if (backgroundMusic != null) {
            backgroundMusic.dispose();
            backgroundMusic = null;
        }
    }
}
