package com.wildwood.narrative;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.wildwood.entities.Player;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;
import com.wildwood.world.DayNightSystem;

/**
 * Salveaza si incarca progresul local in format JSON (savegame.json).
 */
public final class SaveManager {
    private static final String SAVE_FILE = "savegame.json";

    private SaveManager() {
    }

    public static void save(
            Player player,
            Inventory inv,
            StoryState story,
            DayNightSystem dayNight,
            QuestManager quests
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"playerX\": ").append(player.getX()).append(",\n");
        sb.append("  \"playerY\": ").append(player.getY()).append(",\n");
        sb.append("  \"gold\": ").append(inv.getGold()).append(",\n");
        sb.append("  \"day\": ").append(dayNight.getDay()).append(",\n");
        sb.append("  \"timeOfDay\": ").append(dayNight.getTimeOfDay()).append(",\n");
        sb.append("  \"forestProtection\": ").append(story.getForestProtection()).append(",\n");
        sb.append("  \"villagerTrust\": ").append(story.getVillagerTrust()).append(",\n");
        sb.append("  \"kingAlliance\": ").append(story.getKingAlliance()).append(",\n");

        sb.append("  \"items\": [\n");
        for (int i = 0; i < inv.getSlots().size(); i++) {
            Inventory.Slot s = inv.getSlots().get(i);
            sb.append("    {\"type\": \"").append(s.type.name()).append("\", \"count\": ").append(s.count).append("}");
            if (i < inv.getSlots().size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n");

        sb.append("  \"completedQuests\": [");
        boolean firstQ = true;
        for (QuestManager.Quest q : quests.getQuests()) {
            if (q.completed) {
                if (!firstQ) sb.append(", ");
                sb.append("\"").append(q.id).append("\"");
                firstQ = false;
            }
        }
        sb.append("]\n");
        sb.append("}");

        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(sb.toString(), false, "UTF-8");
    }

    public static boolean load(
            Player player,
            Inventory inv,
            StoryState story,
            DayNightSystem dayNight,
            QuestManager quests
    ) {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) return false;

        JsonValue root = new JsonReader().parse(file);
        player.setPosition(root.getFloat("playerX", player.getX()), root.getFloat("playerY", player.getY()));
        player.syncHitbox();

        dayNight.setState(root.getInt("day", 1), root.getFloat("timeOfDay", 0.2f));
        story.setValues(
                root.getInt("forestProtection", 50),
                root.getInt("villagerTrust", 30),
                root.getInt("kingAlliance", 20)
        );

        inv.clear();
        inv.addGold(root.getInt("gold", 50));
        JsonValue items = root.get("items");
        if (items != null) {
            for (JsonValue item : items) {
                ItemType type = ItemType.fromId(item.getString("type"));
                int count = item.getInt("count", 1);
                inv.addItem(type, count);
            }
        }

        for (QuestManager.Quest q : quests.getQuests()) {
            q.completed = false;
        }
        JsonValue completed = root.get("completedQuests");
        if (completed != null) {
            for (JsonValue qid : completed) {
                quests.completeQuest(qid.asString());
            }
        }
        return true;
    }
}
