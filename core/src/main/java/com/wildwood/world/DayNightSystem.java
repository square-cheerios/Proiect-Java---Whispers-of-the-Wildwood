package com.wildwood.world;

import com.badlogic.gdx.graphics.Color;
import com.wildwood.config.GameConfig;

/**
 * Ciclu zi/noapte cu tranzitii fluide de iluminare ambientala.
 * 0.00 - 0.35: Dimineata
 * 0.35 - 0.65: Zi
 * 0.65 - 0.82: Seara (apar licurici)
 * 0.82 - 1.00: Noapte
 */
public class DayNightSystem {
    private int day = 1;
    private float timeOfDay = 0.2f; // Incepe dimineata

    public void update(float delta) {
        timeOfDay += delta / GameConfig.DAY_DURATION_SECONDS;
        if (timeOfDay >= 1f) {
            timeOfDay -= 1f;
            day++;
        }
    }

    public int getDay() {
        return day;
    }

    public void setState(int day, float timeOfDay) {
        this.day = Math.max(1, day);
        this.timeOfDay = Math.max(0f, Math.min(0.99f, timeOfDay));
    }

    public float getTimeOfDay() {
        return timeOfDay;
    }

    public boolean isEveningOrNight() {
        return timeOfDay >= 0.65f;
    }

    public String getPhaseName() {
        if (timeOfDay < 0.35f) return "Dimineata";
        if (timeOfDay < 0.65f) return "Zi";
        if (timeOfDay < 0.82f) return "Seara";
        return "Noapte";
    }

    /** Returneaza culoarea de overlay (cu alpha) pentru iluminarea scenei. */
    public Color getAmbientOverlayColor() {
        if (timeOfDay < 0.35f) {
            return new Color(1f, 0.92f, 0.8f, 0.05f);
        } else if (timeOfDay < 0.65f) {
            return new Color(1f, 1f, 1f, 0f);
        } else if (timeOfDay < 0.82f) {
            float t = (timeOfDay - 0.65f) / 0.17f;
            return new Color(0.55f, 0.32f, 0.55f, 0.22f * t);
        } else {
            return new Color(0.08f, 0.09f, 0.25f, 0.42f);
        }
    }
}
