package com.wildwood.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Centralizeaza efectele sonore si cele doua canale de fundal. */
public class AudioManager implements Disposable {
    private final Map<String, Sound> sounds = new HashMap<>();
    private final Set<String> unavailable = new HashSet<>();
    private final Channel music = new Channel();
    private final Channel ambience = new Channel();

    public float musicVolume = 1f, effectsVolume = 1f;
    public void play(String name, float volume) { play(name, volume, 1f); }
    public void play(String name, float volume, float pitch) {
        String path = "audio/sfx/" + name;
        if (unavailable.contains(path)) return;
        try {
            Sound sound = sounds.get(path);
            if (sound == null) {
                FileHandle file = Gdx.files.internal(path);
                if (!file.exists()) { unavailable.add(path); return; }
                sound = Gdx.audio.newSound(file);
                sounds.put(path, sound);
            }
            sound.play(volume * effectsVolume, pitch, 0f);
        } catch (RuntimeException e) {
            unavailable.add(path);
            Gdx.app.error("AudioManager", path, e);
        }
    }

    public void music(String name, float volume) { music.set("audio/music/" + name, volume * musicVolume); }
    public void ambience(String name, float volume) { ambience.set("audio/ambience/" + name, volume); }

    public void stopAmbience() { ambience.close(); }

    private static class Channel {
        private String path;
        private Music track;
        void set(String next, float volume) {
            if (next.equals(path)) {
                if (track != null) track.setVolume(volume);
                return;
            }
            close();
            path = next;
            try {
                FileHandle file = Gdx.files.internal(next);
                if (!file.exists()) return;
                track = Gdx.audio.newMusic(file);
                track.setLooping(true);
                track.setVolume(volume);
                track.play();
            } catch (RuntimeException e) {
                Gdx.app.error("AudioManager", next, e);
                close();
                path = next;
            }
        }
        void close() {
            if (track != null) { track.dispose(); track = null; }
            path = null;
        }
    }

    @Override public void dispose() {
        music.close();
        ambience.close();
        for (Sound sound : sounds.values()) sound.dispose();
        sounds.clear();
    }
}
