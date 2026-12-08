package com.wildwood.config;

/**
 * Constante globale ale jocului Whispers of the Wildwood v3.0.
 */
public final class GameConfig {
    public static final String TITLE = "Whispers of the Wildwood v3.0";

    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;

    public static final float VIEWPORT_WIDTH = 512f;
    public static final float VIEWPORT_HEIGHT = 288f;

    public static final int TILE_SIZE = 32;
    public static final int MAP_WIDTH = 160;
    public static final int MAP_HEIGHT = 110;

    public static final float PLAYER_BASE_SPEED = 132f;
    public static final float PLAYER_SWIFT_SPEED = 205f;
    public static final float CAMERA_LERP = 8.5f;
    public static final float NPC_INTERACT_RADIUS = 58f;
    public static final float OBJECT_INTERACT_RADIUS = 46f;

    public static final float DAY_DURATION_SECONDS = 150f;
    public static final int MAX_SAVE_SLOTS = 3;

    private GameConfig() {
    }
}
