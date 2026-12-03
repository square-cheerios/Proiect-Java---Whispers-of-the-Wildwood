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

import java.util.List;

/**
 * Randeaza un minimap live (coltul dreapta-jos) al lumii 80x50,
 * cu pozitia jucatorului si a NPC-urilor.
 */
public class MinimapRenderer implements Disposable {
    private static final int SCALE = 2; // 80*2 = 160px, 50*2 = 100px
    private final Texture mapTexture;
    private final Texture dotTexture;

    public MinimapRenderer(WorldMap map) {
        Pixmap pm = new Pixmap(WorldMap.MAP_WIDTH * SCALE, WorldMap.MAP_HEIGHT * SCALE, Pixmap.Format.RGBA8888);
        for (int x = 0; x < WorldMap.MAP_WIDTH; x++) {
            for (int y = 0; y < WorldMap.MAP_HEIGHT; y++) {
                pm.setColor(colorFor(map.getTileAt(x, y)));
                // In Pixmap Y=0 este sus, deci inversam Y pentru orientare corecta
                int py = (WorldMap.MAP_HEIGHT - 1 - y) * SCALE;
                pm.fillRectangle(x * SCALE, py, SCALE, SCALE);
            }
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
            case RUINS: return new Color(0x6b7280ff);
            case COTTAGE_WALL:
            case COTTAGE_ROOF: return new Color(0x7e22ceff);
            case VILLAGE_WALL:
            case VILLAGE_ROOF: return new Color(0xc2410cff);
            case ROYAL_TENT: return new Color(0xdc2626ff);
            default: return new Color(0x22543dff);
        }
    }

    public void render(SpriteBatch batch, float screenX, float screenY, Player player, List<Npc> npcs) {
        float w = WorldMap.MAP_WIDTH * SCALE;
        float h = WorldMap.MAP_HEIGHT * SCALE;

        batch.setColor(0.05f, 0.04f, 0.1f, 0.9f);
        batch.draw(dotTexture, screenX - 3, screenY - 3, w + 6, h + 6);
        batch.setColor(Color.WHITE);
        batch.draw(mapTexture, screenX, screenY, w, h);

        for (Npc npc : npcs) {
            float nx = screenX + (npc.getCenterX() / GameConfig.TILE_SIZE) * SCALE;
            float ny = screenY + (npc.getCenterY() / GameConfig.TILE_SIZE) * SCALE;
            batch.setColor("king".equals(npc.getId()) ? new Color(0xfacc15ff) : new Color(0x38bdf8ff));
            batch.draw(dotTexture, nx - 2, ny - 2, 4, 4);
        }

        float px = screenX + (player.getCenterX() / GameConfig.TILE_SIZE) * SCALE;
        float py = screenY + (player.getCenterY() / GameConfig.TILE_SIZE) * SCALE;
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
