package com.wildwood.world;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.GridPoint2;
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
 * Lume open-world masiva 160x110 (5120x3520 px) generata diferit in functie de seed.
 * Foloseste o matrice occupied[][] pentru aliniere curata a tuturor cladirilor,
 * copacilor, lacurilor si potecilor (fara suprapuneri).
 */
public class WorldMap implements Disposable {
    public static final int TILE_SIZE = GameConfig.TILE_SIZE;
    public static final int MAP_WIDTH = GameConfig.MAP_WIDTH;
    public static final int MAP_HEIGHT = GameConfig.MAP_HEIGHT;

    private final long seed;
    private final TileType[][] grid = new TileType[MAP_WIDTH][MAP_HEIGHT];
    private final boolean[][] occupied = new boolean[MAP_WIDTH][MAP_HEIGHT];
    private final Map<TileType, Texture> tileTextures = new EnumMap<>(TileType.class);
    private final Texture[] waterFrames = new Texture[4];
    private final List<WorldProp> props = new ArrayList<>();
    private float waterAnimTime = 0f;

    // Coordonate cheie calculate dinamic din seed (pentru alinierea perfecta a NPC-urilor)
    public final GridPoint2 witchSpawnTile = new GridPoint2();
    public final GridPoint2 cauldronTile = new GridPoint2();
    public final GridPoint2 cottageDoorTile = new GridPoint2();
    public final GridPoint2 foresterTile = new GridPoint2();
    public final GridPoint2 foxTile = new GridPoint2();
    public final GridPoint2 villagePlazaTile = new GridPoint2();
    public final GridPoint2 castleGateTile = new GridPoint2();
    public final GridPoint2[] villageHouseDoorTiles = { new GridPoint2(), new GridPoint2(), new GridPoint2(), new GridPoint2() };
    public final GridPoint2 pastureTile = new GridPoint2();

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

        Texture flowerGrass = loadTile("pack/wildwood_sprites/tiles/grama_flori.png");
        tileTextures.put(TileType.TREE, flowerGrass);
        tileTextures.put(TileType.MARKED_TREE, flowerGrass);
        tileTextures.put(TileType.COTTAGE_WALL, flowerGrass);
        tileTextures.put(TileType.COTTAGE_ROOF, flowerGrass);
        tileTextures.put(TileType.VILLAGE_WALL, flowerGrass);
        tileTextures.put(TileType.VILLAGE_ROOF, flowerGrass);
        tileTextures.put(TileType.ROYAL_TENT, flowerGrass);
    }

    private void buildProceduralWorld(long worldSeed, SpriteLibrary sprites) {
        Random rng = new Random(worldSeed);

        for (int x = 0; x < MAP_WIDTH; x++) {
            for (int y = 0; y < MAP_HEIGHT; y++) {
                boolean border = (x <= 1 || y <= 1 || x >= MAP_WIDTH - 2 || y >= MAP_HEIGHT - 2);
                grid[x][y] = border ? TileType.TREE : (x >= 36 && x <= 94 ? TileType.RUINS : TileType.GRASS);
                occupied[x][y] = border;
            }
        }

        // Inaltimi variate de seed pentru Poiana (vest), Padure (centru), Sat & Castel (est)
        int poianaY = 44 + rng.nextInt(22);      // 44..65
        int villageY = 42 + rng.nextInt(24);     // 42..65
        int castleY = 42 + rng.nextInt(24);      // 42..65
        int foxY = 18 + rng.nextInt(12);         // 18..29 (sudul padurii)
        int foxX = 48 + rng.nextInt(14);         // 48..61
        int magicX = 64 + rng.nextInt(14);       // 64..77 (nordul padurii)
        int magicY = 78 + rng.nextInt(12);       // 78..89

        // 1. POIANA VRAJITOAREI (Vest: x = 10..34)
        int cottageX = 12;
        int cottageY = poianaY + 2;
        reserveRect(cottageX - 2, cottageY - 4, 16, 12);
        props.add(new WorldProp(sprites.get("casa_vrajitoarei"),
                cottageX * TILE_SIZE, cottageY * TILE_SIZE, 128f, 128f, 16f, 48f, false));

        witchSpawnTile.set(cottageX + 1, cottageY - 2);
        cottageDoorTile.set(cottageX + 2, cottageY);
        cauldronTile.set(cottageX + 5, cottageY);

        props.add(new WorldProp(sprites.get("butoi"),
                (cottageX + 4) * TILE_SIZE, cottageY * TILE_SIZE, 28f, 32f, 4f, 12f, false));
        props.add(new WorldProp(sprites.get("indicator"),
                (cottageX + 6) * TILE_SIZE, (cottageY - 2) * TILE_SIZE, 32f, 32f, 8f, 10f, false));

        // Gradina de farming aliniata la grid (8x4)
        int gardenX = cottageX + 8;
        int gardenY = cottageY - 1;
        reserveRect(gardenX - 1, gardenY - 1, 10, 6);
        for (int x = gardenX; x < gardenX + 8; x++) {
            for (int y = gardenY; y < gardenY + 4; y++) {
                grid[x][y] = TileType.SOIL;
            }
        }

        // Gard in jurul gradinii (poarta spre sud)
        addFenceRing(sprites, gardenX - 1, gardenY - 1, 10, 6, gardenX + 3);

        // Iazul poienii
        int pondX = 9 + rng.nextInt(4);
        int pondY = poianaY - 10;
        fillWater(pondX, pondY, 6, 4);

        // 2. DRUM PRINCIPAL (Vest -> Sat -> Castel) cu curbura variata pe seed
        int midY = 50 + rng.nextInt(10);
        carvePath(cottageX + 2, cottageY - 4, 55, midY, TileType.PATH);
        carvePath(55, midY, 104, villageY, TileType.PATH);
        carvePath(104, villageY, 134, castleY, TileType.STONE_PATH);

        // Drum secundar spre Vulpea Straveche (sud) si Copacul Magic (nord)
        carvePath(55, midY, foxX, foxY + 2, TileType.PATH);
        carvePath(66, midY, magicX + 1, magicY - 2, TileType.PATH);

        // 3. PADUREA FERMECATA (Centru)
        // Poiana Vulpii Stravechi + Lacul padurii
        reserveRect(foxX - 4, foxY - 4, 12, 10);
        foxTile.set(foxX, foxY);
        fillWater(foxX - 10, foxY - 2, 7, 5);

        // Poiana Copacului Magic & Foisorului
        reserveRect(magicX - 4, magicY - 3, 12, 10);
        props.add(new WorldProp(sprites.get("copac_magic"),
                magicX * TILE_SIZE, magicY * TILE_SIZE, 96f, 96f, 24f, 32f, false));
        props.add(new WorldProp(sprites.get("foisor"),
                (magicX - 6) * TILE_SIZE, (magicY - 2) * TILE_SIZE, 96f, 96f, 16f, 32f, false));
        props.add(new WorldProp(sprites.get("masa"),
                (magicX - 3) * TILE_SIZE, (magicY - 3) * TILE_SIZE, 32f, 32f, 4f, 14f, false));

        foresterTile.set(55, midY + 2);

        // Lac secundar in nord-estul padurii
        fillWater(76 + rng.nextInt(8), 72 + rng.nextInt(10), 7, 5);

        // 4. SATUL DE LA MARGINE (x = 98..124) - Piata aliniata curat
        int vx = 100;
        int vy = villageY;
        villagePlazaTile.set(vx + 6, vy + 2);
        reserveRect(vx - 2, vy - 10, 26, 24);

        // Piata pavata 16x8
        fillTerrain(vx, vy, 16, 7, TileType.STONE_PATH);
        // Fantana in centrul pietei
        props.add(new WorldProp(sprites.get("fantana"),
                (vx + 7) * TILE_SIZE, (vy + 2) * TILE_SIZE, 48f, 48f, 8f, 20f, false));
        // Tarabe de piata aliniate simetric
        props.add(new WorldProp(sprites.get("taraba"),
                (vx + 2) * TILE_SIZE, (vy + 4) * TILE_SIZE, 56f, 48f, 6f, 18f, false));
        props.add(new WorldProp(sprites.get("taraba"),
                (vx + 11) * TILE_SIZE, (vy + 4) * TILE_SIZE, 56f, 48f, 6f, 18f, false));

        // 4 Case in sat aliniate de jur imprejurul pietei
        props.add(new WorldProp(sprites.get("casa_albastra"),
                (vx + 1) * TILE_SIZE, (vy + 8) * TILE_SIZE, 96f, 96f, 12f, 38f, false));
        props.add(new WorldProp(sprites.get("casa_rosie"),
                (vx + 10) * TILE_SIZE, (vy + 8) * TILE_SIZE, 96f, 96f, 12f, 38f, false));
        props.add(new WorldProp(sprites.get("casa_rosie"),
                (vx + 1) * TILE_SIZE, (vy - 6) * TILE_SIZE, 96f, 96f, 12f, 38f, false));
        props.add(new WorldProp(sprites.get("casa_albastra"),
                (vx + 10) * TILE_SIZE, (vy - 6) * TILE_SIZE, 96f, 96f, 12f, 38f, false));
        villageHouseDoorTiles[0].set(vx + 2, vy + 8);
        villageHouseDoorTiles[1].set(vx + 11, vy + 8);
        villageHouseDoorTiles[2].set(vx + 2, vy - 6);
        villageHouseDoorTiles[3].set(vx + 11, vy - 6);

        // Pasunea animalelor (langa sat)
        pastureTile.set(vx + 6, vy - 13);
        reserveRect(vx, vy - 18, 16, 10);
        addFenceRing(sprites, vx, vy - 17, 16, 9, vx + 8);

        // 5. CASTELUL REGAL (Est: x = 132..152)
        int cx = 134;
        int cy = castleY;
        castleGateTile.set(cx + 2, cy + 1);
        reserveRect(cx - 3, cy - 6, 18, 18);
        fillTerrain(cx - 2, cy - 2, 14, 6, TileType.STONE_PATH);
        props.add(new WorldProp(sprites.get("castel"),
                cx * TILE_SIZE, (cy + 2) * TILE_SIZE, 160f, 160f, 18f, 64f, false));
        props.add(new WorldProp(sprites.get("stalp"),
                (cx - 1) * TILE_SIZE, (cy + 1) * TILE_SIZE, 24f, 44f, 6f, 10f, false));
        props.add(new WorldProp(sprites.get("stalp"),
                (cx + 6) * TILE_SIZE, (cy + 1) * TILE_SIZE, 24f, 44f, 6f, 10f, false));

        // 6. COPACI SI DECORATIUNI PROCEDURALE (doar pe celule neocupate!)
        String[] treeKeys = {"brad", "copac_verde", "copac_roz", "copac_toamna"};
        for (int i = 0; i < 650; i++) {
            int tx = 3 + rng.nextInt(MAP_WIDTH - 8);
            int ty = 3 + rng.nextInt(MAP_HEIGHT - 8);
            if (!isAreaFree(tx, ty, 2, 2)) continue;
            if (grid[tx][ty] != TileType.GRASS && grid[tx][ty] != TileType.RUINS) continue;

            reserveRect(tx, ty, 2, 2);
            String key = treeKeys[rng.nextInt(treeKeys.length)];
            boolean isStump = (tx >= 74 && tx <= 96 && rng.nextInt(4) == 0);
            if (isStump) {
                props.add(new WorldProp(sprites.get("ciot"),
                        tx * TILE_SIZE, ty * TILE_SIZE, 32f, 32f, 6f, 14f, true));
            } else {
                props.add(new WorldProp(sprites.get(key),
                        tx * TILE_SIZE - 8f, ty * TILE_SIZE, 48f, 64f, 14f, 18f, false));
            }
        }

        for (int i = 0; i < 110; i++) {
            int tx = 4 + rng.nextInt(MAP_WIDTH - 10);
            int ty = 4 + rng.nextInt(MAP_HEIGHT - 10);
            if (!occupied[tx][ty] && (grid[tx][ty] == TileType.GRASS || grid[tx][ty] == TileType.RUINS)) {
                occupied[tx][ty] = true;
                String key = rng.nextBoolean() ? "tufis" : "piatra_mare";
                props.add(new WorldProp(sprites.get(key),
                        tx * TILE_SIZE, ty * TILE_SIZE, 28f, 28f, 4f, 12f, false));
            }
        }
    }

    /** Deseneaza un gard dreptunghiular aliniat la grid, cu o poarta pe latura de jos. */
    private void addFenceRing(SpriteLibrary sprites, int x0, int y0, int w, int h, int gateX) {
        int x1 = x0 + w - 1;
        int y1 = y0 + h - 1;
        for (int x = x0; x <= x1; x++) {
            for (int row = 0; row < 2; row++) {
                boolean bottom = (row == 0);
                int y = bottom ? y0 : y1;
                String key;
                if (x == x0) key = bottom ? "fence_NE" : "fence_ES";
                else if (x == x1) key = bottom ? "fence_NW" : "fence_SW";
                else key = "fence_EW";
                if (bottom && x == gateX) key = "fence_gate";
                addFencePiece(sprites, key, x, y);
            }
        }
        for (int y = y0 + 1; y < y1; y++) {
            addFencePiece(sprites, "fence_NS", x0, y);
            addFencePiece(sprites, "fence_NS", x1, y);
        }
    }

    private void addFencePiece(SpriteLibrary sprites, String key, int x, int y) {
        TileType t = grid[x][y];
        // Pe poteci/apa nu punem gard (devine trecere naturala)
        if (t == TileType.PATH || t == TileType.STONE_PATH || t == TileType.WATER) return;
        boolean gate = "fence_gate".equals(key);
        props.add(new WorldProp(sprites.get(key), x * TILE_SIZE, y * TILE_SIZE, 32f, 32f, 0f, gate ? 0f : 10f, false));
    }

    private void carvePath(int x1, int y1, int x2, int y2, TileType type) {
        int cx = x1;
        int cy = y1;
        while (cx != x2 || cy != y2) {
            markPath(cx, cy, type);
            if (cx != x2) cx += Integer.compare(x2, cx);
            else cy += Integer.compare(y2, cy);
        }
        markPath(x2, y2, type);
    }

    private void markPath(int x, int y, TileType type) {
        for (int dx = 0; dx <= 1; dx++) {
            for (int dy = 0; dy <= 1; dy++) {
                int px = x + dx;
                int py = y + dy;
                if (px > 1 && py > 1 && px < MAP_WIDTH - 2 && py < MAP_HEIGHT - 2) {
                    grid[px][py] = type;
                    occupied[px][py] = true;
                }
            }
        }
    }

    private void fillWater(int x, int y, int w, int h) {
        reserveRect(x - 1, y - 1, w + 2, h + 2);
        fillTerrain(x, y, w, h, TileType.WATER);
    }

    private void fillTerrain(int x, int y, int w, int h, TileType type) {
        for (int ix = x; ix < x + w; ix++) {
            for (int iy = y; iy < y + h; iy++) {
                if (ix > 1 && iy > 1 && ix < MAP_WIDTH - 2 && iy < MAP_HEIGHT - 2) {
                    grid[ix][iy] = type;
                    occupied[ix][iy] = true;
                }
            }
        }
    }

    private void reserveRect(int x, int y, int w, int h) {
        for (int ix = x; ix < x + w; ix++) {
            for (int iy = y; iy < y + h; iy++) {
                if (ix >= 0 && iy >= 0 && ix < MAP_WIDTH && iy < MAP_HEIGHT) {
                    occupied[ix][iy] = true;
                }
            }
        }
    }

    private boolean isAreaFree(int x, int y, int w, int h) {
        for (int ix = x; ix < x + w; ix++) {
            for (int iy = y; iy < y + h; iy++) {
                if (ix < 2 || iy < 2 || ix >= MAP_WIDTH - 2 || iy >= MAP_HEIGHT - 2 || occupied[ix][iy]) {
                    return false;
                }
            }
        }
        return true;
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
        if (tx < 36) return "Poiana Vrajitoarei";
        if (tx < 95) return "Padurea Fermecata";
        if (tx < 128) return "Satul de la Margine";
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
        for (Texture tex : tileTextures.values()) tex.dispose();
        for (Texture wf : waterFrames) wf.dispose();
    }
}
