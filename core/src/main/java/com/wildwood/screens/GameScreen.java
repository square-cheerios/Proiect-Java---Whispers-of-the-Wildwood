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
import com.wildwood.world.DayNightSystem;
import com.wildwood.world.FarmingSystem;
import com.wildwood.world.Forageable;
import com.wildwood.world.TileType;
import com.wildwood.world.WorldMap;

import java.util.ArrayList;
import java.util.List;

/**
 * Ecranul principal al jocului: open-world, farming, colectare, potiuni,
 * ciclul zi/noapte, 6 NPC-uri/animale, quest-uri si 3 finaluri.
 */
public class GameScreen extends ScreenAdapter {
    private final WildwoodGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;

    private final SpriteLibrary sprites;
    private final ParticleSystem particles;
    private final WorldMap worldMap;
    private final FarmingSystem farming;
    private final DayNightSystem dayNight;
    private final Inventory inventory;
    private final PotionSystem potionSystem;
    private final StoryState storyState;
    private final QuestManager questManager;
    private final DialogueManager dialogueManager;
    private final HudRenderer hudRenderer;

    private final Player player;
    private final List<Npc> npcs = new ArrayList<>();
    private final List<Forageable> forageables = new ArrayList<>();
    private final Vector2 cauldronPos = new Vector2(12.5f * GameConfig.TILE_SIZE, 28.5f * GameConfig.TILE_SIZE);

    private boolean showCrafting = false;
    private boolean showAllQuests = false;
    private String statusToast = null;
    private float toastTimer = 0f;
    private float totalTime = 0f;
    private float fireflyTimer = 0f;

    public GameScreen(WildwoodGame game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);

        this.sprites = new SpriteLibrary();
        this.particles = new ParticleSystem();
        this.worldMap = new WorldMap();
        this.farming = new FarmingSystem();
        this.dayNight = new DayNightSystem();
        this.inventory = new Inventory();
        this.potionSystem = new PotionSystem();
        this.storyState = new StoryState();
        this.questManager = new QuestManager();
        this.dialogueManager = new DialogueManager();
        this.hudRenderer = new HudRenderer();

        this.player = new Player(sprites.get("witch"), 9 * GameConfig.TILE_SIZE, 26 * GameConfig.TILE_SIZE);
        spawnNpcs();
        spawnForageables();
        snapCameraToPlayer();
    }

    private void spawnNpcs() {
        npcs.add(new Npc("apothecary", "Apotecara Elena", "apothecary_intro",
                sprites.get("apothecary"), 52 * GameConfig.TILE_SIZE, 27 * GameConfig.TILE_SIZE, 24f, 34f, Npc.Attitude.FRIENDLY));
        npcs.add(new Npc("forester", "Padurarul Borin", "forester_intro",
                sprites.get("forester"), 35 * GameConfig.TILE_SIZE, 22 * GameConfig.TILE_SIZE, 24f, 34f, Npc.Attitude.HOSTILE));
        npcs.add(new Npc("child", "Copilul Curios", "child_intro",
                sprites.get("child"), 46 * GameConfig.TILE_SIZE, 25 * GameConfig.TILE_SIZE, 22f, 28f, Npc.Attitude.NEUTRAL));
        npcs.add(new Npc("captain", "Capitanul Garzii", "captain_intro",
                sprites.get("captain"), 62 * GameConfig.TILE_SIZE, 27 * GameConfig.TILE_SIZE, 24f, 34f, Npc.Attitude.HOSTILE));
        npcs.add(new Npc("deer", "Cerbul Stravechi", "deer_whisper",
                sprites.get("deer"), 25 * GameConfig.TILE_SIZE, 14 * GameConfig.TILE_SIZE, 30f, 30f, Npc.Attitude.NEUTRAL));
        npcs.add(new Npc("king", "Regele Aldric", "king_intro",
                sprites.get("king"), 68 * GameConfig.TILE_SIZE, 26 * GameConfig.TILE_SIZE, 32f, 42f, Npc.Attitude.NEUTRAL));
    }

    private void spawnForageables() {
        int[][] mushrooms = {{18, 18}, {24, 34}, {29, 19}, {38, 33}, {41, 14}, {31, 28}};
        for (int[] p : mushrooms) forageables.add(new Forageable(ItemType.GLOW_MUSHROOM, p[0], p[1]));

        int[][] herbs = {{12, 20}, {22, 27}, {34, 38}, {43, 28}, {15, 35}};
        for (int[] p : herbs) forageables.add(new Forageable(ItemType.MOON_HERB, p[0], p[1]));

        int[][] leaves = {{27, 24}, {36, 15}, {44, 34}, {20, 38}};
        for (int[] p : leaves) forageables.add(new Forageable(ItemType.WIND_LEAF, p[0], p[1]));

        int[][] sap = {{37, 26}, {39, 20}, {42, 31}};
        for (int[] p : sap) forageables.add(new Forageable(ItemType.AMBER_SAP, p[0], p[1]));

        int[][] water = {{22, 14}, {25, 14}, {6, 19}};
        for (int[] p : water) forageables.add(new Forageable(ItemType.SPRING_WATER, p[0], p[1]));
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
                game.setScreen(new GameScreen(game));
                dispose();
                return;
            }
        } else {
            updateWorld(delta);
        }

        ScreenUtils.clear(0.05f, 0.08f, 0.07f, 1f);

        viewport.apply();
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        worldMap.render(game.batch);
        farming.render(game.batch, sprites);

        // Cazanul vrajitoarei
        game.batch.draw(sprites.get("cauldron"), cauldronPos.x, cauldronPos.y, 28, 28);

        for (Forageable f : forageables) {
            f.render(game.batch, sprites, totalTime);
        }

        renderEntitiesSorted();
        particles.render(game.batch, sprites.get("pixel"));

        // Overlay ciclu zi/noapte peste lumea jocului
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
                player,
                inventory,
                dayNight,
                worldMap.getZoneName(player.getCenterX()),
                buildInteractPrompt(),
                dialogueManager,
                storyState,
                questManager,
                potionSystem,
                showCrafting,
                showAllQuests,
                statusToast
        );
    }

    private void renderEntitiesSorted() {
        List<com.wildwood.entities.Entity> all = new ArrayList<>(npcs);
        all.add(player);
        all.sort((a, b) -> Float.compare(b.getCenterY(), a.getCenterY()));
        for (com.wildwood.entities.Entity e : all) {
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

        // Licurici seara/noaptea si scantei la cazan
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
        if (Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            SaveManager.save(player, inventory, storyState, dayNight, questManager);
            showToast("Joc salvat in savegame.json!");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            if (SaveManager.load(player, inventory, storyState, dayNight, questManager)) {
                snapCameraToPlayer();
                showToast("Salvare incarcata!");
            } else {
                showToast("Nu exista salvare anterioara.");
            }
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.C) || (showCrafting && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE))) {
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

        // Selectie hotbar 1-9
        for (int i = 0; i < 9; i++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                inventory.setSelectedIndex(i);
            }
        }

        player.update(delta, worldMap, npcs);

        // Folosire obiect / Farming (F)
        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
            handleUseOrFarm();
        }

        // Interactiune contextuala (E / Space)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            handleInteract();
        }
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
                showToast("Infuzia Soaptelor activata! Poti vorbi cu Cerbul.");
            }
            inventory.removeItem(sel.type, 1);
            particles.spawnMagicBurst(player.getCenterX(), player.getCenterY(), Color.CYAN, 16);
        }
    }

    private void handleInteract() {
        // 1. Cules plante din jur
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

        // 2. Farming cu E daca esti pe sol
        int tx = player.getTileX();
        int ty = player.getTileY();
        if (worldMap.getTileAt(tx, ty) == TileType.SOIL) {
            String msg = farming.interact(tx, ty, worldMap, inventory);
            if (msg != null) {
                particles.spawnFloatingText(player.getCenterX() - 20f, player.getCenterY() + 20f, msg, Color.GREEN);
                return;
            }
        }

        // 3. Cazan
        if (isNearCauldron()) {
            showCrafting = true;
            return;
        }

        // 4. NPC-uri si animale
        Npc near = getNearestNpc();
        if (near != null) {
            if ("deer".equals(near.getId()) && !player.isWhisperActive()) {
                dialogueManager.startDialogue("deer_no_potion");
            } else {
                dialogueManager.startDialogue(near.getDialogueId());
            }
        }
    }

    private String buildInteractPrompt() {
        for (Forageable f : forageables) {
            if (f.isPlayerNear(player)) return "[E] Culege " + f.itemType.getDisplayName();
        }
        if (isNearCauldron()) return "[E / C] Foloseste Cazanul de Potiuni";
        Npc near = getNearestNpc();
        if (near != null) return "[E] Vorbeste cu " + near.getName();
        if (worldMap.getTileAt(player.getTileX(), player.getTileY()) == TileType.SOIL) {
            return "[F / E] Planteaza, Uda sau Recolteaza";
        }
        return null;
    }

    private boolean isNearCauldron() {
        float dx = player.getCenterX() - (cauldronPos.x + 14f);
        float dy = player.getCenterY() - (cauldronPos.y + 14f);
        return (dx * dx + dy * dy) <= (48f * 48f);
    }

    private Npc getNearestNpc() {
        for (Npc npc : npcs) {
            if (npc.isPlayerNear(player)) return npc;
        }
        return null;
    }

    private void showToast(String msg) {
        statusToast = msg;
        toastTimer = 2.6f;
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
        player.dispose();
        for (Npc npc : npcs) npc.dispose();
        hudRenderer.dispose();
    }
}
