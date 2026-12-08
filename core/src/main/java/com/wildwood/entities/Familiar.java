package com.wildwood.entities;

import com.badlogic.gdx.graphics.Texture;

/**
 * Animalutul magic al vrajitoarei (pisica neagra-violet "Luna").
 * Urmareste jucatorul prin lume si poate fi mangaiat pentru bonus de energie/moral.
 */
public class Familiar extends Entity {
    private static final float FOLLOW_SPEED = 112f;
    private static final float STOP_DISTANCE = 36f;
    private static final float TELEPORT_DISTANCE = 320f;

    public Familiar(Texture texture, float startX, float startY) {
        super(texture, null, startX, startY, 22f, 22f, 3f, 2f, 16f, 10f);
    }

    public void update(float delta, Player player) {
        updateAnimation(delta);

        float targetX = player.getCenterX() - 24f;
        float targetY = player.getCenterY() - 16f;
        float dx = targetX - getCenterX();
        float dy = targetY - getCenterY();
        float distSq = dx * dx + dy * dy;

        if (distSq > TELEPORT_DISTANCE * TELEPORT_DISTANCE) {
            position.set(targetX, targetY);
            moving = false;
            return;
        }

        if (distSq > STOP_DISTANCE * STOP_DISTANCE) {
            float dist = (float) Math.sqrt(distSq);
            float vx = (dx / dist) * FOLLOW_SPEED * delta;
            float vy = (dy / dist) * FOLLOW_SPEED * delta;
            position.x += vx;
            position.y += vy;
            facingLeft = dx < -1f;
            moving = true;
        } else {
            moving = false;
            facingLeft = player.getCenterX() < getCenterX();
        }
        hitbox.setPosition(position.x + 3f, position.y + 2f);
    }

    public boolean isPlayerNear(Player player) {
        float dx = player.getCenterX() - getCenterX();
        float dy = player.getCenterY() - getCenterY();
        return (dx * dx + dy * dy) <= (42f * 42f);
    }
}
