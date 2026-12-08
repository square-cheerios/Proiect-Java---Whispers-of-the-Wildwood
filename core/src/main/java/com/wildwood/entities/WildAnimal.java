package com.wildwood.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.wildwood.world.WorldMap;

/**
 * Animale salbatice si de ferma (iepuri, vulpi, oi, vaci, gaini, porci)
 * care se plimba natural prin padure si sat.
 */
public class WildAnimal extends Entity {
    private float moveTimer = 0f;
    private float vx = 0f;
    private float vy = 0f;

    public WildAnimal(Texture texture, float startX, float startY, float size) {
        super(texture, null, startX, startY, size, size, 4f, 2f, size - 8f, 10f);
        moveTimer = MathUtils.random(0.5f, 3.0f);
    }

    public void update(float delta, WorldMap map) {
        updateAnimation(delta);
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
                facingLeft = vx < 0f;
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
            facingLeft = vx < 0f;
        }

        float oldY = position.y;
        position.y += vy * delta;
        hitbox.setPosition(position.x + 4f, position.y + 2f);
        if (map.collidesWithWorld(hitbox)) {
            position.y = oldY;
            vy = -vy;
        }
    }
}
