package com.wildwood.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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
import com.wildwood.entities.WildAnimal;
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
import com.wildwood.world.WeatherSystem;
import com.wildwood.world.WorldProp;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Ecranul principal v3.0:
 * Lume 160x110 generata pe seed cu aliniere automata a tuturor NPC-urilor,
 * 7 NPC-uri interactive, pisicuta Luna, animale, 6 capitole storyline si 3 finaluri.
 */
public class GameScreen extends ScreenAdapter {
    private interface Renderable {
        float sortY();
        void draw(SpriteBatch batch);
    }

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
    private final List<WildAnimal> animals = new ArrayList<>();
    private final List<Forageable> forageables = new ArrayList<>();
    private final Vector2 cauldronPos = new Vector2();
    private final Vector2 cottageDoorPos = new Vector2();

    private boolean showCrafting = false;
    private boolean showAllQuests = false;
    private boolean showPauseMenu = false;
    private String statusToast = null;
    private float toastTimer = 0f;
    private float totalTime = 0f;
    private float fireflyTimer = 0f;
    private final WeatherSystem weather;
    private float rainWaterTimer = 0f;

    public GameScreen(WildwoodGame game, long worldSeed, int loadSlot) {
        this.game = game;
        this.worldSeed = worldSeed;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.VIEWPORT_WIDTH, GameConfig.VIEWPORT_HEIGHT, camera);

        this.sprites = new SpriteLibrary();
        this.particles = new ParticleSystem();
        this.worldMap = new WorldMap(worldSeed, sprites);
        this.minimap = new MinimapRenderer(worldMap);
        this.farming = new FarmingSystem();
        this.dayNight = new DayNightSystem();
        this.inventory = new Inventory();
        this.potionSystem = new PotionSystem();
        this.storyState = new StoryState();
        this.questManager = new QuestManager();
        this.dialogueManager = new DialogueManager();
        this.hudRenderer = new HudRenderer();
        this.weather = new WeatherSystem(worldSeed);
        this.dialogueManager.setQuestManager(questManager);

        float startX = worldMap.witchSpawnTile.x * GameConfig.TILE_SIZE;
        float startY = worldMap.witchSpawnTile.y * GameConfig.TILE_SIZE;
        this.player = new Player(sprites.getDirectional("witch"), startX, startY);
        this.familiar = new Familiar(sprites.get("familiar"), startX - 24f, startY - 8f);

        cauldronPos.set(worldMap.cauldronTile.x * GameConfig.TILE_SIZE, worldMap.cauldronTile.y * GameConfig.TILE_SIZE);
        cottageDoorPos.set(worldMap.cottageDoorTile.x * GameConfig.TILE_SIZE, worldMap.cottageDoorTile.y * GameConfig.TILE_SIZE);

        spawnNpcsAligned();
        spawnAnimals(worldSeed);
        spawnProceduralForageables(worldSeed);

        if (loadSlot >= 1 && loadSlot <= GameConfig.MAX_SAVE_SLOTS) {
            if (SaveManager.load(loadSlot, player, inventory, storyState, dayNight, questManager)) {
                familiar.setPosition(player.getX() - 24f, player.getY() - 12f);
                showToast("Salvare incarcata din Slot " + loadSlot + "!");
            }
        } else {
            showToast("Lume 160x110 generata (Seed: " + worldSeed + ") | Pisica Luna te insoteste!");
        }
        snapCameraToPlayer();
    }

    private void spawnNpcsAligned() {
        int ts = GameConfig.TILE_SIZE;
        int vx = worldMap.villagePlazaTile.x;
        int vy = worldMap.villagePlazaTile.y;
        int cx = worldMap.castleGateTile.x;
        int cy = worldMap.castleGateTile.y;

        npcs.add(new Npc("apothecary", "Apotecara Elena", "apothecary_intro",
                sprites.getDirectional("apothecary"), null,
                (vx - 3) * ts, (vy + 1) * ts, 32f, 40f, Npc.Attitude.FRIENDLY));

        npcs.add(new Npc("merchant", "Negustorul Radu", "merchant_intro",
                sprites.getDirectional("villager2"), null,
                (vx + 5) * ts, (vy + 1) * ts, 32f, 40f, Npc.Attitude.FRIENDLY));

        npcs.add(new Npc("child", "Copilul Curios", "child_intro",
                sprites.getDirectional("child"), null,
                (vx - 5) * ts, (vy - 1) * ts, 28f, 34f, Npc.Attitude.NEUTRAL));

        npcs.add(new Npc("forester", "Padurarul Borin", "forester_intro",
                sprites.getDirectional("forester"), null,
                worldMap.foresterTile.x * ts, worldMap.foresterTile.y * ts, 32f, 40f, Npc.Attitude.HOSTILE));

        npcs.add(new Npc("deer", "Vulpea Straveche", "deer_whisper",
                null, sprites.get("deer"),
                worldMap.foxTile.x * ts, worldMap.foxTile.y * ts, 30f, 30f, Npc.Attitude.NEUTRAL));

        npcs.add(new Npc("captain", "Capitanul Garzii", "captain_intro",
                sprites.getDirectional("captain"), null,
                (cx - 4) * ts, cy * ts, 32f, 40f, Npc.Attitude.HOSTILE));

        npcs.add(new Npc("king", "Regele Aldric", "king_intro",
                sprites.getDirectional("king"), null,
                (cx + 2) * ts, (cy + 1) * ts, 34f, 42f, Npc.Attitude.NEUTRAL));
    }

    private void spawnAnimals(long seed) {
        Random rng = new Random(seed ^ 0x517cc1b727220a95L);
        String[] forestAnimals = {"rabbit", "fox", "rabbit"};
        for (int i = 0; i < 16; i++) {
            int tx = 20 + rng.nextInt(70);
            int ty = 12 + rng.nextInt(82);
            if (!worldMap.isSolid(tx, ty)) {
                animals.add(new WildAnimal(sprites.get(forestAnimals[i % forestAnimals.length]),
                        tx * GameConfig.TILE_SIZE, ty * GameConfig.TILE_SIZE, 24f));
            }
        }
        String[] farmAnimals = {"sheep", "cow", "chicken", "pig"};
        int px = worldMap.pastureTile.x;
        int py = worldMap.pastureTile.y;
        for (int i = 0; i < 10; i++) {
            int tx = px - 4 + rng.nextInt(10);
            int ty = py - 2 + rng.nextInt(6);
            if (!worldMap.isSolid(tx, ty)) {
                animals.add(new WildAnimal(sprites.get(farmAnimals[i % farmAnimals.length]),
                        tx * GameConfig.TILE_SIZE, ty * GameConfig.TILE_SIZE, 26f));
            }
        }
    }

    private void spawnProceduralForageables(long seed) {
        Random rng = new Random(seed ^ 0x9E3779B97F4A7C15L);
        ItemType[] types = {
                ItemType.GLOW_MUSHROOM, ItemType.GLOW_MUSHROOM,
                ItemType.MOON_HERB, ItemType.LAVENDER,
                ItemType.WIND_LEAF, ItemType.AMBER_SAP, ItemType.SPRING_WATER
        };
        int placed = 0;
        int attempts = 0;
        while (placed < 65 && attempts < 900) {
            attempts++;
            int tx = 16 + rng.nextInt(78);
            int ty = 8 + rng.nextInt(92);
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

        worldMap.renderTerrain(game.batch);
        farming.render(game.batch, sprites);
        game.batch.draw(sprites.get("cauldron"), cauldronPos.x, cauldronPos.y, 28, 28);

        for (Forageable f : forageables) {
            f.render(game.batch, sprites, totalTime);
        }

        renderWorldSorted();
        renderQuestMarkers();
        particles.render(game.batch, sprites.get("pixel"));

        Color ambient = dayNight.getAmbientOverlayColor();
        if (ambient.a > 0.01f) {
            game.batch.setColor(ambient);
            game.batch.draw(sprites.get("pixel"), 0, 0, worldMap.getWorldWidth(), worldMap.getWorldHeight());
            game.batch.setColor(Color.WHITE);
        }
        weather.render(game.batch, sprites.get("pixel"),
                camera.position.x - viewport.getWorldWidth() / 2f,
                camera.position.y - viewport.getWorldHeight() / 2f,
                viewport.getWorldWidth(), viewport.getWorldHeight());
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
                worldMap.getZoneName(player.getCenterX()) + (weather.isRaining() ? "  [Ploaie]" : ""),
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

    private void renderWorldSorted() {
        List<Renderable> list = new ArrayList<>();
        for (final WorldProp p : worldMap.getProps()) {
            list.add(new Renderable() {
                @Override public float sortY() { return p.getSortY(); }
                @Override public void draw(SpriteBatch b) { p.render(b); }
            });
        }
        addEntityRenderable(list, player);
        addEntityRenderable(list, familiar);
        for (Npc n : npcs) addEntityRenderable(list, n);
        for (WildAnimal a : animals) addEntityRenderable(list, a);

        list.sort((a, b) -> Float.compare(b.sortY(), a.sortY()));
        for (Renderable r : list) {
            r.draw(game.batch);
        }
    }

    private void addEntityRenderable(List<Renderable> list, final Entity e) {
        list.add(new Renderable() {
            @Override public float sortY() { return e.getY(); }
            @Override public void draw(SpriteBatch b) { e.render(b); }
        });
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

    private void updateWorld(float delta) {
        worldMap.update(delta);
        dayNight.update(delta);
        farming.update(delta);
        particles.update(delta);
        questManager.updateProgress(inventory);

        String weatherMsg = weather.update(delta, dayNight.getDay());
        if (weatherMsg != null) showToast(weatherMsg);
        if (weather.isRaining()) {
            rainWaterTimer += delta;
            if (rainWaterTimer >= 5f) {
                rainWaterTimer = 0f;
                farming.waterAll();
            }
        }

        for (Forageable f : forageables) f.update(delta);
        for (Npc npc : npcs) npc.update(delta, player);
        for (WildAnimal animal : animals) animal.update(delta, worldMap);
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
                for (int ci = 0; ci < 5; ci++) {
                    if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + ci)) {
                        dialogueManager.choose(ci, storyState, inventory, questManager);
                        break;
                    }
                }
                
                
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                dialogueManager.advance(storyState);
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (showCrafting) showCrafting = false;
            else showPauseMenu = true;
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
            else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) idx = 3;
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.F)) handleUseOrFarm();
        if (Gdx.input.isKeyJustPressed(Input.Keys.E) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) handleInteract();
        if (Gdx.input.isKeyJustPressed(Input.Keys.G) && familiar.isPlayerNear(player)) petFamiliar();
        if (Gdx.input.isKeyJustPressed(Input.Keys.T)) sellSelected();
    }

    /** Vinde obiectul selectat Negustorului Radu (60% din valoarea lui). */
    private void sellSelected() {
        Npc n = getNearestNpc();
        if (n == null || !"merchant".equals(n.getId())) return;
        Inventory.Slot sel = inventory.getSelectedSlot();
        if (sel == null || sel.type.getCategory() == ItemType.Category.TOOL || sel.type.getGoldValue() <= 0) {
            showToast("Nu poti vinde acest obiect.");
            return;
        }
        ItemType t = sel.type;
        int price = Math.max(1, Math.round(t.getGoldValue() * 0.6f));
        inventory.removeItem(t, 1);
        inventory.addGold(price);
        particles.spawnFloatingText(n.getCenterX() - 20f, n.getTopY() + 10f, "+" + price + " galbeni", Color.GOLD);
        showToast("Ai vandut 1 x " + t.getDisplayName() + " pentru " + price + " galbeni.");
    }

    /** Marcaj '!' deasupra NPC-urilor care au o misiune disponibila. */
    private void renderQuestMarkers() {
        if (dialogueManager.isActive()) return;
        Texture mark = sprites.get("ui_exclaim");
        for (Npc n : npcs) {
            if (!npcHasQuest(n.getId())) continue;
            float bob = (float) Math.sin(totalTime * 4f + n.getX()) * 2f;
            game.batch.draw(mark, n.getCenterX() - 9f, n.getTopY() + 4f + bob, 18f, 16f);
        }
    }

    private boolean npcHasQuest(String id) {
        QuestManager.Quest main = questManager.getCurrentActiveQuest();
        if (main != null) {
            if ("q_apothecary_mushrooms".equals(main.id) && "apothecary".equals(id)) return true;
            if ("q_merchant_lavender".equals(main.id) && "merchant".equals(id)) return true;
            if ("q_forester_trust".equals(main.id) && "forester".equals(id)) return true;
            if ("q_talk_deer".equals(main.id) && "deer".equals(id)) return true;
            if ("q_royal_decision".equals(main.id) && "king".equals(id)) return true;
        }
        switch (id) {
            case "child": return !questManager.isCompleted("sq_child_poppy");
            case "merchant": return !questManager.isCompleted("sq_merchant_chamomile");
            case "apothecary": return !questManager.isCompleted("sq_apothecary_swift");
            default: return false;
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
                player.heal(50);
                showToast("Energie refacuta (+50%)!");
            } else if (sel.type == ItemType.SWIFT_POTION) {
                player.activateSwift(30f);
                showToast("Elixir Pas Iute activat (30s)!");
            } else if (sel.type == ItemType.WHISPER_POTION) {
                player.activateWhisper(50f);
                showToast("Infuzia Soaptelor activata!");
            } else if (sel.type == ItemType.SUN_ELIXIR) {
                player.heal(100);
                player.activateSwift(35f);
                showToast("Elixir Auriu Regal activat!");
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
            dialogueManager.startDialogue("luna_hint");
        }
    }

    private String buildInteractPrompt() {
        for (Forageable f : forageables) {
            if (f.isPlayerNear(player)) return "[E] Culege " + f.itemType.getDisplayName();
        }
        if (isNearCauldron()) return "[E / C] Foloseste Cazanul de Potiuni";
        if (isNearCottageDoor()) return "[E] Dormi in casuta (urmatoarea zi)";
        Npc near = getNearestNpc();
        if (near != null) return "[E] Vorbeste cu " + near.getName()
                + ("merchant".equals(near.getId()) ? "   |   [T] Vinde obiectul selectat" : "");
        if (worldMap.getTileAt(player.getTileX(), player.getTileY()) == TileType.SOIL) {
            return "[F / E] Planteaza, Uda sau Recolteaza";
        }
        if (familiar.isPlayerNear(player)) {
            return "[E] Vorbeste cu Luna   |   [G] Mangaie (+Energie)";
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
        for (WildAnimal a : animals) a.dispose();
        hudRenderer.dispose();
    }
}
