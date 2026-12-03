package com.wildwood.entities;

import com.badlogic.gdx.graphics.Texture;
import com.wildwood.config.GameConfig;

/**
 * NPC sau animal magic din lume, cu atitudine ascunsa si animatie de repaus.
 */
public class Npc extends Entity {
    public enum Attitude {
        HOSTILE, NEUTRAL, FRIENDLY
    }

    private final String id;
    private final String name;
    private final String dialogueId;
    private Attitude attitude;

    public Npc(
            String id,
            String name,
            String dialogueId,
            Texture texture,
            float x,
            float y,
            float drawW,
            float drawH,
            Attitude initialAttitude
    ) {
        super(texture, x, y, drawW, drawH, 6f, 2f, drawW - 12f, 14f);
        this.id = id;
        this.name = name;
        this.dialogueId = dialogueId;
        this.attitude = initialAttitude;
    }

    public void update(float delta, Player player) {
        updateAnimation(delta);
        if (isPlayerNear(player)) {
            facingLeft = player.getCenterX() < getCenterX();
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
