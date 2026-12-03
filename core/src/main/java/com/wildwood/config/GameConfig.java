package com.wildwood.config;

/**
 * Constante globale ale jocului Whispers of the Wildwood (versiune avansata).
 */
public final class GameConfig {
    public static final String TITLE = "Whispers of the Wildwood";

    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;

    public static final float VIEWPORT_WIDTH = 512f;
    public static final float VIEWPORT_HEIGHT = 288f;

    public static final int TILE_SIZE = 32;
    public static final int MAP_WIDTH = 80;
    public static final int MAP_HEIGHT = 50;

    public static final float PLAYER_BASE_SPEED = 120f;
    public static final float PLAYER_SWIFT_SPEED = 185f;
    public static final float CAMERA_LERP = 8.5f;
    public static final float NPC_INTERACT_RADIUS = 56f;
    public static final float OBJECT_INTERACT_RADIUS = 44f;

    // Durata unei zile complete in secunde reale
    public static final float DAY_DURATION_SECONDS = 120f;

    private GameConfig() {
    }
}
