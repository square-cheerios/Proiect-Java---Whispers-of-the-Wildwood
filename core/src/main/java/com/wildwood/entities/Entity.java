package com.wildwood.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.graphics.DirectionalSprite;
import com.wildwood.graphics.SpriteAnimator;

/**
 * Clasa de baza pentru entitatile din lume (suporta sprite-uri 4-directii sau simple).
 */
public abstract class Entity implements Disposable {
    protected final Texture fallbackTexture;
    protected final DirectionalSprite directionalSprite;
    protected final TextureRegion[][] sheetFrames;
    protected final Vector2 position;
    protected final Rectangle hitbox;
    protected final SpriteAnimator animator;
    protected final float drawWidth;
    protected final float drawHeight;

    protected DirectionalSprite.Direction direction = DirectionalSprite.Direction.DOWN;
    protected boolean facingLeft = false;
    protected boolean moving = false;

    protected Entity(
            Texture texture,
            DirectionalSprite directionalSprite,
            float startX,
            float startY,
            float drawWidth,
            float drawHeight,
            float hitboxOffsetX,
            float hitboxOffsetY,
            float hitboxWidth,
            float hitboxHeight
    ) {
        this.fallbackTexture = texture;
        this.directionalSprite = directionalSprite;
        this.sheetFrames = null;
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
        Texture activeTex = directionalSprite != null ? directionalSprite.get(direction) : fallbackTexture;
        boolean flip = (directionalSprite == null) && facingLeft;
        animator.drawAnimated(
                batch,
                activeTex,
                position.x,
                position.y,
                drawWidth,
                drawHeight,
                moving,
                flip
        );
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public float getCenterX() {
        return position.x + drawWidth / 2f;
    }

    public float getTopY() {
        return position.y + drawHeight;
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
