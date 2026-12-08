package com.wildwood.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.wildwood.world.WorldMap;

/**
 * Animale salbatice si de ferma (iepuri, vulpi, oi, vaci, gaini, porci)
 * care folosesc sprite-sheet-urile 4x4 (32x32/cadru):
 * rand 0 = jos, rand 1 = stanga, rand 2 = dreapta, rand 3 = sus.
 */
public class WildAnimal extends Entity {
    private final TextureRegion[][] frames;
    private float moveTimer;
    private float animTimer = 0f;
    private float vx = 0f;
    private float vy = 0f;
    private int row = 0; // 0: jos, 1: stanga, 2: dreapta, 3: sus

    public WildAnimal(Texture sheet, float startX, float startY, float size) {
        super(sheet, null, startX, startY, size, size, 4f, 2f, size - 8f, 10f);
        this.frames = TextureRegion.split(sheet, sheet.getWidth() / 4, sheet.getHeight() / 4);
        this.moveTimer = MathUtils.random(0.5f, 3.0f);
    }

    public void update(float delta, WorldMap map) {
        updateAnimation(delta);
        if (moving) {
            animTimer += delta * 6f;
        } else {
            animTimer = 0f;
        }

        moveTimer -= delta;
        if (moveTimer <= 0f) {
            if (moving) {
                moving = false;
                vx = 0f;
                vy = 0f;
                moveTimer = MathUtils.random(1.5f, 4.0f);
            } else {
                float angle = MathUtils.random(0f, MathUtils.PI2);
                float speed = 26f;
                vx = MathUtils.cos(angle) * speed;
                vy = MathUtils.sin(angle) * speed;
                updateRowFromVelocity();
                moving = true;
                moveTimer = MathUtils.random(0.8f, 2.0f);
            }
        }

        if (!moving) return;

        float oldX = position.x;
        position.x += vx * delta;
        hitbox.setPosition(position.x + 4f, position.y + 2f);
        if (map.collidesWithWorld(hitbox)) {
            position.x = oldX;
            vx = -vx;
            updateRowFromVelocity();
        }

        float oldY = position.y;
        position.y += vy * delta;
        hitbox.setPosition(position.x + 4f, position.y + 2f);
        if (map.collidesWithWorld(hitbox)) {
            position.y = oldY;
            vy = -vy;
            updateRowFromVelocity();
        }
    }

    private void updateRowFromVelocity() {
        if (Math.abs(vx) > Math.abs(vy)) {
            row = (vx < 0f) ? 1 : 2;
        } else {
            row = (vy > 0f) ? 3 : 0;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        int col = moving ? ((int) animTimer % 4) : 0;
        animator.drawAnimatedRegion(
                batch,
                frames[row][col],
                position.x,
                position.y,
                drawWidth,
                drawHeight,
                moving,
                false
        );
    }
}
