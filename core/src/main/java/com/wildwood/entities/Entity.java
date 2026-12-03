package com.wildwood.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.graphics.SpriteAnimator;

/**
 * Clasa de baza pentru entitatile din lume (jucator, NPC-uri, animale).
 */
public abstract class Entity implements Disposable {
    protected final Texture texture;
    protected final Vector2 position;
    protected final Rectangle hitbox;
    protected final SpriteAnimator animator;
    protected final float drawWidth;
    protected final float drawHeight;

    protected boolean facingLeft = false;
    protected boolean moving = false;

    protected Entity(
            Texture texture,
            float startX,
            float startY,
            float drawWidth,
            float drawHeight,
            float hitboxOffsetX,
            float hitboxOffsetY,
            float hitboxWidth,
            float hitboxHeight
    ) {
        this.texture = texture;
        this.position = new Vector2(startX, startY);
        this.drawWidth = drawWidth;
        this.drawHeight = drawHeight;
        this.hitbox = new Rectangle(
                startX + hitboxOffsetX,
                startY + hitboxOffsetY,
                hitboxWidth,
                hitboxHeight
        );
        this.animator = new SpriteAnimator();
    }

    public void updateAnimation(float delta) {
        animator.update(delta);
    }

    public void render(SpriteBatch batch) {
        animator.drawAnimated(
                batch,
                texture,
                position.x,
                position.y,
                drawWidth,
                drawHeight,
                moving,
                facingLeft
        );
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public float getCenterX() {
        return position.x + drawWidth / 2f;
    }

    public float getCenterY() {
        return position.y + drawHeight / 2f;
    }

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public void setPosition(float x, float y) {
        position.set(x, y);
    }

    @Override
    public void dispose() {
        animator.dispose();
    }
}
