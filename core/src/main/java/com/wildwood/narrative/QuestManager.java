package com.wildwood.narrative;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestioneaza misiunile principale (storyline pe capitole) si cele secundare.
 */
public class QuestManager {
    public static class Quest {
        public final String id;
        public final String chapter;
        public final String title;
        public final String description;
        public final ItemType requiredItem;
        public final int requiredCount;
        public final boolean side;
        public boolean completed = false;

        public Quest(String id, String chapter, String title, String description,
                     ItemType requiredItem, int requiredCount, boolean side) {
            this.id = id;
            this.chapter = chapter;
            this.title = title;
            this.description = description;
            this.requiredItem = requiredItem;
            this.requiredCount = requiredCount;
            this.side = side;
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
                    q.getInt("requiredCount", 0),
                    q.getBoolean("side", false)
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

    public boolean isCompleted(String id) {
        for (Quest q : quests) {
            if (q.id.equals(id)) return q.completed;
        }
        return false;
    }

    public List<Quest> getQuests() {
        return quests;
    }

    /** Prima misiune principala nefinalizata (misiunile secundare sunt ignorate). */
    public Quest getCurrentActiveQuest() {
        for (Quest q : quests) {
            if (!q.side && !q.completed) return q;
        }
        return null;
    }

    public int getPendingSideQuestCount() {
        int n = 0;
        for (Quest q : quests) {
            if (q.side && !q.completed) n++;
        }
        return n;
    }

    public String getCurrentChapter() {
        Quest active = getCurrentActiveQuest();
        return active != null ? active.chapter : "Epilog - Povestea Completa";
    }
}
