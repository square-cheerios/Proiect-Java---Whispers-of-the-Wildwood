package com.wildwood.world;

/** Tipuri de tile-uri pentru harta open-world 80x50. */
public enum TileType {
    GRASS(false),
    PATH(false),
    STONE_PATH(false),
    SOIL(false),
    RUINS(false),
    TREE(true),
    MARKED_TREE(true),
    WATER(true),
    COTTAGE_WALL(true),
    COTTAGE_ROOF(true),
    VILLAGE_WALL(true),
    VILLAGE_ROOF(true),
    ROYAL_TENT(true);

    private final boolean solid;

    TileType(boolean solid) {
        this.solid = solid;
    }

    public boolean isSolid() {
        return solid;
    }
}
