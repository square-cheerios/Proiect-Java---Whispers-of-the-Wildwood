package com.wildwood.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.config.GameConfig;
import com.wildwood.entities.Npc;
import com.wildwood.entities.Player;
import com.wildwood.world.TileType;
import com.wildwood.world.WorldMap;
import com.wildwood.world.WorldProp;

import java.util.List;

/**
 * Minimap live pentru lumea 160x110 (afiseaza terenul, cladirile, NPC-urile si jucatorul).
 */
public class MinimapRenderer implements Disposable {
    private static final float DRAW_W = 192f;
    private static final float DRAW_H = 132f;
    private final Texture mapTexture;
    private final Texture dotTexture;

    public MinimapRenderer(WorldMap map) {
        Pixmap pm = new Pixmap(WorldMap.MAP_WIDTH, WorldMap.MAP_HEIGHT, Pixmap.Format.RGBA8888);
        for (int x = 0; x < WorldMap.MAP_WIDTH; x++) {
            for (int y = 0; y < WorldMap.MAP_HEIGHT; y++) {
                pm.setColor(colorFor(map.getTileAt(x, y)));
                int py = WorldMap.MAP_HEIGHT - 1 - y;
                pm.drawPixel(x, py);
            }
        }
        // Desenam reperele (cladiri/copaci) pe minimap
        for (WorldProp p : map.getProps()) {
            int tx = Math.max(0, Math.min(WorldMap.MAP_WIDTH - 1, (int) (p.x / GameConfig.TILE_SIZE)));
            int ty = Math.max(0, Math.min(WorldMap.MAP_HEIGHT - 1, (int) (p.y / GameConfig.TILE_SIZE)));
            int py = WorldMap.MAP_HEIGHT - 1 - ty;
            if (p.width >= 120) pm.setColor(new Color(0xdc2626ff)); // Castel / Casuta
            else if (p.width >= 80) pm.setColor(new Color(0xea580cff)); // Case / Foisor
            else if (p.marked) pm.setColor(new Color(0xf59e0bff)); // Cioturi
            else pm.setColor(new Color(0x14331fff)); // Copaci
            pm.fillRectangle(tx, Math.max(0, py - 1), p.width >= 80 ? 3 : 2, p.width >= 80 ? 3 : 2);
        }

        mapTexture = new Texture(pm);
        mapTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();

        Pixmap dotPm = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        dotPm.setColor(Color.WHITE);
        dotPm.fill();
        dotTexture = new Texture(dotPm);
        dotPm.dispose();
    }

    private Color colorFor(TileType t) {
        switch (t) {
            case TREE: return new Color(0x14331fff);
            case MARKED_TREE: return new Color(0xb45309ff);
            case PATH: return new Color(0x8c6239ff);
            case STONE_PATH: return new Color(0x64748bff);
            case SOIL: return new Color(0x5c3a21ff);
            case WATER: return new Color(0x2563ebff);
            case RUINS: return new Color(0x1b4332ff);
            default: return new Color(0x2d6a4fff);
        }
    }

    public void render(SpriteBatch batch, float screenX, float screenY, Player player, List<Npc> npcs) {
        renderLarge(batch, screenX, screenY, DRAW_W, DRAW_H, player, npcs, n -> false);
    }

    public void renderLarge(SpriteBatch batch, float screenX, float screenY, float width, float height, Player player, List<Npc> npcs, java.util.function.Predicate<Npc> quest) {
        batch.setColor(0.05f, 0.04f, 0.1f, 0.9f);
        batch.draw(dotTexture, screenX - 3, screenY - 3, width + 6, height + 6);
        batch.setColor(Color.WHITE);
        batch.draw(mapTexture, screenX, screenY, width, height);

        float sx = width / (WorldMap.MAP_WIDTH * GameConfig.TILE_SIZE);
        float sy = height / (WorldMap.MAP_HEIGHT * GameConfig.TILE_SIZE);

        for (Npc npc : npcs) {
            float nx = screenX + npc.getCenterX() * sx;
            float ny = screenY + npc.getCenterY() * sy;
            batch.setColor("king".equals(npc.getId()) ? new Color(0xfacc15ff) : new Color(0x38bdf8ff));
            if (quest.test(npc)) batch.setColor(Color.YELLOW);
            float size = width > 300 ? 8 : 4;
            batch.draw(dotTexture, nx - size/2, ny - size/2, size, size);
        }

        float px = screenX + player.getCenterX() * sx;
        float py = screenY + player.getCenterY() * sy;
        batch.setColor(new Color(0xe879f9ff));
        batch.draw(dotTexture, px - 2.5f, py - 2.5f, 5, 5);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        mapTexture.dispose();
        dotTexture.dispose();
    }
}
