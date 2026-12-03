package com.wildwood.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.wildwood.WildwoodGame;
import com.wildwood.alchemy.PotionSystem;
import com.wildwood.config.GameConfig;
import com.wildwood.entities.Entity;
import com.wildwood.entities.Familiar;
import com.wildwood.entities.Npc;
import com.wildwood.entities.Player;
import com.wildwood.graphics.ParticleSystem;
import com.wildwood.graphics.SpriteLibrary;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;
import com.wildwood.narrative.DialogueManager;
import com.wildwood.narrative.QuestManager;
import com.wildwood.narrative.SaveManager;
import com.wildwood.narrative.StoryState;
import com.wildwood.ui.HudRenderer;
import com.wildwood.ui.MinimapRenderer;
import com.wildwood.world.DayNightSystem;
import com.wildwood.world.FarmingSystem;
import com.wildwood.world.Forageable;
import com.wildwood.world.TileType;
import com.wildwood.world.WorldMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Ecranul principal v2.1:
 * - Lume 120x80 generata pe seed
 * - Familiarul pisica "Luna" care urmareste vrajitoarea
 * - Storyline pe 4 capitole + UI fara suprapuneri
 */
public class GameScreen extends ScreenAdapter {
    private final WildwoodGame game;
    private final long worldSeed;
    private final OrthographicCamera camera;
    private final Viewport viewport;

    private final SpriteLibrary sprites;
    private final ParticleSystem particles;
    private final WorldMap worldMap;
    private final MinimapRenderer minimap;
    private final FarmingSystem farming;
    private final DayNightSystem dayNight;
    private final Inventory inventory;
    private final PotionSystem potionSystem;
    private final StoryState storyState;
    private final QuestManager questManager;
    private final DialogueManager dialogueManager;
    private final HudRenderer hudRenderer;

    private final Player player;
    private final Familiar familiar;
    private final List<Npc> npcs = new ArrayList<>();
    private final List<Forageable> forageables = new ArrayList<>();
    private final Vector2 cauldronPos = new Vector2(16f * GameConfig.TILE_SIZE, 45f * GameConfig.TILE_SIZE);
    private final Vector2 cottageDoorPos = new Vector2(12f * GameConfig.TILE_SIZE, 45f * GameConfig.TILE_SIZE);

    private boolean showCrafting = false;
    private boolean showAllQuests = false;
    private boolean showPauseMenu = false;
    private String statusToast = null;
    private float toastTimer = 0f;
    private float totalTime = 0f;
    private float fireflyTimer = 0f;

    public GameScreen(WildwoodGame game, long worldSeed, int loadSlot) {
        this.game = game;
        this.worldSeed = worldSeed;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);

        this.sprites = new SpriteLibrary();
        this.particles = new ParticleSystem();
        this.worldMap = new WorldMap(worldSeed);
        this.minimap = new MinimapRenderer(worldMap);
        this.farming = new FarmingSystem();
        this.dayNight = new DayNightSystem();
        this.inventory = new Inventory();
        this.potionSystem = new PotionSystem();
        this.storyState = new StoryState();
        this.questManager = new QuestManager();
        this.dialogueManager = new DialogueManager();
        this.hudRenderer = new HudRenderer();

        this.player = new Player(sprites.get("witch"), 12 * GameConfig.TILE_SIZE, 42 * GameConfig.TILE_SIZE);
        this.familiar = new Familiar(sprites.get("familiar"), 11 * GameConfig.TILE_SIZE, 41 * GameConfig.TILE_SIZE);
        spawnNpcs();
        spawnProceduralForageables(worldSeed);

        if (loadSlot >= 1 && loadSlot <= GameConfig.MAX_SAVE_SLOTS) {
            if (SaveManager.load(loadSlot, player, inventory, storyState, dayNight, questManager)) {
                familiar.setPosition(player.getX() - 24f, player.getY() - 12f);
                showToast("Salvare incarcata din Slot " + loadSlot + "!");
            }
        } else {
            showToast("Lume 120x80 generata (Seed: " + worldSeed + ") | Pisica Luna te insoteste!");
        }
        snapCameraToPlayer();
    }

    private void spawnNpcs() {
        npcs.add(new Npc("apothecary", "Apotecara Elena", "apothecary_intro",
                sprites.get("apothecary"), 78 * GameConfig.TILE_SIZE, 43 * GameConfig.TILE_SIZE, 26f, 34f, Npc.Attitude.FRIENDLY));
        npcs.add(new Npc("forester", "Padurarul Borin", "forester_intro",
                sprites.get("forester"), 52 * GameConfig.TILE_SIZE, 36 * GameConfig.TILE_SIZE, 26f, 34f, Npc.Attitude.HOSTILE));
        npcs.add(new Npc("child", "Copilul Curios", "child_intro",
                sprites.get("child"), 72 * GameConfig.TILE_SIZE, 40 * GameConfig.TILE_SIZE, 22f, 28f, Npc.Attitude.NEUTRAL));
        npcs.add(new Npc("captain", "Capitanul Garzii", "captain_intro",
                sprites.get("captain"), 94 * GameConfig.TILE_SIZE, 41 * GameConfig.TILE_SIZE, 26f, 34f, Npc.Attitude.HOSTILE));
        npcs.add(new Npc("deer", "Cerbul Stravechi", "deer_whisper",
                sprites.get("deer"), 38 * GameConfig.TILE_SIZE, 20 * GameConfig.TILE_SIZE, 32f, 32f, Npc.Attitude.NEUTRAL));
        npcs.add(new Npc("king", "Regele Aldric", "king_intro",
                sprites.get("king"), 102 * GameConfig.TILE_SIZE, 41 * GameConfig.TILE_SIZE, 32f, 42f, Npc.Attitude.NEUTRAL));
    }

    private void spawnProceduralForageables(long seed) {
        Random rng = new Random(seed ^ 0x9E3779B97F4A7C15L);
        ItemType[] types = {
                ItemType.GLOW_MUSHROOM, ItemType.GLOW_MUSHROOM,
                ItemType.MOON_HERB, ItemType.MOON_HERB,
                ItemType.WIND_LEAF, ItemType.AMBER_SAP, ItemType.SPRING_WATER
        };
        int placed = 0;
        int attempts = 0;
        while (placed < 42 && attempts < 600) {
            attempts++;
            int tx = 14 + rng.nextInt(54);
            int ty = 8 + rng.nextInt(64);
            if (!worldMap.isSolid(tx, ty) && worldMap.getTileAt(tx, ty) != TileType.SOIL) {
                forageables.add(new Forageable(types[placed % types.length], tx, ty));
                placed++;
            }
        }
    }

    @Override
    public void render(float delta) {
        totalTime += delta;
        if (toastTimer > 0f) {
            toastTimer -= delta;
            if (toastTimer <= 0f) statusToast = null;
        }

        if (storyState.getEnding() != StoryState.EndingType.NONE) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                game.setScreen(new GameScreen(game, worldSeed, -1));
                dispose();
                return;
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
                return;
            }
        } else if (showPauseMenu) {
            handlePauseInput();
        } else {
            updateWorld(delta);
        }

        ScreenUtils.clear(0.05f, 0.08f, 0.07f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        worldMap.render(game.batch);
        farming.render(game.batch, sprites);
        game.batch.draw(sprites.get("cauldron"), cauldronPos.x, cauldronPos.y, 28, 28);

        for (Forageable f : forageables) {
            f.render(game.batch, sprites, totalTime);
        }

        renderEntitiesSorted();
        particles.render(game.batch, sprites.get("pixel"));

        Color ambient = dayNight.getAmbientOverlayColor();
        if (ambient.a > 0.01f) {
            game.batch.setColor(ambient);
            game.batch.draw(sprites.get("pixel"), 0, 0, worldMap.getWorldWidth(), worldMap.getWorldHeight());
            game.batch.setColor(Color.WHITE);
        }
        game.batch.end();

        hudRenderer.render(
                game.batch,
                sprites,
                minimap,
                player,
                npcs,
                inventory,
                dayNight,
                worldSeed,
                worldMap.getZoneName(player.getCenterX()),
                buildInteractPrompt(),
                dialogueManager,
                storyState,
                questManager,
                potionSystem,
                showCrafting,
                showAllQuests,
                showPauseMenu,
                statusToast
        );
    }

    private void handlePauseInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            showPauseMenu = false;
            return;
        }
        for (int s = 1; s <= GameConfig.MAX_SAVE_SLOTS; s++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + (s - 1))) {
                SaveManager.save(s, worldSeed, worldMap.getZoneName(player.getCenterX()),
                        player, inventory, storyState, dayNight, questManager);
                showToast("Salvat in Slot " + s + "!");
                showPauseMenu = false;
                return;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            game.setScreen(new MainMenuScreen(game));
            dispose();
        }
    }

    private void renderEntitiesSorted() {
        List<Entity> all = new ArrayList<>(npcs);
        all.add(player);
        all.add(familiar);
        all.sort((a, b) -> Float.compare(b.getCenterY(), a.getCenterY()));
        for (Entity e : all) {
            e.render(game.batch);
        }
    }

    private void updateWorld(float delta) {
        dayNight.update(delta);
        farming.update(delta);
        particles.update(delta);
        questManager.updateProgress(inventory);

        for (Forageable f : forageables) f.update(delta);
        for (Npc npc : npcs) npc.update(delta, player);
        familiar.update(delta, player);

        fireflyTimer += delta;
        if (fireflyTimer >= 0.35f) {
            fireflyTimer = 0f;
            if (dayNight.isEveningOrNight()) {
                particles.spawnFirefly(
                        player.getCenterX() + MathUtils.random(-180f, 180f),
                        player.getCenterY() + MathUtils.random(-100f, 100f)
                );
            }
            particles.spawnMagicBurst(cauldronPos.x + 14f, cauldronPos.y + 22f,
                    new Color(0.75f, 0.4f, 1f, 0.85f), 1);
        }

        handleInput(delta);
        updateCamera(delta);
    }

    private void handleInput(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            showAllQuests = !showAllQuests;
        }

        if (dialogueManager.isActive()) {
            player.stopMoving(delta);
            if (dialogueManager.isShowingChoices()) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) dialogueManager.choose(0, storyState, inventory, questManager);
                else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) dialogueManager.choose(1, storyState, inventory, questManager);
                else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) dialogueManager.choose(2, storyState, inventory, questManager);
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                dialogueManager.advance(storyState);
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (showCrafting) {
                showCrafting = false;
            } else {
                showPauseMenu = true;
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            showCrafting = !showCrafting;
            return;
        }

        if (showCrafting) {
            player.stopMoving(delta);
            int idx = -1;
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) idx = 0;
            else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) idx = 1;
            else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) idx = 2;
            if (idx >= 0) {
                if (potionSystem.craft(idx, inventory)) {
                    particles.spawnMagicBurst(player.getCenterX(), player.getCenterY(), Color.MAGENTA, 14);
                    showToast("Potiune preparata!");
                } else {
                    showToast("Ingrediente insuficiente!");
                }
            }
            return;
        }

        for (int i = 0; i < 9; i++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                inventory.setSelectedIndex(i);
            }
        }

        player.update(delta, worldMap, npcs);

        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            handleUseOrFarm();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            handleInteract();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.G) && familiar.isPlayerNear(player)) {
            petFamiliar();
        }
    }

    private void petFamiliar() {
        player.heal(10);
        particles.spawnMagicBurst(familiar.getCenterX(), familiar.getCenterY() + 8f, Color.PINK, 10);
        particles.spawnFloatingText(familiar.getCenterX() - 15f, familiar.getCenterY() + 18f, "Miau! +10 Energie", Color.PINK);
    }

    private void handleUseOrFarm() {
        int tx = player.getTileX();
        int ty = player.getTileY();
        if (worldMap.getTileAt(tx, ty) == TileType.SOIL) {
            String msg = farming.interact(tx, ty, worldMap, inventory);
            if (msg != null) {
                particles.spawnFloatingText(player.getCenterX() - 20f, player.getCenterY() + 20f, msg, Color.GREEN);
                return;
            }
        }

        Inventory.Slot sel = inventory.getSelectedSlot();
        if (sel != null && sel.type.getCategory() == ItemType.Category.POTION) {
            if (sel.type == ItemType.HEALING_POTION) {
                player.heal(40);
                showToast("Energie refacuta!");
            } else if (sel.type == ItemType.SWIFT_POTION) {
                player.activateSwift(25f);
                showToast("Elixir Pas Iute activat (25s)!");
            } else if (sel.type == ItemType.WHISPER_POTION) {
                player.activateWhisper(45f);
                showToast("Infuzia Soaptelor activata!");
            }
            inventory.removeItem(sel.type, 1);
            particles.spawnMagicBurst(player.getCenterX(), player.getCenterY(), Color.CYAN, 16);
        }
    }

    private void handleInteract() {
        for (Forageable f : forageables) {
            if (f.isPlayerNear(player)) {
                if (inventory.addItem(f.itemType, 1)) {
                    f.collect();
                    particles.spawnFloatingText(f.x, f.y + 18f, "+1 " + f.itemType.getDisplayName(), Color.YELLOW);
                } else {
                    showToast("Inventar plin!");
                }
                return;
            }
        }

        int tx = player.getTileX();
        int ty = player.getTileY();
        if (worldMap.getTileAt(tx, ty) == TileType.SOIL) {
            String msg = farming.interact(tx, ty, worldMap, inventory);
            if (msg != null) {
                particles.spawnFloatingText(player.getCenterX() - 20f, player.getCenterY() + 20f, msg, Color.GREEN);
                return;
            }
        }

        if (isNearCauldron()) {
            showCrafting = true;
            return;
        }

        if (isNearCottageDoor()) {
            dayNight.setState(dayNight.getDay() + 1, 0.12f);
            farming.advanceNightGrowth();
            player.heal(100);
            showToast("Ai dormit pana dimineata (Ziua " + dayNight.getDay() + "). Plantele udate au crescut!");
            return;
        }

        Npc near = getNearestNpc();
        if (near != null) {
            if ("deer".equals(near.getId()) && !player.isWhisperActive()) {
                dialogueManager.startDialogue("deer_no_potion");
            } else {
                dialogueManager.startDialogue(near.getDialogueId());
            }
            return;
        }

        if (familiar.isPlayerNear(player)) {
            petFamiliar();
        }
    }

    private String buildInteractPrompt() {
        for (Forageable f : forageables) {
            if (f.isPlayerNear(player)) return "[E] Culege " + f.itemType.getDisplayName();
        }
        if (isNearCauldron()) return "[E / C] Foloseste Cazanul de Potiuni";
        if (isNearCottageDoor()) return "[E] Dormi in casuta (urmatoarea zi)";
        Npc near = getNearestNpc();
        if (near != null) return "[E] Vorbeste cu " + near.getName();
        if (worldMap.getTileAt(player.getTileX(), player.getTileY()) == TileType.SOIL) {
            return "[F / E] Planteaza, Uda sau Recolteaza";
        }
        if (familiar.isPlayerNear(player)) {
            return "[G] Mangaie pisica Luna (+Energie)";
        }
        return null;
    }

    private boolean isNearCauldron() {
        float dx = player.getCenterX() - (cauldronPos.x + 14f);
        float dy = player.getCenterY() - (cauldronPos.y + 14f);
        return (dx * dx + dy * dy) <= (48f * 48f);
    }

    private boolean isNearCottageDoor() {
        float dx = player.getCenterX() - cottageDoorPos.x;
        float dy = player.getCenterY() - cottageDoorPos.y;
        return (dx * dx + dy * dy) <= (44f * 44f);
    }

    private Npc getNearestNpc() {
        for (Npc npc : npcs) {
            if (npc.isPlayerNear(player)) return npc;
        }
        return null;
    }

    private void showToast(String msg) {
        statusToast = msg;
        toastTimer = 2.8f;
    }

    private void snapCameraToPlayer() {
        camera.position.set(player.getCenterX(), player.getCenterY(), 0f);
        clampCamera();
        camera.update();
    }

    private void updateCamera(float delta) {
        float lerp = Math.min(1f, GameConfig.CAMERA_LERP * delta);
        camera.position.x += (player.getCenterX() - camera.position.x) * lerp;
        camera.position.y += (player.getCenterY() - camera.position.y) * lerp;
        clampCamera();
        camera.update();
    }

    private void clampCamera() {
        float halfW = viewport.getWorldWidth() / 2f;
        float halfH = viewport.getWorldHeight() / 2f;
        camera.position.x = MathUtils.clamp(camera.position.x, halfW, worldMap.getWorldWidth() - halfW);
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, worldMap.getWorldHeight() - halfH);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, false);
        hudRenderer.resize(width, height);
    }

    @Override
    public void dispose() {
        sprites.dispose();
        particles.dispose();
        worldMap.dispose();
        minimap.dispose();
        player.dispose();
        familiar.dispose();
        for (Npc npc : npcs) npc.dispose();
        hudRenderer.dispose();
    }
}
