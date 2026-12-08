package com.wildwood.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.config.GameConfig;
import com.wildwood.graphics.SpriteLibrary;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Lume open-world 120x80 cu tile-uri reale din assets/pack/,
 * apa animata (4 cadre), cladiri (casuta vrajitoarei, sat, castel regal),
 * copaci magici si generare procedurala pe baza de seed.
 */
public class WorldMap implements Disposable {
    public static final int TILE_SIZE = GameConfig.TILE_SIZE;
    public static final int MAP_WIDTH = GameConfig.MAP_WIDTH;
    public static final int MAP_HEIGHT = GameConfig.MAP_HEIGHT;

    private final long seed;
    private final TileType[][] grid = new TileType[MAP_WIDTH][MAP_HEIGHT];
    private final Map<TileType, Texture> tileTextures = new EnumMap<>(TileType.class);
    private final Texture[] waterFrames = new Texture[4];
    private final List<WorldProp> props = new ArrayList<>();
    private float waterAnimTime = 0f;

    public WorldMap(long seed, SpriteLibrary sprites) {
        this.seed = seed;
        loadTileTextures();
        buildProceduralWorld(seed, sprites);
    }

    private Texture loadTile(String path) {
        Texture t = new Texture(Gdx.files.internal(path));
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return t;
    }

    private void loadTileTextures() {
        tileTextures.put(TileType.GRASS, loadTile("pack/wildwood_sprites/tiles/grama_1.png"));
        tileTextures.put(TileType.PATH, loadTile("pack/wildwood_sprites/tiles/pamant_poteca.png"));
        tileTextures.put(TileType.STONE_PATH, loadTile("pack/wildwood_sprites/tiles/pavaj.png"));
        tileTextures.put(TileType.SOIL, loadTile("pack/wildwood_sprites/tiles/sol_arat.png"));
        tileTextures.put(TileType.RUINS, loadTile("pack/wildwood_sprites/tiles/iarba_padure.png"));

        for (int i = 0; i < 4; i++) {
            waterFrames[i] = loadTile("pack/wildwood_sprites/tiles/apa_" + i + ".png");
        }
        tileTextures.put(TileType.WATER, waterFrames[0]);

        Texture forestGrass = loadTile("pack/wildwood_sprites/tiles/grama_flori.png");
        tileTextures.put(TileType.TREE, forestGrass);
        tileTextures.put(TileType.MARKED_TREE, forestGrass);
        tileTextures.put(TileType.COTTAGE_WALL, forestGrass);
        tileTextures.put(TileType.COTTAGE_ROOF, forestGrass);
        tileTextures.put(TileType.VILLAGE_WALL, forestGrass);
        tileTextures.put(TileType.VILLAGE_ROOF, forestGrass);
        tileTextures.put(TileType.ROYAL_TENT, forestGrass);
    }

    private void buildProceduralWorld(long worldSeed, SpriteLibrary sprites) {
        Random rng = new Random(worldSeed);

        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                boolean border = (x == 0 || y == 0 || x == MAP_WIDTH - 1 || y == MAP_HEIGHT - 1);
                grid[x][y] = border ? TileType.TREE : (x >= 26 && x <= 70 ? TileType.RUINS : TileType.GRASS);
            }
        }

        // Poteca principala vest -> est
        double phase = rng.nextDouble() * Math.PI * 2.0;
        double freq = 0.07 + rng.nextDouble() * 0.05;
        for (int x = 8; x <= 106; x++) {
            int py = 40 + (int) Math.round(Math.sin(x * freq + phase) * 3.0);
            TileType pathType = (x >= 72) ? TileType.STONE_PATH : TileType.PATH;
            grid[x][py] = pathType;
            grid[x][py + 1] = pathType;
        }

        // Poteca sud spre Izvor & Vulpea/Cerbul Stravechi
        int deerPathX = 36 + rng.nextInt(6);
        for (int y = 18; y <= 40; y++) {
            grid[deerPathX][y] = TileType.PATH;
            grid[deerPathX + 1][y] = TileType.PATH;
        }

        // Poteca nord spre Copacul Magic
        int magicPathX = 50 + rng.nextInt(6);
        for (int y = 40; y <= 60; y++) {
            grid[magicPathX][y] = TileType.PATH;
            grid[magicPathX + 1][y] = TileType.PATH;
        }

        // 1. POIANA VRAJITOAREI (vest) - Casuta Vrajitoarei + Gradina
        props.add(new WorldProp(sprites.get("casa_vrajitoarei"),
                9 * TILE_SIZE, 45 * TILE_SIZE, 112f, 112f, 14f, 44f, false));
        props.add(new WorldProp(sprites.get("indicator"),
                15 * TILE_SIZE, 43 * TILE_SIZE, 28f, 32f, 8f, 10f, false));
        props.add(new WorldProp(sprites.get("butoi"),
                13.5f * TILE_SIZE, 45 * TILE_SIZE, 24f, 28f, 4f, 12f, false));

        for (int x = 18; x <= 24; x++) {
            for (int y = 44; y <= 48; y++) {
                grid[x][y] = TileType.SOIL;
            }
        }
        fillRect(6, 29 + rng.nextInt(4), 5, 4, TileType.WATER);

        // 2. PADUREA FERMECATA (centru) - Lacuri + Copac Magic + Foisor
        int lakeX = 28 + rng.nextInt(8);
        int lakeY = 12 + rng.nextInt(5);
        fillRect(lakeX, lakeY, 8, 5, TileType.WATER);

        int lake2X = 46 + rng.nextInt(8);
        int lake2Y = 14 + rng.nextInt(5);
        fillRect(lake2X, lake2Y, 5, 4, TileType.WATER);

        props.add(new WorldProp(sprites.get("copac_magic"),
                magicPathX * TILE_SIZE - 16f, 61 * TILE_SIZE, 96f, 96f, 24f, 32f, false));
        props.add(new WorldProp(sprites.get("foisor"),
                33 * TILE_SIZE, 54 * TILE_SIZE, 88f, 88f, 16f, 28f, false));

        // Copaci reali generati procedural pe seed (brazi, copaci verzi, roz, toamna, cioturi)
        String[] treeKeys = {"brad", "copac_verde", "copac_roz", "copac_toamna"};
        for (int i = 0; i < 240; i++) {
            int tx = 3 + rng.nextInt(66);
            int ty = 3 + rng.nextInt(MAP_HEIGHT - 6);
            boolean clearCottage = (tx >= 6 && tx <= 27 && ty >= 36 && ty <= 53);
            boolean clearDeer = (tx >= 32 && tx <= 46 && ty >= 16 && ty <= 26);
            boolean clearMagic = (tx >= magicPathX - 4 && tx <= magicPathX + 5 && ty >= 58 && ty <= 66);
            TileType t = grid[tx][ty];
            if (!clearCottage && !clearDeer && !clearMagic && (t == TileType.GRASS || t == TileType.RUINS)) {
                String key = treeKeys[rng.nextInt(treeKeys.length)];
                boolean isStump = (tx >= 52 && rng.nextInt(4) == 0);
                if (isStump) {
                    props.add(new WorldProp(sprites.get("ciot"),
                            tx * TILE_SIZE, ty * TILE_SIZE, 32f, 32f, 6f, 14f, true));
                } else {
                    props.add(new WorldProp(sprites.get(key),
                            tx * TILE_SIZE - 8f, ty * TILE_SIZE, 48f, 64f, 14f, 18f, false));
                }
            }
        }

        // Tufisuri si pietre decorative
        for (int i = 0; i < 60; i++) {
            int tx = 4 + rng.nextInt(90);
            int ty = 4 + rng.nextInt(MAP_HEIGHT - 8);
            if (grid[tx][ty] == TileType.GRASS || grid[tx][ty] == TileType.RUINS) {
                String key = rng.nextBoolean() ? "tufis" : "piatra_mare";
                props.add(new WorldProp(sprites.get(key),
                        tx * TILE_SIZE, ty * TILE_SIZE, 28f, 28f, 4f, 12f, false));
            }
        }

        // 3. SATUL DE LA MARGINE (est) - Case reale, Fantana, Tarabe de Piata
        fillRect(74, 35, 18, 8, TileType.STONE_PATH);
        props.add(new WorldProp(sprites.get("casa_albastra"),
                75 * TILE_SIZE, 44 * TILE_SIZE, 96f, 96f, 12f, 38f, false));
        props.add(new WorldProp(sprites.get("casa_rosie"),
                84 * TILE_SIZE, 44 * TILE_SIZE, 96f, 96f, 12f, 38f, false));
        props.add(new WorldProp(sprites.get("casa_albastra"),
                78 * TILE_SIZE, 26 * TILE_SIZE, 96f, 96f, 12f, 38f, false));
        props.add(new WorldProp(sprites.get("fantana"),
                81 * TILE_SIZE, 38 * TILE_SIZE, 48f, 48f, 8f, 20f, false));
        props.add(new WorldProp(sprites.get("taraba"),
                76 * TILE_SIZE, 39 * TILE_SIZE, 52f, 46f, 6f, 18f, false));
        props.add(new WorldProp(sprites.get("taraba"),
                85 * TILE_SIZE, 39 * TILE_SIZE, 52f, 46f, 6f, 18f, false));

        // 4. PALATUL / CASTELUL REGAL (extrema estica)
        fillRect(97, 36, 16, 8, TileType.STONE_PATH);
        props.add(new WorldProp(sprites.get("castel"),
                100 * TILE_SIZE, 43 * TILE_SIZE, 160f, 160f, 18f, 64f, false));
        props.add(new WorldProp(sprites.get("stalp"),
                98 * TILE_SIZE, 42 * TILE_SIZE, 24f, 44f, 6f, 10f, false));
        props.add(new WorldProp(sprites.get("stalp"),
                106 * TILE_SIZE, 42 * TILE_SIZE, 24f, 44f, 6f, 10f, false));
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

    public void update(float delta) {
        waterAnimTime += delta;
    }

    public void renderTerrain(SpriteBatch batch) {
        int waterIdx = ((int) (waterAnimTime * 3f)) % 4;
        Texture waterTex = waterFrames[waterIdx];
        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                TileType t = grid[x][y];
                Texture tex = (t == TileType.WATER) ? waterTex : tileTextures.get(t);
                batch.draw(tex, x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    public List<WorldProp> getProps() {
        return props;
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

        for (WorldProp p : props) {
            if (p.hitbox != null && bounds.overlaps(p.hitbox)) {
                return true;
            }
        }
        return false;
    }

    public String getZoneName(float worldX) {
        int tx = (int) (worldX / TILE_SIZE);
        if (tx < 27) return "Poiana Vrajitoarei";
        if (tx < 71) return "Padurea Fermecata";
        if (tx < 96) return "Satul de la Margine";
        return "Castelul Regal";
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
        for (Texture wf : waterFrames) {
            wf.dispose();
        }
    }
}
