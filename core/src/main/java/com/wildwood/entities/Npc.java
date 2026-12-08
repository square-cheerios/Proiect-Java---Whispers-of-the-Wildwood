package com.wildwood.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.wildwood.config.GameConfig;
import com.wildwood.graphics.DirectionalSprite;

/**
 * NPC sau animal magic din lume, cu orientare pe 4 directii spre jucator cand este aproape.
 */
public class Npc extends Entity {
    public enum Attitude {
        HOSTILE, NEUTRAL, FRIENDLY
    }

    private final String id;
    private final String name;
    private final String dialogueId;
    private final TextureRegion[][] animalSheet;
    private Attitude attitude;

    public Npc(
            String id,
            String name,
            String dialogueId,
            DirectionalSprite directionalSprite,
            Texture fallbackTexture,
            float x,
            float y,
            float drawW,
            float drawH,
            Attitude initialAttitude
    ) {
        super(fallbackTexture, directionalSprite, x, y, drawW, drawH, 6f, 2f, drawW - 12f, 14f);
        this.id = id;
        this.name = name;
        this.dialogueId = dialogueId;
        this.attitude = initialAttitude;
        this.animalSheet = (directionalSprite == null && fallbackTexture != null
                && fallbackTexture.getWidth() == 128 && fallbackTexture.getHeight() == 128)
                ? TextureRegion.split(fallbackTexture, 32, 32)
                : null;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (animalSheet != null) {
            int row = 0;
            if (direction == DirectionalSprite.Direction.LEFT) row = 1;
            else if (direction == DirectionalSprite.Direction.RIGHT) row = 2;
            else if (direction == DirectionalSprite.Direction.UP) row = 3;
            animator.drawAnimatedRegion(batch, animalSheet[row][0], position.x, position.y, drawWidth, drawHeight, false, false);
        } else {
            super.render(batch);
        }
    }

    public void update(float delta, Player player) {
        updateAnimation(delta);
        if (isPlayerNear(player)) {
            float dx = player.getCenterX() - getCenterX();
            float dy = player.getCenterY() - getCenterY();
            if (Math.abs(dx) > Math.abs(dy)) {
                direction = dx < 0 ? DirectionalSprite.Direction.LEFT : DirectionalSprite.Direction.RIGHT;
                facingLeft = dx < 0;
            } else {
                direction = dy > 0 ? DirectionalSprite.Direction.UP : DirectionalSprite.Direction.DOWN;
            }
        }
    }

    public boolean isPlayerNear(Player player) {
        float dx = player.getCenterX() - getCenterX();
        float dy = player.getCenterY() - getCenterY();
        float radius = GameConfig.NPC_INTERACT_RADIUS;
        return (dx * dx + dy * dy) <= (radius * radius);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDialogueId() {
        return dialogueId;
    }

    public Attitude getAttitude() {
        return attitude;
    }

    public void setAttitude(Attitude attitude) {
        this.attitude = attitude;
    }
}
