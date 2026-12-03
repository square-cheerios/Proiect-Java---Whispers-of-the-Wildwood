package com.wildwood.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.alchemy.PotionSystem;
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
 * Interfata HUD completa: bara de stare, quest tracker, hotbar 1-9,
 * meniu crafting potiuni, dialog si ecran de final.
 */
public class HudRenderer implements Disposable {
    private final OrthographicCamera uiCamera;
    private final ShapeRenderer shapes;
    private final BitmapFont font;
    private final BitmapFont smallFont;

    public HudRenderer() {
        uiCamera = new OrthographicCamera();
        uiCamera.setToOrtho(false, 1280, 720);
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.3f);
        smallFont = new BitmapFont();
        smallFont.getData().setScale(1.05f);
    }

    public void resize(int width, int height) {
        uiCamera.setToOrtho(false, width, height);
    }

    public void render(
            SpriteBatch batch,
            SpriteLibrary sprites,
            Player player,
            Inventory inv,
            DayNightSystem dayNight,
            String zoneName,
            String interactPrompt,
            DialogueManager dialogue,
            StoryState story,
            QuestManager quests,
            PotionSystem potions,
            boolean showCrafting,
            boolean showAllQuests,
            String statusToast
    ) {
        float w = uiCamera.viewportWidth;
        float h = uiCamera.viewportHeight;
        uiCamera.update();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.setProjectionMatrix(uiCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);

        // Panou stanga-sus (Zi, Zona, Galbeni, Indicatori)
        shapes.setColor(0.08f, 0.06f, 0.14f, 0.80f);
        shapes.rect(14, h - 98, 470, 84);

        // Panou dreapta-sus (Misiuni)
        float questBoxH = showAllQuests ? 190 : 76;
        shapes.rect(w - 434, h - 14 - questBoxH, 420, questBoxH);

        // Hotbar jos (9 sloturi)
        float hotbarW = 9 * 54 + 12;
        float hotbarX = (w - hotbarW) / 2f;
        if (!dialogue.isActive() && story.getEnding() == StoryState.EndingType.NONE) {
            shapes.setColor(0.08f, 0.06f, 0.14f, 0.85f);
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

        // Prompt interactiune
        if (interactPrompt != null && !dialogue.isActive() && !showCrafting && story.getEnding() == StoryState.EndingType.NONE) {
            shapes.setColor(0.09f, 0.06f, 0.16f, 0.88f);
            shapes.rect(w / 2f - 200, 90, 400, 36);
        }

        // Meniu Crafting (Cazan)
        if (showCrafting && !dialogue.isActive()) {
            shapes.setColor(0.08f, 0.05f, 0.15f, 0.94f);
            shapes.rect(w / 2f - 310, h / 2f - 150, 620, 300);
            shapes.setColor(0.66f, 0.33f, 0.97f, 1f);
            shapes.rect(w / 2f - 310, h / 2f + 147, 620, 3);
        }

        // Caseta de dialog
        if (dialogue.isActive()) {
            shapes.setColor(0.09f, 0.06f, 0.16f, 0.93f);
            shapes.rect(40, 20, w - 80, 200);
            shapes.setColor(0.88f, 0.66f, 0.22f, 1f);
            shapes.rect(40, 217, w - 80, 3);
        }

        // Ecran Final
        if (story.getEnding() != StoryState.EndingType.NONE) {
            shapes.setColor(0.04f, 0.03f, 0.08f, 0.94f);
            shapes.rect(0, 0, w, h);
            shapes.setColor(0.12f, 0.09f, 0.20f, 0.98f);
            shapes.rect(w / 2f - 360, h / 2f - 160, 720, 320);
        }
        shapes.end();

        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();

        // Text stanga-sus
        font.setColor(new Color(0xf3e8ffff));
        font.draw(batch, "Ziua " + dayNight.getDay() + " (" + dayNight.getPhaseName() + ")  -  " + zoneName, 26, h - 24);
        font.setColor(new Color(0xe0a938ff));
        font.draw(batch,
                "Galbeni: " + inv.getGold()
                        + "  |  Padure: " + story.getForestProtection()
                        + "  |  Sat: " + story.getVillagerTrust()
                        + "  |  Coroana: " + story.getKingAlliance(),
                26, h - 50);

        String buffs = "F5: Save | F9: Load | C: Cazan | Q: Misiuni";
        if (player.isSwiftActive()) buffs += "  [Pas Iute " + (int) player.getSwiftTimer() + "s]";
        if (player.isWhisperActive()) buffs += "  [Soapte " + (int) player.getWhisperTimer() + "s]";
        smallFont.setColor(new Color(0xc4b5fdff));
        smallFont.draw(batch, buffs, 26, h - 76);

        // Text dreapta-sus (Misiuni)
        font.setColor(new Color(0xe0a938ff));
        font.draw(batch, "Misiuni [Q]", w - 420, h - 24);
        if (showAllQuests) {
            float qy = h - 52;
            for (QuestManager.Quest q : quests.getQuests()) {
                smallFont.setColor(q.completed ? new Color(0x4ade80ff) : Color.WHITE);
                String prefix = q.completed ? "[OK] " : "[ ] ";
                smallFont.draw(batch, prefix + q.title, w - 420, qy);
                qy -= 20;
                smallFont.setColor(new Color(0xcbd5e1ff));
                smallFont.draw(batch, "   " + q.description, w - 420, qy, 395, -1, true);
                qy -= 24;
            }
        } else {
            QuestManager.Quest activeQ = quests.getCurrentActiveQuest();
            smallFont.setColor(Color.WHITE);
            if (activeQ != null) {
                smallFont.draw(batch, activeQ.title + ": " + activeQ.description, w - 420, h - 50, 395, -1, true);
            } else {
                smallFont.setColor(new Color(0x4ade80ff));
                smallFont.draw(batch, "Toate misiunile au fost finalizate!", w - 420, h - 50);
            }
        }

        // Hotbar iconite & cantitati
        if (!dialogue.isActive() && story.getEnding() == StoryState.EndingType.NONE) {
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

        if (interactPrompt != null && !dialogue.isActive() && !showCrafting && story.getEnding() == StoryState.EndingType.NONE) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(batch, interactPrompt, w / 2f - 185, 115);
        }

        if (statusToast != null) {
            font.setColor(new Color(0x86efacff));
            font.draw(batch, statusToast, 26, h - 118);
        }

        // Meniu Crafting
        if (showCrafting && !dialogue.isActive()) {
            font.setColor(new Color(0xd8b4feff));
            font.draw(batch, "CAZANUL VRAJITOAREI - Prepara Potiuni [ESC / C inchide]", w / 2f - 285, h / 2f + 128);

            List<PotionSystem.Recipe> recs = potions.getRecipes();
            float ry = h / 2f + 80;
            for (int i = 0; i < recs.size(); i++) {
                PotionSystem.Recipe r = recs.get(i);
                boolean ok = potions.canCraft(r, inv);
                font.setColor(ok ? new Color(0x4ade80ff) : new Color(0xf87171ff));
                font.draw(batch, "[" + (i + 1) + "] " + r.name, w / 2f - 285, ry);

                StringBuilder ingStr = new StringBuilder("Ingrediente: ");
                for (int j = 0; j < r.ingredients.size(); j++) {
                    ItemType ing = r.ingredients.get(j);
                    ingStr.append(ing.getDisplayName())
                            .append(" (").append(inv.getCount(ing)).append("/1)");
                    if (j < r.ingredients.size() - 1) ingStr.append(", ");
                }
                smallFont.setColor(new Color(0xe2e8f0ff));
                smallFont.draw(batch, ingStr.toString(), w / 2f - 265, ry - 24);
                ry -= 70;
            }
        }

        // Dialog
        if (dialogue.isActive()) {
            font.setColor(new Color(0xe0a938ff));
            font.draw(batch, dialogue.getSpeaker(), 60, 200);

            font.setColor(Color.WHITE);
            font.draw(batch, dialogue.getCurrentText(), 60, 168, w - 120, -1, true);

            if (dialogue.isShowingChoices()) {
                List<DialogueManager.Choice> choices = dialogue.getChoices();
                float cy = 110;
                for (int i = 0; i < choices.size(); i++) {
                    DialogueManager.Choice c = choices.get(i);
                    boolean avail = dialogue.canChoose(c, inv);
                    smallFont.setColor(avail ? new Color(0xd8b4feff) : new Color(0x94a3b8ff));
                    smallFont.draw(batch, "[" + (i + 1) + "] " + c.label, 68, cy);
                    cy -= 25;
                }
            } else {
                smallFont.setColor(new Color(0xcbd5e1ff));
                smallFont.draw(batch, "[E / Space] Continua", w - 230, 44);
            }
        }

        // Ecran Final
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
            font.draw(batch, "Apasa [R] pentru a incepe o poveste noua", w / 2f - 320, h / 2f - 110);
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
