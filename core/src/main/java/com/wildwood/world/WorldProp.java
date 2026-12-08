package com.wildwood.world;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

/**
 * Obiect/cladire/copac plasat in lumea deschisa cu sortare pe axa Y si coliziune.
 */
public class WorldProp {
    public final Texture texture;
    public final float x;
    public final float y;
    public final float width;
    public final float height;
    public final Rectangle hitbox;
    public final boolean marked;

    public WorldProp(
            Texture texture,
            float x,
            float y,
            float width,
            float height,
            float hitboxPadX,
            float hitboxHeight,
            boolean marked
    ) {
        this.texture = texture;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.marked = marked;
        this.hitbox = hitboxHeight > 0
                ? new Rectangle(x + hitboxPadX, y, Math.max(8f, width - hitboxPadX * 2f), hitboxHeight)
                : null;
    }

    public void render(SpriteBatch batch) {
        batch.draw(texture, x, y, width, height);
    }

    public float getSortY() {
        return y + 6f;
    }
}
