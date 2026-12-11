package com.wildwood;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.wildwood.screens.MainMenuScreen;
import com.wildwood.audio.AudioManager;

/** Punctul principal de intrare libGDX (porneste pe Meniul Principal). */
public class WildwoodGame extends Game {
    public SpriteBatch batch;
    public AudioManager audio;

    @Override
    public void create() {
        batch = new SpriteBatch();
        audio = new AudioManager();
        setScreen(new MainMenuScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        if (audio != null) audio.dispose();
        if (batch != null) {
            batch.dispose();
        }
    }
}
