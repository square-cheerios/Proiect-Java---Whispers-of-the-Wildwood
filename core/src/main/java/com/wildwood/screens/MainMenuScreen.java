package com.wildwood.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.wildwood.WildwoodGame;
import com.wildwood.config.GameConfig;
import com.wildwood.graphics.ParticleSystem;
import com.wildwood.graphics.SpriteAnimator;
import com.wildwood.graphics.SpriteLibrary;
import com.wildwood.narrative.SaveManager;

import java.util.Random;

/**
 * Meniu principal animat pentru v2:
 * - Joc Nou cu generator si input de Seed pentru harta
 * - 3 Sloturi de Salvare (Load / Delete)
 * - Panou Controale & Ghid
 */
public class MainMenuScreen extends ScreenAdapter {
    private enum MenuTab {
        HOME, NEW_GAME, LOAD_SLOTS, CONTROLS
    }

    private final WildwoodGame game;
    private final OrthographicCamera camera;
    private final ShapeRenderer shapes;
    private final BitmapFont titleFont;
    private final BitmapFont font;
    private final BitmapFont smallFont;
    private final SpriteLibrary sprites;
    private final SpriteAnimator animator;
    private final ParticleSystem particles;

    private MenuTab currentTab = MenuTab.HOME;
    private String seedInput = String.valueOf(100000 + new Random().nextInt(899999));
    private SaveManager.SlotSummary[] slotSummaries = new SaveManager.SlotSummary[GameConfig.MAX_SAVE_SLOTS];
    private float fireflyTimer = 0f;
    private final Vector3 touchPos = new Vector3();

    // Butoane interactive (coordonate in 1280x720)
    private final Rectangle[] homeBtns = {
            new Rectangle(440, 390, 400, 52),
            new Rectangle(440, 322, 400, 52),
            new Rectangle(440, 254, 400, 52),
            new Rectangle(440, 186, 400, 52)
    };

    private final Rectangle btnStartSeed = new Rectangle(440, 230, 400, 52);
    private final Rectangle btnRandomSeed = new Rectangle(440, 296, 192, 46);
    private final Rectangle btnBack = new Rectangle(648, 296, 192, 46);
    private final Rectangle btnSimpleBack = new Rectangle(520, 110, 240, 46);

    private final Rectangle[] slotBtns = {
            new Rectangle(340, 370, 520, 64),
            new Rectangle(340, 292, 520, 64),
            new Rectangle(340, 214, 520, 64)
    };
    private final Rectangle[] deleteBtns = {
            new Rectangle(872, 378, 70, 48),
            new Rectangle(872, 300, 70, 48),
            new Rectangle(872, 222, 70, 48)
    };

    public MainMenuScreen(WildwoodGame game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.camera.setToOrtho(false, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        this.shapes = new ShapeRenderer();
        this.titleFont = new BitmapFont();
        this.titleFont.getData().setScale(2.8f);
        this.font = new BitmapFont();
        this.font.getData().setScale(1.45f);
        this.smallFont = new BitmapFont();
        this.smallFont.getData().setScale(1.1f);

        this.sprites = new SpriteLibrary();
        this.animator = new SpriteAnimator();
        this.particles = new ParticleSystem();
        refreshSlots();
        installInputProcessor();
    }

    @Override
    public void show() {
        game.audio.stopAmbience();
        game.audio.music("menu_theme.ogg", 0.25f);
    }

    private void refreshSlots() {
        for (int i = 0; i < GameConfig.MAX_SAVE_SLOTS; i++) {
            slotSummaries[i] = SaveManager.getSlotSummary(i + 1);
        }
    }

    private void installInputProcessor() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (currentTab != MenuTab.NEW_GAME) return false;
                if (character == '\b') {
                    if (!seedInput.isEmpty()) {
                        seedInput = seedInput.substring(0, seedInput.length() - 1);
                    }
                    return true;
                }
                if ((Character.isLetterOrDigit(character) || character == '-' || character == '_')
                        && seedInput.length() < 18) {
                    seedInput += character;
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                touchPos.set(screenX, screenY, 0);
                camera.unproject(touchPos);
                handleClick(touchPos.x, touchPos.y);
                return true;
            }
        });
    }

    private void handleClick(float x, float y) {
        if (currentTab == MenuTab.HOME) {
            if (homeBtns[0].contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                currentTab = MenuTab.NEW_GAME;
            } else if (homeBtns[1].contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                refreshSlots();
                currentTab = MenuTab.LOAD_SLOTS;
            } else if (homeBtns[2].contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                currentTab = MenuTab.CONTROLS;
            } else if (homeBtns[3].contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                Gdx.app.exit();
            }
        } else if (currentTab == MenuTab.NEW_GAME) {
            if (btnStartSeed.contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                startNewGame();
            } else if (btnRandomSeed.contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                randomizeSeed();
            } else if (btnBack.contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                currentTab = MenuTab.HOME;
            }
        } else if (currentTab == MenuTab.LOAD_SLOTS) {
            for (int i = 0; i < GameConfig.MAX_SAVE_SLOTS; i++) {
                if (slotBtns[i].contains(x, y) && slotSummaries[i].exists) {
                    game.audio.play("confirm-1.wav", 0.45f);
                    loadGameSlot(i + 1);
                    return;
                }
                if (deleteBtns[i].contains(x, y) && slotSummaries[i].exists) {
                    game.audio.play("confirm-1.wav", 0.45f);
                    SaveManager.deleteSlot(i + 1);
                    refreshSlots();
                    return;
                }
            }
            if (btnSimpleBack.contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                currentTab = MenuTab.HOME;
            }
        } else if (currentTab == MenuTab.CONTROLS) {
            if (btnSimpleBack.contains(x, y)) {
                game.audio.play("confirm-1.wav", 0.45f);
                currentTab = MenuTab.HOME;
            }
        }
    }

    private void handleKeyboardShortcuts() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            currentTab = MenuTab.HOME;
            return;
        }
        if (currentTab == MenuTab.HOME) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) currentTab = MenuTab.NEW_GAME;
            else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
                refreshSlots();
                currentTab = MenuTab.LOAD_SLOTS;
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) currentTab = MenuTab.CONTROLS;
            else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) Gdx.app.exit();
        } else if (currentTab == MenuTab.NEW_GAME) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) startNewGame();
        } else if (currentTab == MenuTab.LOAD_SLOTS) {
            for (int i = 0; i < GameConfig.MAX_SAVE_SLOTS; i++) {
                if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i) && slotSummaries[i].exists) {
                    loadGameSlot(i + 1);
                }
            }
        }
    }

    private void randomizeSeed() {
        seedInput = String.valueOf(100000 + new Random().nextInt(899999));
    }

    private long parseSeed() {
        String s = seedInput.trim();
        if (s.isEmpty()) return System.currentTimeMillis() % 1000000L;
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return Math.abs((long) s.hashCode());
        }
    }

    private void startNewGame() {
        Gdx.input.setInputProcessor(null);
        game.setScreen(new GameScreen(game, parseSeed(), -1));
        dispose();
    }

    private void loadGameSlot(int slot) {
        Gdx.input.setInputProcessor(null);
        long seed = SaveManager.readSeedFromSlot(slot);
        game.setScreen(new GameScreen(game, seed, slot));
        dispose();
    }

    @Override
    public void render(float delta) {
        handleKeyboardShortcuts();
        if (game.getScreen() != this) return;
        animator.update(delta);
        particles.update(delta);

        fireflyTimer += delta;
        if (fireflyTimer >= 0.14f) {
            fireflyTimer = 0f;
            particles.spawnFirefly(MathUtils.random(40f, 1240f), MathUtils.random(40f, 680f));
        }

        ScreenUtils.clear(0.06f, 0.04f, 0.11f, 1f);
        camera.update();

        // Fundal decorativ + butoane
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Sol padure stilizat in partea de jos
        shapes.setColor(0.10f, 0.19f, 0.14f, 1f);
        shapes.rect(0, 0, 1280, 140);
        shapes.setColor(0.14f, 0.25f, 0.18f, 1f);
        shapes.rect(0, 136, 1280, 8);

        if (currentTab == MenuTab.HOME) {
            for (Rectangle r : homeBtns) drawButtonRect(r, 0x1c142dff, 0xe0a938ff);
        } else if (currentTab == MenuTab.NEW_GAME) {
            shapes.setColor(0.09f, 0.06f, 0.16f, 0.94f);
            shapes.rect(390, 200, 500, 290);
            // Casuta input Seed
            shapes.setColor(0.18f, 0.13f, 0.28f, 1f);
            shapes.rect(440, 368, 400, 48);
            drawButtonRect(btnRandomSeed, 0x2b1d45ff, 0xa855f7ff);
            drawButtonRect(btnBack, 0x2b1d45ff, 0x94a3b8ff);
            drawButtonRect(btnStartSeed, 0x1f3d2bff, 0x4ade80ff);
        } else if (currentTab == MenuTab.LOAD_SLOTS) {
            shapes.setColor(0.09f, 0.06f, 0.16f, 0.94f);
            shapes.rect(310, 90, 660, 400);
            for (int i = 0; i < GameConfig.MAX_SAVE_SLOTS; i++) {
                drawButtonRect(slotBtns[i], slotSummaries[i].exists ? 0x1c142dff : 0x130e1fff, 0xe0a938ff);
                if (slotSummaries[i].exists) {
                    drawButtonRect(deleteBtns[i], 0x451a1aff, 0xf87171ff);
                }
            }
            drawButtonRect(btnSimpleBack, 0x2b1d45ff, 0x94a3b8ff);
        } else if (currentTab == MenuTab.CONTROLS) {
            shapes.setColor(0.09f, 0.06f, 0.16f, 0.95f);
            shapes.rect(280, 90, 720, 400);
            drawButtonRect(btnSimpleBack, 0x2b1d45ff, 0x94a3b8ff);
        }
        shapes.end();

        // Sprite-uri animate & text
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        particles.render(game.batch, sprites.get("pixel"));

        animator.drawAnimated(game.batch, sprites.get("witch"), 130, 125, 110, 138, false, false);
        animator.drawAnimated(game.batch, sprites.get("familiar"), 238, 122, 54, 54, false, false);
        animator.drawAnimated(game.batch, sprites.get("king"), 1030, 125, 116, 144, false, true);

        titleFont.setColor(new Color(0xe0a938ff));
        titleFont.draw(game.batch, "WHISPERS OF THE WILDWOOD", 315, 635);
        font.setColor(new Color(0xd8b4feff));
        font.draw(game.batch, "Editia v2.0  -  Open World & Seed Generator", 425, 575);

        if (currentTab == MenuTab.HOME) {
            String[] labels = {
                    "[1] Joc Nou (Alege Seed)",
                    "[2] Incarca Salvare (3 Sloturi)",
                    "[3] Controale & Ghid",
                    "[4] Iesire"
            };
            font.setColor(Color.WHITE);
            for (int i = 0; i < homeBtns.length; i++) {
                font.draw(game.batch, labels[i], homeBtns[i].x + 28, homeBtns[i].y + 34);
            }
        } else if (currentTab == MenuTab.NEW_GAME) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(game.batch, "GENERARE LUME NOUA (SEED)", 475, 465);
            smallFont.setColor(new Color(0xcbd5e1ff));
            smallFont.draw(game.batch, "Scrie un seed (cifre/litere) pentru harta:", 440, 434);
            font.setColor(Color.WHITE);
            font.draw(game.batch, seedInput + "_", 456, 402);

            smallFont.setColor(new Color(0xd8b4feff));
            smallFont.draw(game.batch, "Seed Aleator", btnRandomSeed.x + 42, btnRandomSeed.y + 30);
            smallFont.setColor(Color.WHITE);
            smallFont.draw(game.batch, "Inapoi", btnBack.x + 70, btnBack.y + 30);
            font.setColor(new Color(0x86efacff));
            font.draw(game.batch, "[ENTER] Porneste Aventura!", btnStartSeed.x + 55, btnStartSeed.y + 34);
        } else if (currentTab == MenuTab.LOAD_SLOTS) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(game.batch, "SELECTEAZA UN SLOT DE SALVARE", 455, 470);
            for (int i = 0; i < GameConfig.MAX_SAVE_SLOTS; i++) {
                SaveManager.SlotSummary s = slotSummaries[i];
                Rectangle r = slotBtns[i];
                if (s.exists) {
                    font.setColor(Color.WHITE);
                    font.draw(game.batch,
                            "Slot " + s.slotIndex + "  -  Ziua " + s.day + " (" + s.zoneName + ")",
                            r.x + 16, r.y + 52);
                    smallFont.setColor(new Color(0xd8b4feff));
                    smallFont.draw(game.batch,
                            "Seed: " + s.seed + " | Galbeni: " + s.gold
                                    + " | Padure " + s.forestProtection + " / Sat " + s.villagerTrust + " / Coroana " + s.kingAlliance,
                            r.x + 16, r.y + 24);
                    smallFont.setColor(new Color(0xf87171ff));
                    smallFont.draw(game.batch, "Sterge", deleteBtns[i].x + 10, deleteBtns[i].y + 30);
                } else {
                    font.setColor(new Color(0x94a3b8ff));
                    font.draw(game.batch, "Slot " + s.slotIndex + "  -  [Gol]", r.x + 16, r.y + 40);
                }
            }
            font.setColor(Color.WHITE);
            font.draw(game.batch, "Inapoi", btnSimpleBack.x + 85, btnSimpleBack.y + 32);
        } else if (currentTab == MenuTab.CONTROLS) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(game.batch, "CONTROALE & MECANICI v2", 495, 465);
            smallFont.setColor(Color.WHITE);
            String[] lines = {
                    "- WASD / Sageti: Deplasare prin cele 4 zone ale lumii",
                    "- E / Space: Culege plante, vorbeste cu NPC-uri, foloseste Cazanul, intra in casuta",
                    "- 1..9: Selectare obiect din hotbar",
                    "- F: Planteaza seminte / Uda cu stropitoarea / Recolteaza / Bea potiunea",
                    "- C: Meniu Cazan (prepara potiuni) | Q: Lista de misiuni",
                    "- M: Harta lumii | F2: Setari audio | ESC: Pauza / Iesire din casa"
            };
            float ly = 415;
            for (String line : lines) {
                smallFont.draw(game.batch, line, 315, ly);
                ly -= 36;
            }
            font.setColor(Color.WHITE);
            font.draw(game.batch, "Inapoi", btnSimpleBack.x + 85, btnSimpleBack.y + 32);
        }
        game.batch.end();
    }

    private void drawButtonRect(Rectangle r, int fillHex, int borderHex) {
        shapes.setColor(new Color(borderHex));
        shapes.rect(r.x - 2, r.y - 2, r.width + 4, r.height + 4);
        shapes.setColor(new Color(fillHex));
        shapes.rect(r.x, r.y, r.width, r.height);
    }

    @Override
    public void dispose() {
        shapes.dispose();
        titleFont.dispose();
        font.dispose();
        smallFont.dispose();
        sprites.dispose();
        animator.dispose();
        particles.dispose();
    }
}
