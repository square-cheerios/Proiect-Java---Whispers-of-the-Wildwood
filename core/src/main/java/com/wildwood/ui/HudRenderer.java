package com.wildwood.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.alchemy.PotionSystem;
import com.wildwood.entities.Npc;
import com.wildwood.entities.Player;
import com.wildwood.graphics.SpriteLibrary;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;
import com.wildwood.narrative.DialogueManager;
import com.wildwood.narrative.QuestManager;
import com.wildwood.narrative.StoryState;
import com.wildwood.world.DayNightSystem;

import java.util.List;

/**
 * Interfata HUD v2.1:
 * - masurare dinamica cu GlyphLayout pentru a preveni suprapunerea textului la misiuni
 * - afisare Capitol curent din Storyline
 * - minimap live, bara energie, hotbar, crafting, pauza si finaluri
 */
public class HudRenderer implements Disposable {
    private final OrthographicCamera uiCamera;
    private final ShapeRenderer shapes;
    private final BitmapFont font;
    private final BitmapFont smallFont;
    private final GlyphLayout layout = new GlyphLayout();

    public HudRenderer() {
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, 1280, 720);
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.28f);
        smallFont = new BitmapFont();
        smallFont.getData().setScale(1.02f);
    }

    public void resize(int width, int height) {
        uiCamera.setToOrtho(false, width, height);
    }

    private float computeQuestPanelHeight(QuestManager quests, boolean showAllQuests) {
        float padTop = 58f;
        float textWidth = 400f;
        if (!showAllQuests) {
            QuestManager.Quest active = quests.getCurrentActiveQuest();
            String desc = active != null ? (active.title + ": " + active.description) : "Toate misiunile au fost finalizate!";
            layout.setText(smallFont, desc, Color.WHITE, textWidth, Align.left, true);
            return Math.max(92f, padTop + layout.height + 16f);
        }

        float total = padTop;
        for (QuestManager.Quest q : quests.getQuests()) {
            total += 20f;
            layout.setText(smallFont, q.description, Color.WHITE, textWidth - 16f, Align.left, true);
            total += layout.height + 14f;
        }
        return total + 10f;
    }

    public void render(
            SpriteBatch batch,
            SpriteLibrary sprites,
            MinimapRenderer minimap,
            Player player,
            List<Npc> npcs,
            Inventory inv,
            DayNightSystem dayNight,
            long worldSeed,
            String zoneName,
            String interactPrompt,
            DialogueManager dialogue,
            StoryState story,
            QuestManager quests,
            PotionSystem potions,
            boolean showCrafting,
            boolean showAllQuests,
            boolean showPauseMenu,
            String statusToast
    ) {
        float w = uiCamera.viewportWidth;
        float h = uiCamera.viewportHeight;
        uiCamera.update();

        float questBoxW = 436f;
        float questBoxH = computeQuestPanelHeight(quests, showAllQuests);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(uiCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Panou stanga-sus (Zi, Zona, Galbeni, Energie)
        shapes.setColor(0.08f, 0.06f, 0.14f, 0.85f);
        shapes.rect(14, h - 114, 520, 100);

        // Bara energie
        shapes.setColor(0.18f, 0.12f, 0.25f, 1f);
        shapes.rect(26, h - 104, 180, 10);
        shapes.setColor(0.28f, 0.85f, 0.48f, 1f);
        shapes.rect(26, h - 104, 180f * (player.getHealth() / 100f), 10);

        // Panou dreapta-sus (Storyline + Misiuni dimensionat dinamic!)
        shapes.setColor(0.08f, 0.06f, 0.14f, 0.86f);
        shapes.rect(w - questBoxW - 14, h - 14 - questBoxH, questBoxW, questBoxH);

        // Hotbar jos (9 sloturi)
        float hotbarW = 9 * 54 + 12;
        float hotbarX = (w - hotbarW) / 2f;
        if (!dialogue.isActive() && !showPauseMenu && story.getEnding() == StoryState.EndingType.NONE) {
            shapes.setColor(0.08f, 0.06f, 0.14f, 0.86f);
            shapes.rect(hotbarX, 14, hotbarW, 64);

            for (int i = 0; i < Inventory.MAX_SLOTS; i++) {
                float sx = hotbarX + 8 + i * 54;
                if (i == inv.getSelectedIndex()) {
                    shapes.setColor(0.88f, 0.66f, 0.22f, 0.95f);
                    shapes.rect(sx - 2, 20, 50, 50);
                }
                shapes.setColor(0.16f, 0.13f, 0.24f, 0.95f);
                shapes.rect(sx, 22, 46, 46);
            }
        }

        if (interactPrompt != null && !dialogue.isActive() && !showCrafting && !showPauseMenu && story.getEnding() == StoryState.EndingType.NONE) {
            shapes.setColor(0.09f, 0.06f, 0.16f, 0.88f);
            shapes.rect(w / 2f - 220, 90, 440, 36);
        }

        if (showCrafting && !dialogue.isActive() && !showPauseMenu) {
            shapes.setColor(0.08f, 0.05f, 0.15f, 0.94f);
            shapes.rect(w / 2f - 310, h / 2f - 180, 620, 360);
            shapes.setColor(0.66f, 0.33f, 0.97f, 1f);
            shapes.rect(w / 2f - 310, h / 2f + 177, 620, 3);
        }

        if (showPauseMenu) {
            shapes.setColor(0.04f, 0.03f, 0.08f, 0.72f);
            shapes.rect(0, 0, w, h);
            shapes.setColor(0.10f, 0.07f, 0.18f, 0.96f);
            shapes.rect(w / 2f - 240, h / 2f - 165, 480, 330);
            shapes.setColor(0.88f, 0.66f, 0.22f, 1f);
            shapes.rect(w / 2f - 240, h / 2f + 162, 480, 3);
        }

        if (dialogue.isActive()) {
            shapes.setColor(0.09f, 0.06f, 0.16f, 0.93f);
            shapes.rect(40, 20, w - 80, 200);
            shapes.setColor(0.88f, 0.66f, 0.22f, 1f);
            shapes.rect(40, 217, w - 80, 3);
        }

        if (story.getEnding() != StoryState.EndingType.NONE) {
            shapes.setColor(0.04f, 0.03f, 0.08f, 0.94f);
            shapes.rect(0, 0, w, h);
            shapes.setColor(0.12f, 0.09f, 0.20f, 0.98f);
            shapes.rect(w / 2f - 360, h / 2f - 160, 720, 320);
        }
        shapes.end();

        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();

        // Minimap in coltul dreapta-jos
        if (!dialogue.isActive() && story.getEnding() == StoryState.EndingType.NONE && !"Casa vrajitoarei".equals(zoneName) && !"Sala Tronului".equals(zoneName) && !"Casa din sat".equals(zoneName)) {
            minimap.render(batch, w - 196, 18, player, npcs);
            smallFont.setColor(new Color(0xcbd5e1ff));
            smallFont.draw(batch, "Seed: " + worldSeed, w - 196, 156);
        }

        // Text stanga-sus
        font.setColor(new Color(0xf3e8ffff));
        font.draw(batch, "Ziua " + dayNight.getDay() + " (" + dayNight.getPhaseName() + ")  -  " + zoneName, 26, h - 22);
        font.setColor(new Color(0xe0a938ff));
        font.draw(batch,
                "Galbeni: " + inv.getGold()
                        + "  |  Padure: " + story.getForestProtection()
                        + "  |  Sat: " + story.getVillagerTrust()
                        + "  |  Coroana: " + story.getKingAlliance(),
                26, h - 48);

        String buffs = "ESC: Pauza | Q: Toate Misiunile";
        if ("Casa vrajitoarei".equals(zoneName) || !"Sala Tronului".equals(zoneName) && !"Casa din sat".equals(zoneName)) {
            buffs = "ESC: Pauza | C: Cazan | Q: Toate Misiunile";
        }
        if (player.isSwiftActive()) buffs += "  [Pas Iute " + (int) player.getSwiftTimer() + "s]";
        if (player.isWhisperActive()) buffs += "  [Soapte " + (int) player.getWhisperTimer() + "s]";
        smallFont.setColor(new Color(0xc4b5fdff));
        smallFont.draw(batch, buffs, 26, h - 72);
        smallFont.setColor(new Color(0x86efacff));
        smallFont.draw(batch, "Energie " + player.getHealth() + "%", 215, h - 94);

        // Text dreapta-sus (Storyline + Misiuni fara suprapunere!)
        float qx = w - questBoxW + 2f;
        font.setColor(new Color(0xe0a938ff));
        font.draw(batch, quests.getCurrentChapter() + "  [Q]", qx, h - 24);

        float qy = h - 52f;
        if (showAllQuests) {
            for (QuestManager.Quest q : quests.getQuests()) {
                smallFont.setColor(q.completed ? new Color(0x4ade80ff) : new Color(0xfef08aff));
                smallFont.draw(batch, (q.completed ? "[OK] " : "[ ] ") + q.title + (q.side ? " (secundara)" : ""), qx, qy);
                qy -= 20f;
                smallFont.setColor(new Color(0xe2e8f0ff));
                layout.setText(smallFont, q.description, smallFont.getColor(), 384f, Align.left, true);
                smallFont.draw(batch, layout, qx + 14f, qy);
                qy -= (layout.height + 14f);
            }
        } else {
            QuestManager.Quest activeQ = quests.getCurrentActiveQuest();
            if (activeQ != null) {
                smallFont.setColor(Color.WHITE);
                layout.setText(smallFont, activeQ.title + ": " + activeQ.description, Color.WHITE, 400f, Align.left, true);
                smallFont.draw(batch, layout, qx, qy);
            } else {
                smallFont.setColor(new Color(0x4ade80ff));
                smallFont.draw(batch, "Toate misiunile au fost finalizate!", qx, qy);
            }
        }

        // Hotbar iconite
        if (!dialogue.isActive() && !showPauseMenu && story.getEnding() == StoryState.EndingType.NONE) {
            List<Inventory.Slot> slots = inv.getSlots();
            for (int i = 0; i < Inventory.MAX_SLOTS; i++) {
                float sx = hotbarX + 8 + i * 54;
                smallFont.setColor(new Color(0x94a3b8ff));
                smallFont.draw(batch, String.valueOf(i + 1), sx + 3, 66);
                if (i < slots.size()) {
                    Inventory.Slot s = slots.get(i);
                    batch.draw(sprites.getForItem(s.type), sx + 9, 28, 28, 28);
                    if (s.count > 1) {
                        smallFont.setColor(Color.WHITE);
                        smallFont.draw(batch, String.valueOf(s.count), sx + 32, 34);
                    }
                }
            }
            Inventory.Slot sel = inv.getSelectedSlot();
            if (sel != null) {
                smallFont.setColor(new Color(0xfef08aff));
                smallFont.draw(batch, sel.type.getDisplayName() + " - " + sel.type.getDescription(), hotbarX, 94);
            }
        }

        if (interactPrompt != null && !dialogue.isActive() && !showCrafting && !showPauseMenu && story.getEnding() == StoryState.EndingType.NONE) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(batch, interactPrompt, w / 2f - 195, 115);
        }

        if (statusToast != null) {
            font.setColor(new Color(0x86efacff));
            font.draw(batch, statusToast, 26, h - 134);
        }

        if (showCrafting && !dialogue.isActive() && !showPauseMenu) {
            font.setColor(new Color(0xd8b4feff));
            font.draw(batch, "CAZANUL VRAJITOAREI [ESC / C inchide]", w / 2f - 285, h / 2f + 158);
            List<PotionSystem.Recipe> recs = potions.getRecipes();
            float ry = h / 2f + 114;
            for (int i = 0; i < recs.size(); i++) {
                PotionSystem.Recipe r = recs.get(i);
                boolean ok = potions.canCraft(r, inv);
                batch.draw(sprites.getForItem(r.result), w / 2f - 290, ry - 28, 28, 28);
                font.setColor(ok ? new Color(0x4ade80ff) : new Color(0xf87171ff));
                font.draw(batch, "[" + (i + 1) + "] " + r.name, w / 2f - 252, ry);

                StringBuilder ingStr = new StringBuilder("Ingrediente: ");
                for (int j = 0; j < r.ingredients.size(); j++) {
                    ItemType ing = r.ingredients.get(j);
                    ingStr.append(ing.getDisplayName()).append(" (").append(inv.getCount(ing)).append("/1)");
                    if (j < r.ingredients.size() - 1) ingStr.append(", ");
                }
                smallFont.setColor(new Color(0xe2e8f0ff));
                smallFont.draw(batch, ingStr.toString(), w / 2f - 252, ry - 22);
                ry -= 68;
            }
        }

        if (showPauseMenu) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(batch, "MENIU PAUZA", w / 2f - 85, h / 2f + 135);
            smallFont.setColor(new Color(0xcbd5e1ff));
            smallFont.draw(batch, "Seed harta: " + worldSeed, w / 2f - 200, h / 2f + 98);

            font.setColor(Color.WHITE);
            font.draw(batch, "[ESC] Continua jocul", w / 2f - 200, h / 2f + 55);
            font.setColor(new Color(0x86efacff));
            font.draw(batch, "[1] Salveaza in Slot 1", w / 2f - 200, h / 2f + 15);
            font.draw(batch, "[2] Salveaza in Slot 2", w / 2f - 200, h / 2f - 20);
            font.draw(batch, "[3] Salveaza in Slot 3", w / 2f - 200, h / 2f - 55);
            font.setColor(new Color(0xf87171ff));
            font.draw(batch, "[M] Inapoi la Meniul Principal", w / 2f - 200, h / 2f - 110);
        }

        if (dialogue.isActive()) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(batch, dialogue.getSpeaker(), 60, 200);
            font.setColor(Color.WHITE);
            font.draw(batch, dialogue.getVisibleText(), 60, 168, w - 120, -1, true);

            if (dialogue.isShowingChoices()) {
                List<DialogueManager.Choice> choices = dialogue.getChoices();
                float cy = 112;
                for (int i = 0; i < choices.size(); i++) {
                    DialogueManager.Choice c = choices.get(i);
                    boolean avail = dialogue.canChoose(c, inv);
                    smallFont.setColor(avail ? new Color(0xd8b4feff) : new Color(0x94a3b8ff));
                    smallFont.draw(batch, "[" + (i + 1) + "] " + c.label, 68, cy);
                    cy -= 22;
                }
            } else {
                smallFont.setColor(new Color(0xcbd5e1ff));
                smallFont.draw(batch, "[E / Space] Continua", w - 230, 44);
            }
        }

        if (story.getEnding() != StoryState.EndingType.NONE) {
            StoryState.EndingType end = story.getEnding();
            font.setColor(new Color(0xe0a938ff));
            font.draw(batch, end.title, w / 2f - 320, h / 2f + 110);
            font.setColor(Color.WHITE);
            font.draw(batch, end.summary, w / 2f - 320, h / 2f + 55, 640, -1, true);
            smallFont.setColor(new Color(0xd8b4feff));
            smallFont.draw(batch,
                    "Scor final -> Padure: " + story.getForestProtection()
                            + " | Sat: " + story.getVillagerTrust()
                            + " | Coroana: " + story.getKingAlliance(),
                    w / 2f - 320, h / 2f - 55);
            font.setColor(new Color(0x4ade80ff));
            font.draw(batch, "[R] Joaca din nou   |   [M] Meniu Principal", w / 2f - 320, h / 2f - 110);
        }

        batch.end();
    }

    @Override
    public void dispose() {
        shapes.dispose();
        font.dispose();
        smallFont.dispose();
    }
}
