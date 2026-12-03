package com.wildwood.world;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.wildwood.config.GameConfig;
import com.wildwood.entities.Player;
import com.wildwood.graphics.SpriteLibrary;
import com.wildwood.items.ItemType;

/**
 * Obiect culegibil din lumea deschisa (plante, ciuperci, seva, apa de izvor).
 */
public class Forageable {
    public final ItemType itemType;
    public final float x;
    public final float y;
    private boolean collected = false;
    private float respawnTimer = 0f;

    public Forageable(ItemType itemType, int tileX, int tileY) {
        this.itemType = itemType;
        this.x = tileX * GameConfig.TILE_SIZE + 6f;
        this.y = tileY * GameConfig.TILE_SIZE + 6f;
    }

    public void update(float delta) {
        if (collected) {
            respawnTimer -= delta;
            if (respawnTimer <= 0f) {
                collected = false;
            }
        }
    }

    public boolean isAvailable() {
        return !collected;
    }

    public boolean isPlayerNear(Player player) {
        if (collected) return false;
        float dx = player.getCenterX() - (x + 10f);
        float dy = player.getCenterY() - (y + 10f);
        float r = GameConfig.OBJECT_INTERACT_RADIUS;
        return (dx * dx + dy * dy) <= (r * r);
    }

    public void collect() {
        collected = true;
        respawnTimer = 45f;
    }

    public void render(SpriteBatch batch, SpriteLibrary sprites, float time) {
        if (collected) return;
        float bob = (float) Math.sin(time * 3f + x) * 1.5f;
        batch.draw(sprites.getForItem(itemType), x, y + bob, 20f, 20f);
    }
}
