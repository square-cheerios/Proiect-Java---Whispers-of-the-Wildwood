package com.wildwood.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.wildwood.config.GameConfig;
import com.wildwood.graphics.DirectionalSprite;
import com.wildwood.world.WorldMap;

import java.util.List;

/**
 * Protagonista (Vrajitoarea) cu sprite-uri reale pe 4 directii,
 * coliziuni AABB si efecte de potiuni.
 */
public class Player extends Entity {
    private static final float DRAW_WIDTH = 32f;
    private static final float DRAW_HEIGHT = 40f;
    private static final float HITBOX_OFFSET_X = 8f;
    private static final float HITBOX_OFFSET_Y = 2f;

    private int health = 100;
    private float swiftTimer = 0f;
    private float whisperTimer = 0f;

    public Player(DirectionalSprite sprite, float startX, float startY) {
        super(sprite.down, sprite, startX, startY, DRAW_WIDTH, DRAW_HEIGHT, HITBOX_OFFSET_X, HITBOX_OFFSET_Y, 16f, 12f);
    }

    public void update(float delta, WorldMap map, List<Npc> npcs) {
        move(delta, hitbox -> map.collidesWithWorld(hitbox) || collidesWithNpcs(npcs));
    }

    public void move(float delta, java.util.function.Predicate<com.badlogic.gdx.math.Rectangle> blocked) {
        updateAnimation(delta);
        if (swiftTimer > 0f) swiftTimer = Math.max(0f, swiftTimer - delta);
        if (whisperTimer > 0f) whisperTimer = Math.max(0f, whisperTimer - delta);

        float dx = 0f;
        float dy = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += 1f;
            direction = DirectionalSprite.Direction.UP;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= 1f;
            direction = DirectionalSprite.Direction.DOWN;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= 1f;
            direction = DirectionalSprite.Direction.LEFT;
            facingLeft = true;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += 1f;
            direction = DirectionalSprite.Direction.RIGHT;
            facingLeft = false;
        }

        if (dx == 0f && dy == 0f) {
            moving = false;
            return;
        }

        moving = true;
        float speed = isSwiftActive() ? GameConfig.PLAYER_SWIFT_SPEED : GameConfig.PLAYER_BASE_SPEED;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        dx = (dx / len) * speed * delta;
        dy = (dy / len) * speed * delta;

        float oldX = position.x;
        position.x += dx;
        syncHitbox();
        if (blocked.test(hitbox)) {
            position.x = oldX;
            syncHitbox();
        }

        float oldY = position.y;
        position.y += dy;
        syncHitbox();
        if (blocked.test(hitbox)) {
            position.y = oldY;
            syncHitbox();
        }
    }

    private boolean collidesWithNpcs(List<Npc> npcs) {
        for (Npc npc : npcs) {
            if (hitbox.overlaps(npc.getHitbox())) return true;
        }
        return false;
    }

    public void stopMoving(float delta) {
        moving = false;
        updateAnimation(delta);
    }

    public void syncHitbox() {
        hitbox.setPosition(position.x + HITBOX_OFFSET_X, position.y + HITBOX_OFFSET_Y);
    }

    public int getTileX() {
        return (int) Math.floor(getCenterX() / GameConfig.TILE_SIZE);
    }

    public int getTileY() {
        return (int) Math.floor((position.y + 8f) / GameConfig.TILE_SIZE);
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = Math.max(0, Math.min(100, health));
    }

    public void heal(int amount) {
        health = Math.min(100, health + amount);
    }

    public void activateSwift(float seconds) {
        swiftTimer = Math.max(swiftTimer, seconds);
    }

    public void activateWhisper(float seconds) {
        whisperTimer = Math.max(whisperTimer, seconds);
    }

    public boolean isSwiftActive() {
        return swiftTimer > 0f;
    }

    public boolean isWhisperActive() {
        return whisperTimer > 0f;
    }

    public float getSwiftTimer() {
        return swiftTimer;
    }

    public float getWhisperTimer() {
        return whisperTimer;
    }
}
