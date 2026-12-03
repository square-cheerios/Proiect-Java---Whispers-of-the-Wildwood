package com.wildwood.world;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.config.GameConfig;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Lume open-world 80x50 generata procedural pe baza unui seed (worldSeed).
 * Pastreaza cele 4 regiuni principale conectate prin poteci, dar variaza
 * relieful, padurea, lacurile, ruinele si copacii marcati in functie de seed.
 */
public class WorldMap implements Disposable {
    public static final int TILE_SIZE = GameConfig.TILE_SIZE;
    public static final int MAP_WIDTH = GameConfig.MAP_WIDTH;
    public static final int MAP_HEIGHT = GameConfig.MAP_HEIGHT;

    private final long seed;
    private final TileType[][] grid = new TileType[MAP_WIDTH][MAP_HEIGHT];
    private final Map<TileType, Texture> tileTextures = new EnumMap<>(TileType.class);

    public WorldMap(long seed) {
        this.seed = seed;
        generateTextures();
        buildProceduralWorld(seed);
    }

    private void generateTextures() {
        tileTextures.put(TileType.GRASS, makeGrassTile());
        tileTextures.put(TileType.PATH, makePixelTile(0x7c5b3eff, 0x916c4bff, 4));
        tileTextures.put(TileType.STONE_PATH, makeStonePathTile());
        tileTextures.put(TileType.SOIL, makePixelTile(0x4b3324ff, 0x5c3f2dff, 3));
        tileTextures.put(TileType.RUINS, makeRuinsTile());
        tileTextures.put(TileType.WATER, makeWaterTile());
        tileTextures.put(TileType.TREE, makeTreeTile(false));
        tileTextures.put(TileType.MARKED_TREE, makeTreeTile(true));
        tileTextures.put(TileType.COTTAGE_WALL, makeCottageWallTile());
        tileTextures.put(TileType.COTTAGE_ROOF, makePixelTile(0x52306dff, 0x6b3f8eff, 4));
        tileTextures.put(TileType.VILLAGE_WALL, makeVillageWallTile());
        tileTextures.put(TileType.VILLAGE_ROOF, makePixelTile(0x9a3412ff, 0xc2410cff, 4));
        tileTextures.put(TileType.ROYAL_TENT, makeRoyalTentTile());
    }

    private Texture makeGrassTile() {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x1f3d2bff));
        pm.fill();
        pm.setColor(new Color(0x284f37ff));
        for (int y = 0; y < TILE_SIZE; y += 4) {
            for (int x = (y % 8 == 0 ? 0 : 2); x < TILE_SIZE; x += 8) {
                pm.fillRectangle(x, y, 2, 2);
            }
        }
        // Flori discrete pe iarba
        pm.setColor(new Color(0xa78bfaff));
        pm.fillRectangle(6, 8, 2, 2);
        pm.setColor(new Color(0xfde047ff));
        pm.fillRectangle(22, 20, 2, 2);
        return finishTex(pm);
    }

    private Texture makeStonePathTile() {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x64748bff));
        pm.fill();
        pm.setColor(new Color(0x475569ff));
        pm.drawRectangle(1, 1, 14, 14);
        pm.drawRectangle(16, 16, 14, 14);
        pm.setColor(new Color(0x94a3b8ff));
        pm.fillRectangle(4, 18, 6, 4);
        pm.fillRectangle(20, 5, 6, 4);
        return finishTex(pm);
    }

    private Texture makeRuinsTile() {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x3f4350ff));
        pm.fill();
        pm.setColor(new Color(0x646a7dff));
        pm.fillRectangle(2, 2, 12, 12);
        pm.fillRectangle(18, 16, 12, 12);
        pm.setColor(new Color(0x2d4f3aff)); // muschi pe ruine
        pm.fillRectangle(10, 12, 5, 4);
        return finishTex(pm);
    }

    private Texture makeWaterTile() {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x225373ff));
        pm.fill();
        pm.setColor(new Color(0x38bdf8ff));
        pm.fillRectangle(4, 8, 8, 2);
        pm.fillRectangle(18, 22, 9, 2);
        return finishTex(pm);
    }

    private Texture makeCottageWallTile() {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x9e8266ff));
        pm.fill();
        pm.setColor(new Color(0x5c3a21ff));
        pm.fillRectangle(0, 0, TILE_SIZE, 3);
        // Fereastra luminoasa
        pm.setColor(new Color(0xfef08aff));
        pm.fillRectangle(11, 11, 10, 10);
        pm.setColor(new Color(0x5c3a21ff));
        pm.drawRectangle(11, 11, 10, 10);
        return finishTex(pm);
    }

    private Texture makeVillageWallTile() {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0xd6c7b2ff));
        pm.fill();
        pm.setColor(new Color(0x78553aff));
        pm.fillRectangle(0, 0, 3, TILE_SIZE);
        pm.fillRectangle(TILE_SIZE - 3, 0, 3, TILE_SIZE);
        pm.setColor(new Color(0xfde68aff));
        pm.fillRectangle(12, 12, 8, 8);
        return finishTex(pm);
    }

    private Texture makeRoyalTentTile() {
        Pixmap pm = new Pixmap(TILE_SIZE, TILE_SIZE, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x991b1bff));
        pm.fill();
        pm.setColor(new Color(0xe0a938ff));
        pm.fillRectangle(0, 14, TILE_SIZE, 4);
        pm.fillRectangle(14, 0, 4, TILE_SIZE);
        return finishTex(pm);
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
        return finishTex(pm);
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
        return finishTex(pm);
    }

    private Texture finishTex(Pixmap pm) {
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return tex;
    }

    private void buildProceduralWorld(long worldSeed) {
        Random rng = new Random(worldSeed);

        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                boolean border = (x == 0 || y == 0 || x == MAP_WIDTH - 1 || y == MAP_HEIGHT - 1);
                grid[x][y] = border ? TileType.TREE : TileType.GRASS;
            }
        }

        // Poteca principala variata dupa seed
        double phase = rng.nextDouble() * Math.PI * 2.0;
        double freq = 0.10 + rng.nextDouble() * 0.08;
        for (int x = 6; x <= 72; x++) {
            int py = 24 + (int) Math.round(Math.sin(x * freq + phase) * 2.5);
            TileType pathType = (x >= 47) ? TileType.STONE_PATH : TileType.PATH;
            grid[x][py] = pathType;
            grid[x][py + 1] = pathType;
        }

        // Poteca spre sud (izvor & Cerbul Stravechi)
        int deerPathX = 24 + rng.nextInt(5);
        for (int y = 12; y <= 24; y++) {
            grid[deerPathX][y] = TileType.PATH;
            grid[deerPathX + 1][y] = TileType.PATH;
        }

        // 1. POIANA VRAJITOAREI (vest)
        buildHouse(7, 29, 5, 3, TileType.COTTAGE_WALL, TileType.COTTAGE_ROOF);
        for (int x = 14; x <= 19; x++) {
            for (int y = 28; y <= 31; y++) {
                grid[x][y] = TileType.SOIL;
            }
        }
        fillRect(5, 16 + rng.nextInt(3), 4, 3, TileType.WATER);

        // 2. PADUREA FERMECATA (centru) - lac si ruine variate de seed
        int lakeX = 19 + rng.nextInt(5);
        int lakeY = 8 + rng.nextInt(4);
        fillRect(lakeX, lakeY, 6, 4, TileType.WATER);

        int ruinX = 29 + rng.nextInt(8);
        int ruinY = 34 + rng.nextInt(6);
        fillRect(ruinX, ruinY, 6, 5, TileType.RUINS);

        // Copaci generati procedural din seed (fara sa blocheze potecile sau zonele cheie)
        for (int i = 0; i < 150; i++) {
            int tx = 2 + rng.nextInt(43);
            int ty = 2 + rng.nextInt(MAP_HEIGHT - 4);
            boolean inCottageClear = (tx >= 5 && tx <= 21 && ty >= 22 && ty <= 34);
            boolean inDeerClear = (tx >= 22 && tx <= 30 && ty >= 12 && ty <= 19);
            if (!inCottageClear && !inDeerClear && grid[tx][ty] == TileType.GRASS) {
                grid[tx][ty] = (tx >= 35 && rng.nextInt(3) == 0) ? TileType.MARKED_TREE : TileType.TREE;
            }
        }

        // 3. SATUL DE LA MARGINE (est)
        buildHouse(50, 30, 5, 3, TileType.VILLAGE_WALL, TileType.VILLAGE_ROOF);
        buildHouse(58, 17, 5, 3, TileType.VILLAGE_WALL, TileType.VILLAGE_ROOF);
        fillRect(50, 22, 8, 5, TileType.STONE_PATH);

        // 4. TABARA REGALA (extrema estica)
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
                if (ix > 1 && iy > 1 && ix < MAP_WIDTH - 2 && iy < MAP_HEIGHT - 2) {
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

    public long getSeed() {
        return seed;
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
