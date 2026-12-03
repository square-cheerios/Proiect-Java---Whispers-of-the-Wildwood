package com.wildwood.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.wildwood.graphics.SpriteLibrary;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;

import java.util.HashMap;
import java.util.Map;

/**
 * Sistem de farming magic: plantare seminte, udare, crestere in 3 etape si recoltare.
 */
public class FarmingSystem {
    public static class CropPlot {
        public final int tileX;
        public final int tileY;
        public final ItemType seedType;
        public int stage = 0; // 0 = samanta, 1 = lastar, 2 = matur
        public boolean watered = false;
        public float growthTimer = 0f;

        public CropPlot(int tileX, int tileY, ItemType seedType) {
            this.tileX = tileX;
            this.tileY = tileY;
            this.seedType = seedType;
        }
    }

    private static final float STAGE_DURATION = 10f;
    private final Map<String, CropPlot> plots = new HashMap<>();

    private String key(int tx, int ty) {
        return tx + "," + ty;
    }

    public void update(float delta) {
        for (CropPlot plot : plots.values()) {
            if (plot.watered && plot.stage < 2) {
                plot.growthTimer += delta;
                if (plot.growthTimer >= STAGE_DURATION) {
                    plot.growthTimer = 0f;
                    plot.stage++;
                    plot.watered = false;
                }
            }
        }
    }

    /** Avanseaza cu un stadiu toate plantele udate (folosit la somnul de noapte). */
    public void advanceNightGrowth() {
        for (CropPlot plot : plots.values()) {
            if (plot.watered && plot.stage < 2) {
                plot.stage++;
                plot.growthTimer = 0f;
                plot.watered = false;
            }
        }
    }

    /**
     * Interactioneaza cu tile-ul de sol: planteaza, uda sau recolteaza.
     * Returneaza un mesaj scurt pentru jucator sau null.
     */
    public String interact(int tileX, int tileY, WorldMap map, Inventory inv) {
        if (map.getTileAt(tileX, tileY) != TileType.SOIL) return null;

        String k = key(tileX, tileY);
        CropPlot existing = plots.get(k);

        // Recoltare daca planta e matura
        if (existing != null && existing.stage >= 2) {
            ItemType harvest = harvestFor(existing.seedType);
            inv.addItem(harvest, 1);
            plots.remove(k);
            return "+1 " + harvest.getDisplayName();
        }

        // Udare cu stropitoarea
        Inventory.Slot selected = inv.getSelectedSlot();
        if (existing != null && selected != null && selected.type == ItemType.WATERING_CAN) {
            if (!existing.watered) {
                existing.watered = true;
                return "Planta udata!";
            }
            return "Deja udata";
        }

        // Plantare samanta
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
            case WIND_SEED: return ItemType.WIND_LEAF;
            default: return ItemType.MOON_HERB;
        }
    }

    public void render(SpriteBatch batch, SpriteLibrary sprites) {
        int ts = WorldMap.TILE_SIZE;
        for (CropPlot plot : plots.values()) {
            float px = plot.tileX * ts;
            float py = plot.tileY * ts;

            if (plot.watered) {
                batch.setColor(0.55f, 0.72f, 1f, 0.35f);
                batch.draw(sprites.get("pixel"), px + 2, py + 2, ts - 4, ts - 4);
                batch.setColor(Color.WHITE);
            }

            String spriteKey = plot.stage == 0 ? "seed" : (plot.stage == 1 ? "crop_sprout" : "crop_mature");
            batch.draw(sprites.get(spriteKey), px + 6, py + 6, 20, 20);
        }
    }

    public Map<String, CropPlot> getPlots() {
        return plots;
    }
}
