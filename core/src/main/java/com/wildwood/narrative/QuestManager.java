package com.wildwood.narrative;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestioneaza misiunile si progresul pe capitole (Storyline).
 */
public class QuestManager {
    public static class Quest {
        public final String id;
        public final String chapter;
        public final String title;
        public final String description;
        public final ItemType requiredItem;
        public final int requiredCount;
        public boolean completed = false;

        public Quest(String id, String chapter, String title, String description, ItemType requiredItem, int requiredCount) {
            this.id = id;
            this.chapter = chapter;
            this.title = title;
            this.description = description;
            this.requiredItem = requiredItem;
            this.requiredCount = requiredCount;
        }
    }

    private final List<Quest> quests = new ArrayList<>();

    public QuestManager() {
        JsonValue root = new JsonReader().parse(Gdx.files.internal("data/quests.json"));
        for (JsonValue q : root) {
            String reqId = q.getString("requiredItem", "");
            ItemType reqItem = reqId.isEmpty() ? null : ItemType.fromId(reqId);
            quests.add(new Quest(
                    q.getString("id"),
                    q.getString("chapter", "Capitolul I"),
                    q.getString("title"),
                    q.getString("description"),
                    reqItem,
                    q.getInt("requiredCount", 0)
            ));
        }
    }

    public void updateProgress(Inventory inv) {
        for (Quest q : quests) {
            if (!q.completed && "q_brew_whisper".equals(q.id) && inv.hasItem(ItemType.WHISPER_POTION, 1)) {
                q.completed = true;
            }
        }
    }

    public void completeQuest(String id) {
        if (id == null || id.isEmpty()) return;
        for (Quest q : quests) {
            if (q.id.equals(id)) {
                q.completed = true;
            }
        }
    }

    public List<Quest> getQuests() {
        return quests;
    }

    public Quest getCurrentActiveQuest() {
        for (Quest q : quests) {
            if (!q.completed) return q;
        }
        return null;
    }

    public String getCurrentChapter() {
        Quest active = getCurrentActiveQuest();
        return active != null ? active.chapter : "Epilog - Povestea Completa";
    }
}
