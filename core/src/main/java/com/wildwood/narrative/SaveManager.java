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
 * Gestioneaza 3 sloturi de salvare in format JSON (save_slot_1..3.json),
 * incluzand seed-ul hartii, ziua, pozitia, inventarul si misiunile.
 */
public final class SaveManager {
    public static class SlotSummary {
        public final int slotIndex;
        public final boolean exists;
        public final long seed;
        public final int day;
        public final int gold;
        public final int forestProtection;
        public final int villagerTrust;
        public final int kingAlliance;
        public final String zoneName;

        public SlotSummary(int slotIndex) {
            this.slotIndex = slotIndex;
            this.exists = false;
            this.seed = 0L;
            this.day = 1;
            this.gold = 0;
            this.forestProtection = 50;
            this.villagerTrust = 30;
            this.kingAlliance = 20;
            this.zoneName = "Slot Gol";
        }

        public SlotSummary(
                int slotIndex,
                long seed,
                int day,
                int gold,
                int forestProtection,
                int villagerTrust,
                int kingAlliance,
                String zoneName
        ) {
            this.slotIndex = slotIndex;
            this.exists = true;
            this.seed = seed;
            this.day = day;
            this.gold = gold;
            this.forestProtection = forestProtection;
            this.villagerTrust = villagerTrust;
            this.kingAlliance = kingAlliance;
            this.zoneName = zoneName;
        }
    }

    private SaveManager() {
    }

    private static String fileNameFor(int slot) {
        return "save_slot_" + slot + ".json";
    }

    public static SlotSummary getSlotSummary(int slot) {
        FileHandle file = Gdx.files.local(fileNameFor(slot));
        if (!file.exists()) return new SlotSummary(slot);
        try {
            JsonValue root = new JsonReader().parse(file);
            return new SlotSummary(
                    slot,
                    root.getLong("seed", 12345L),
                    root.getInt("day", 1),
                    root.getInt("gold", 50),
                    root.getInt("forestProtection", 50),
                    root.getInt("villagerTrust", 30),
                    root.getInt("kingAlliance", 20),
                    root.getString("zoneName", "Poiana Vrajitoarei")
            );
        } catch (Exception e) {
            return new SlotSummary(slot);
        }
    }

    public static void deleteSlot(int slot) {
        FileHandle file = Gdx.files.local(fileNameFor(slot));
        if (file.exists()) {
            file.delete();
        }
    }

    public static long readSeedFromSlot(int slot) {
        FileHandle file = Gdx.files.local(fileNameFor(slot));
        if (!file.exists()) return 12345L;
        JsonValue root = new JsonReader().parse(file);
        return root.getLong("seed", 12345L);
    }

    public static void save(
            int slot,
            long worldSeed,
            String zoneName,
            Player player,
            Inventory inv,
            StoryState story,
            DayNightSystem dayNight,
            QuestManager quests
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"seed\": ").append(worldSeed).append(",\n");
        sb.append("  \"zoneName\": \"").append(zoneName).append("\",\n");
        sb.append("  \"playerX\": ").append(player.getX()).append(",\n");
        sb.append("  \"playerY\": ").append(player.getY()).append(",\n");
        sb.append("  \"health\": ").append(player.getHealth()).append(",\n");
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

        FileHandle file = Gdx.files.local(fileNameFor(slot));
        file.writeString(sb.toString(), false, "UTF-8");
    }

    public static boolean load(
            int slot,
            Player player,
            Inventory inv,
            StoryState story,
            DayNightSystem dayNight,
            QuestManager quests
    ) {
        FileHandle file = Gdx.files.local(fileNameFor(slot));
        if (!file.exists()) return false;

        JsonValue root = new JsonReader().parse(file);
        player.setPosition(root.getFloat("playerX", player.getX()), root.getFloat("playerY", player.getY()));
        player.syncHitbox();
        player.setHealth(root.getInt("health", 100));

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
