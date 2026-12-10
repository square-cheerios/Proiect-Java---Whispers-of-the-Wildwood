package com.wildwood.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.wildwood.graphics.SpriteLibrary;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;

import java.util.HashMap;
import java.util.Map;

/**
 * Sistem de farming magic cu 4 stadii reale (0..3) pentru Floarea Lunii si Lavanda.
 */
public class FarmingSystem {
    public static class CropPlot {
        public final int tileX;
        public final int tileY;
        public final ItemType seedType;
        public int stage = 0; // 0..3
        public boolean watered = false;
        public float growthTimer = 0f;

        public CropPlot(int tileX, int tileY, ItemType seedType) {
            this.tileX = tileX;
            this.tileY = tileY;
            this.seedType = seedType;
        }
    }

    private static final float STAGE_DURATION = 8f;
    private final Map<String, CropPlot> plots = new HashMap<>();

    private String key(int tx, int ty) {
        return tx + "," + ty;
    }

    public void update(float delta) {
        for (CropPlot plot : plots.values()) {
            if (plot.watered && plot.stage < 3) {
                plot.growthTimer += delta;
                if (plot.growthTimer >= STAGE_DURATION) {
                    plot.growthTimer = 0f;
                    plot.stage++;
                    plot.watered = false;
                }
            }
        }
    }

    /** Uda toate culturile (folosit cand ploua). */
    public void waterAll() {
        for (CropPlot plot : plots.values()) {
            if (plot.stage < 3) {
                plot.watered = true;
            }
        }
    }

    public void advanceNightGrowth() {
        for (CropPlot plot : plots.values()) {
            if (plot.watered && plot.stage < 3) {
                plot.stage++;
                plot.growthTimer = 0f;
                plot.watered = false;
            }
        }
    }

    public String interact(int tileX, int tileY, WorldMap map, Inventory inv) {
        if (map.getTileAt(tileX, tileY) != TileType.SOIL) return null;

        String k = key(tileX, tileY);
        CropPlot existing = plots.get(k);

        if (existing != null && existing.stage >= 3) {
            ItemType harvest = harvestFor(existing.seedType);
            inv.addItem(harvest, 1);
            plots.remove(k);
            return "+1 " + harvest.getDisplayName();
        }

        Inventory.Slot selected = inv.getSelectedSlot();
        if (existing != null && selected != null && selected.type == ItemType.WATERING_CAN) {
            if (!existing.watered) {
                existing.watered = true;
                return "Planta udata!";
            }
            return "Deja udata";
        }

        if (existing == null && selected != null && selected.type.getCategory() == ItemType.Category.SEED) {
            ItemType seed = selected.type;
            if (inv.removeItem(seed, 1)) {
                plots.put(k, new CropPlot(tileX, tileY, seed));
                return "Plantat: " + seed.getDisplayName();
            }
        }

        return null;
    }

    private ItemType harvestFor(ItemType seed) {
        switch (seed) {
            case MUSHROOM_SPORE: return ItemType.GLOW_MUSHROOM;
            case LAVENDER_SEED: return ItemType.LAVENDER;
            default: return ItemType.MOON_HERB;
        }
    }

    public void render(SpriteBatch batch, SpriteLibrary sprites) {
        int ts = WorldMap.TILE_SIZE;
        for (CropPlot plot : plots.values()) {
            float px = plot.tileX * ts;
            float py = plot.tileY * ts;

            if (plot.watered) {
                batch.setColor(0.45f, 0.72f, 1f, 0.38f);
                batch.draw(sprites.get("pixel"), px + 2, py + 2, ts - 4, ts - 4);
                batch.setColor(Color.WHITE);
            }

            String prefix = (plot.seedType == ItemType.LAVENDER_SEED) ? "lav_stage_" : "moon_stage_";
            batch.draw(sprites.get(prefix + plot.stage), px + 2, py + 2, 28, 28);
        }
    }
}
