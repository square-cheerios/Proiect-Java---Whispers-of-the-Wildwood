package com.wildwood.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.config.GameConfig;

import java.util.EnumMap;
import java.util.Map;

/**
 * Lume open-world 80x50 cu 4 zone distincte:
 * Poiana Vrajitoarei, Padurea Fermecata, Satul si Tabara Regala.
 */
public class WorldMap implements Disposable {
    public static final int TILE_SIZE = GameConfig.TILE_SIZE;
    public static final int MAP_WIDTH = GameConfig.MAP_WIDTH;
    public static final int MAP_HEIGHT = GameConfig.MAP_HEIGHT;

    private final TileType[][] grid = new TileType[MAP_WIDTH][MAP_HEIGHT];
    private final Map<TileType, Texture> tileTextures = new EnumMap<>(TileType.class);

    public WorldMap() {
        generateTextures();
        buildOpenWorld();
    }

    private void generateTextures() {
        tileTextures.put(TileType.GRASS, makePixelTile(0x1f3d2bff, 0x284f37ff, 4));
        tileTextures.put(TileType.PATH, makePixelTile(0x7c5b3eff, 0x8f6b4bff, 4));
        tileTextures.put(TileType.STONE_PATH, makePixelTile(0x64748bff, 0x475569ff, 5));
        tileTextures.put(TileType.SOIL, makePixelTile(0x4b3324ff, 0x5c3f2dff, 3));
        tileTextures.put(TileType.RUINS, makePixelTile(0x4c4f5cff, 0x6b7080ff, 6));
        tileTextures.put(TileType.WATER, makePixelTile(0x285b7aff, 0x3b82a6ff, 5));
        tileTextures.put(TileType.TREE, makeTreeTile(false));
        tileTextures.put(TileType.MARKED_TREE, makeTreeTile(true));
        tileTextures.put(TileType.COTTAGE_WALL, makePixelTile(0x9e8266ff, 0x7d6249ff, 6));
        tileTextures.put(TileType.COTTAGE_ROOF, makePixelTile(0x52306dff, 0x6b3f8eff, 4));
        tileTextures.put(TileType.VILLAGE_WALL, makePixelTile(0xd6c7b2ff, 0xb8a68eff, 6));
        tileTextures.put(TileType.VILLAGE_ROOF, makePixelTile(0x9a3412ff, 0xc2410cff, 4));
        tileTextures.put(TileType.ROYAL_TENT, makePixelTile(0x991b1bff, 0xe0a938ff, 5));
    }

    private Texture makePixelTile(int baseHex, int accentHex, int step) {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(baseHex));
        pm.fill();
        pm.setColor(new Color(accentHex));
        for (int y = 0; y < TILE_SIZE; y += step) {
            for (int x = (y % (step * 2) == 0 ? 0 : step / 2); x < TILE_SIZE; x += step * 2) {
                pm.fillRectangle(x, y, 2, 2);
            }
        }
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return tex;
    }

    private Texture makeTreeTile(boolean marked) {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x1f3d2bff));
        pm.fill();
        pm.setColor(new Color(0x5c3a21ff));
        pm.fillRectangle(12, 2, 8, 12);
        pm.setColor(new Color(0x14291cff));
        pm.fillCircle(16, 19, 12);
        pm.setColor(new Color(0x234a31ff));
        pm.fillCircle(14, 21, 8);
        if (marked) {
            pm.setColor(new Color(0xe0a938ff));
            pm.fillRectangle(12, 6, 8, 3);
        }
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return tex;
    }

    private void buildOpenWorld() {
        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                boolean border = (x == 0 || y == 0 || x == MAP_WIDTH - 1 || y == MAP_HEIGHT - 1);
                grid[x][y] = border ? TileType.TREE : TileType.GRASS;
            }
        }

        // Poteca principala vest -> est (din Poiana Vrajitoarei pana in Sat)
        for (int x = 6; x <= 72; x++) {
            int py = 24 + (int) Math.round(Math.sin(x * 0.14) * 2.0);
            TileType pathType = (x >= 47) ? TileType.STONE_PATH : TileType.PATH;
            grid[x][py] = pathType;
            grid[x][py + 1] = pathType;
        }

        // Poteca secundara spre sud (izvor & Cerbul Stravechi)
        for (int y = 14; y <= 24; y++) {
            grid[26][y] = TileType.PATH;
            grid[27][y] = TileType.PATH;
        }

        // 1. POIANA VRAJITOAREI (vest)
        buildHouse(7, 29, 5, 3, TileType.COTTAGE_WALL, TileType.COTTAGE_ROOF);
        // Parcela de farming magic (14..19, 28..31)
        for (int x = 14; x <= 19; x++) {
            for (int y = 28; y <= 31; y++) {
                grid[x][y] = TileType.SOIL;
            }
        }
        // Iazul mic de langa casuta
        fillRect(5, 16, 4, 3, TileType.WATER);

        // 2. PADUREA FERMECATA & RUINE (centru)
        // Izvorul padurii (sud-centru)
        fillRect(21, 10, 6, 4, TileType.WATER);
        // Ruine antice in nord-centru
        fillRect(32, 36, 6, 5, TileType.RUINS);
        grid[32][40] = TileType.TREE;
        grid[37][40] = TileType.TREE;

        // Copaci raspanditi organic in padure
        MathUtils.random.setSeed(42L);
        for (int i = 0; i < 110; i++) {
            int tx = MathUtils.random(3, 44);
            int ty = MathUtils.random(3, MAP_HEIGHT - 4);
            if (grid[tx][ty] == TileType.GRASS && !(tx >= 6 && tx <= 21 && ty >= 23 && ty <= 34)) {
                grid[tx][ty] = (tx >= 36 && i % 3 == 0) ? TileType.MARKED_TREE : TileType.TREE;
            }
        }

        // 3. SATUL DE LA MARGINE (est)
        buildHouse(50, 30, 5, 3, TileType.VILLAGE_WALL, TileType.VILLAGE_ROOF); // Casa Apotecarei
        buildHouse(58, 17, 5, 3, TileType.VILLAGE_WALL, TileType.VILLAGE_ROOF); // Casa Satenilor
        fillRect(50, 22, 8, 5, TileType.STONE_PATH); // Piata satului

        // 4. TABARA REGALA & GARNIZOANA (extrema estica)
        buildHouse(66, 29, 5, 3, TileType.ROYAL_TENT, TileType.ROYAL_TENT);
        buildHouse(66, 17, 4, 3, TileType.ROYAL_TENT, TileType.ROYAL_TENT);
    }

    private void buildHouse(int x, int y, int w, int h, TileType wall, TileType roof) {
        for (int ix = x; ix < x + w; ix++) {
            grid[ix][y] = wall;
            for (int iy = y + 1; iy < y + h; iy++) {
                grid[ix][iy] = roof;
            }
        }
    }

    private void fillRect(int x, int y, int w, int h, TileType type) {
        for (int ix = x; ix < x + w; ix++) {
            for (int iy = y; iy < y + h; iy++) {
                if (ix > 0 && iy > 0 && ix < MAP_WIDTH - 1 && iy < MAP_HEIGHT - 1) {
                    grid[ix][iy] = type;
                }
            }
        }
    }

    public void render(SpriteBatch batch) {
        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                batch.draw(tileTextures.get(grid[x][y]), x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    public TileType getTileAt(int tileX, int tileY) {
        if (tileX < 0 || tileY < 0 || tileX >= MAP_WIDTH || tileY >= MAP_HEIGHT) {
            return TileType.TREE;
        }
        return grid[tileX][tileY];
    }

    public boolean isSolid(int tileX, int tileY) {
        return getTileAt(tileX, tileY).isSolid();
    }

    public boolean collidesWithWorld(Rectangle bounds) {
        int minX = (int) Math.floor(bounds.x / TILE_SIZE);
        int maxX = (int) Math.floor((bounds.x + bounds.width) / TILE_SIZE);
        int minY = (int) Math.floor(bounds.y / TILE_SIZE);
        int maxY = (int) Math.floor((bounds.y + bounds.height) / TILE_SIZE);

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                if (isSolid(x, y)) return true;
            }
        }
        return false;
    }

    public String getZoneName(float worldX) {
        int tx = (int) (worldX / TILE_SIZE);
        if (tx < 21) return "Poiana Vrajitoarei";
        if (tx < 47) return "Padurea Fermecata";
        if (tx < 64) return "Satul de la Margine";
        return "Tabara Regala";
    }

    public int getWorldWidth() {
        return MAP_WIDTH * TILE_SIZE;
    }

    public int getWorldHeight() {
        return MAP_HEIGHT * TILE_SIZE;
    }

    @Override
    public void dispose() {
        for (Texture tex : tileTextures.values()) {
            tex.dispose();
        }
    }
}
