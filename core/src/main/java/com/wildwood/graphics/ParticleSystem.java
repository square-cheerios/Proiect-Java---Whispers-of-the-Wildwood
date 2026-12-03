package com.wildwood.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Sistem de particule (licurici in padure, scantei magice, texte plutitoare la cules).
 */
public class ParticleSystem {
    private static class Particle {
        float x, y, vx, vy, life, maxLife, size;
        Color color;
    }

    private static class FloatingText {
        float x, y, life, maxLife;
        String text;
        Color color;
    }

    private final List<Particle> particles = new ArrayList<>();
    private final List<FloatingText> texts = new ArrayList<>();
    private final BitmapFont worldFont = new BitmapFont();

    public ParticleSystem() {
        worldFont.getData().setScale(0.75f);
    }

    public void spawnFirefly(float x, float y) {
        if (particles.size() > 140) return;
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.vx = MathUtils.random(-12f, 12f);
        p.vy = MathUtils.random(4f, 16f);
        p.maxLife = MathUtils.random(1.8f, 3.5f);
        p.life = p.maxLife;
        p.size = MathUtils.random(2f, 3.5f);
        p.color = new Color(0.9f, 0.95f, 0.45f, 0.9f);
        particles.add(p);
    }

    public void spawnMagicBurst(float x, float y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            p.x = x;
            p.y = y;
            p.vx = MathUtils.random(-35f, 35f);
            p.vy = MathUtils.random(10f, 45f);
            p.maxLife = MathUtils.random(0.5f, 1.1f);
            p.life = p.maxLife;
            p.size = MathUtils.random(2f, 4f);
            p.color = new Color(color);
            particles.add(p);
        }
    }

    public void spawnFloatingText(float x, float y, String text, Color color) {
        FloatingText ft = new FloatingText();
        ft.x = x;
        ft.y = y;
        ft.text = text;
        ft.maxLife = 1.4f;
        ft.life = ft.maxLife;
        ft.color = new Color(color);
        texts.add(ft);
    }

    public void update(float delta) {
        Iterator<Particle> pit = particles.iterator();
        while (pit.hasNext()) {
            Particle p = pit.next();
            p.life -= delta;
            if (p.life <= 0) {
                pit.remove();
                continue;
            }
            p.x += p.vx * delta;
            p.y += p.vy * delta;
        }

        Iterator<FloatingText> tit = texts.iterator();
        while (tit.hasNext()) {
            FloatingText ft = tit.next();
            ft.life -= delta;
            if (ft.life <= 0) {
                tit.remove();
                continue;
            }
            ft.y += 18f * delta;
        }
    }

    public void render(SpriteBatch batch, Texture pixel) {
        for (Particle p : particles) {
            float alpha = MathUtils.clamp(p.life / p.maxLife, 0f, 1f);
            batch.setColor(p.color.r, p.color.g, p.color.b, alpha * p.color.a);
            batch.draw(pixel, p.x, p.y, p.size, p.size);
        }
        batch.setColor(Color.WHITE);

        for (FloatingText ft : texts) {
            float alpha = MathUtils.clamp(ft.life / ft.maxLife, 0f, 1f);
            worldFont.setColor(ft.color.r, ft.color.g, ft.color.b, alpha);
            worldFont.draw(batch, ft.text, ft.x, ft.y);
        }
    }

    public void dispose() {
        worldFont.dispose();
    }
}
