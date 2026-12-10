package com.wildwood.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.Random;

/**
 * Vreme dinamica: in functie de seed si de ziua curenta, unele zile sunt ploioase.
 * Ploaia intuneca usor scena, deseneaza picaturi si uda automat culturile.
 */
public class WeatherSystem {
    private static final int DROPS = 170;

    private final long seed;
    private final float[] dropX = new float[DROPS];
    private final float[] dropY = new float[DROPS];
    private final float[] dropSpeed = new float[DROPS];
    private final Random fxRng;

    private boolean raining = false;
    private float intensity = 0f;
    private int lastDay = -1;

    public WeatherSystem(long seed) {
        this.seed = seed;
        this.fxRng = new Random(seed ^ 0xABCDEF12L);
        for (int i = 0; i < DROPS; i++) {
            dropX[i] = fxRng.nextFloat();
            dropY[i] = fxRng.nextFloat();
            dropSpeed[i] = 1.1f + fxRng.nextFloat() * 0.7f;
        }
    }

    /**
     * Actualizeaza vremea. Returneaza un mesaj (toast) cand vremea se schimba, altfel null.
     */
    public String update(float delta, int day) {
        String message = null;
        if (day != lastDay) {
            boolean first = (lastDay == -1);
            lastDay = day;
            boolean nowRain = day > 1 && new Random(seed * 31L + day * 7919L).nextFloat() < 0.32f;
            if (nowRain != raining) {
                raining = nowRain;
                if (!first) {
                    message = raining
                            ? "Incepe sa ploua! Culturile se uda singure."
                            : "Ploaia s-a oprit. Cerul se insenineaza.";
                }
            }
            if (first && raining) {
                message = "Afara ploua - culturile se uda singure.";
            }
        }

        float target = raining ? 1f : 0f;
        float diff = target - intensity;
        intensity += Math.signum(diff) * Math.min(Math.abs(diff), delta * 0.5f);

        if (intensity > 0f) {
            for (int i = 0; i < DROPS; i++) {
                dropY[i] -= dropSpeed[i] * delta;
                dropX[i] -= 0.08f * delta;
                if (dropY[i] < 0f) {
                    dropY[i] += 1f;
                    dropX[i] = fxRng.nextFloat();
                }
                if (dropX[i] < 0f) dropX[i] += 1f;
            }
        }
        return message;
    }

    public boolean isRaining() {
        return raining;
    }

    public void render(SpriteBatch batch, Texture pixel, float left, float bottom, float w, float h) {
        if (intensity <= 0.01f) return;
        batch.setColor(0.08f, 0.12f, 0.28f, 0.20f * intensity);
        batch.draw(pixel, left, bottom, w, h);

        batch.setColor(0.75f, 0.85f, 1f, 0.55f * intensity);
        int n = (int) (DROPS * intensity);
        for (int i = 0; i < n; i++) {
            batch.draw(pixel, left + dropX[i] * w, bottom + dropY[i] * h, 1.2f, 7f);
        }
        batch.setColor(Color.WHITE);
    }
}
