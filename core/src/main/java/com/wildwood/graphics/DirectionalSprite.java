package com.wildwood.graphics;

import com.badlogic.gdx.graphics.Texture;

/**
 * Set de 4 sprite-uri directionale (fata, spate, stanga, dreapta) pentru personaje.
 */
public class DirectionalSprite {
    public enum Direction {
        DOWN, UP, LEFT, RIGHT
    }

    public final Texture down;
    public final Texture up;
    public final Texture left;
    public final Texture right;

    public DirectionalSprite(Texture down, Texture up, Texture left, Texture right) {
        this.down = down;
        this.up = up;
        this.left = left;
        this.right = right;
    }

    public Texture get(Direction dir) {
        switch (dir) {
            case UP: return up;
            case LEFT: return left;
            case RIGHT: return right;
            default: return down;
        }
    }
}
