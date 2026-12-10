package com.wildwood.narrative;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestioneaza dialogurile ramificate din assets/data/dialogues.json,
 * inclusiv cerinte de obiecte/galbeni, recompense si declansarea finalurilor.
 */
public class DialogueManager {
    public static class Choice {
        public final String label;
        public final int forestDelta;
        public final int kingDelta;
        public final int villagerDelta;
        public final String reply;
        public final ItemType requiredItem;
        public final int requiredCount;
        public final boolean consumeItem;
        public final int costGold;
        public final int rewardGold;
        public final ItemType rewardItem;
        public final int rewardCount;
        public final String completeQuest;
        public final boolean triggerEnding;

        public Choice(JsonValue c) {
            this.label = c.getString("label", "");
            this.forestDelta = c.getInt("forestProtectionDelta", 0);
            this.kingDelta = c.getInt("kingAllianceDelta", 0);
            this.villagerDelta = c.getInt("villagerTrustDelta", 0);
            this.reply = c.getString("reply", "");

            String reqId = c.getString("requiredItem", "");
            this.requiredItem = reqId.isEmpty() ? null : ItemType.fromId(reqId);
            this.requiredCount = c.getInt("requiredCount", 0);
            this.consumeItem = c.getBoolean("consumeItem", false);
            this.costGold = c.getInt("costGold", 0);
            this.rewardGold = c.getInt("rewardGold", 0);

            String rewId = c.getString("rewardItem", "");
            this.rewardItem = rewId.isEmpty() ? null : ItemType.fromId(rewId);
            this.rewardCount = c.getInt("rewardCount", 0);

            this.completeQuest = c.getString("completeQuest", "");
            this.triggerEnding = c.getBoolean("triggerEnding", false);
        }
    }

    private final JsonValue root;
    private boolean active = false;
    private String speaker = "";
    private final List<String> lines = new ArrayList<>();
    private final List<Choice> choices = new ArrayList<>();
    private int lineIndex = 0;
    private String replyText = null;
    private boolean pendingEnding = false;
    private QuestManager questRef;

    public void setQuestManager(QuestManager questManager) {
        this.questRef = questManager;
    }

    public DialogueManager() {
        root = new JsonReader().parse(Gdx.files.internal("data/dialogues.json"));
    }

    public void startDialogue(String nodeId) {
        JsonValue node = root.get(nodeId);
        if (node == null) return;

        lines.clear();
        choices.clear();
        lineIndex = 0;
        replyText = null;
        pendingEnding = false;
        speaker = node.getString("speaker", "");

        JsonValue linesVal = node.get("lines");
        if (linesVal != null) {
            for (JsonValue l : linesVal) {
                lines.add(l.asString());
            }
        }

        JsonValue choicesVal = node.get("choices");
        if (choicesVal != null) {
            for (JsonValue c : choicesVal) {
                choices.add(new Choice(c));
            }
        }
        active = true;
    }

    public void advance(StoryState storyState) {
        if (!active) return;
        if (replyText != null) {
            active = false;
            replyText = null;
            if (pendingEnding) {
                storyState.evaluateEnding();
                pendingEnding = false;
            }
            return;
        }
        if (lineIndex < lines.size() - 1) {
            lineIndex++;
        } else if (choices.isEmpty()) {
            active = false;
        }
    }

    public boolean canChoose(Choice c, Inventory inv) {
        // Optiunile care finalizeaza o misiune pot fi folosite o singura data
        if (questRef != null && !c.completeQuest.isEmpty() && questRef.isCompleted(c.completeQuest)) {
            return false;
        }
        if (c.requiredItem != null && !inv.hasItem(c.requiredItem, c.requiredCount)) {
            return false;
        }
        return c.costGold <= 0 || inv.getGold() >= c.costGold;
    }

    public void choose(int index, StoryState storyState, Inventory inv, QuestManager quests) {
        if (!active || replyText != null || !isShowingChoices()) return;
        if (index < 0 || index >= choices.size()) return;
        Choice c = choices.get(index);
        if (!canChoose(c, inv)) {
            replyText = "Nu poti alege asta acum (obiecte lipsa sau misiune deja rezolvata).";
            return;
        }

        if (c.consumeItem && c.requiredItem != null) {
            inv.removeItem(c.requiredItem, c.requiredCount);
        }
        if (c.costGold > 0) {
            inv.spendGold(c.costGold);
        }
        if (c.rewardGold > 0) {
            inv.addGold(c.rewardGold);
        }
        if (c.rewardItem != null && c.rewardCount > 0) {
            inv.addItem(c.rewardItem, c.rewardCount);
        }
        if (!c.completeQuest.isEmpty()) {
            quests.completeQuest(c.completeQuest);
        }

        storyState.applyDeltas(c.forestDelta, c.villagerDelta, c.kingDelta);
        pendingEnding = c.triggerEnding;
        replyText = c.reply;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isShowingChoices() {
        return active && replyText == null && lineIndex >= lines.size() - 1 && !choices.isEmpty();
    }

    public String getSpeaker() {
        return speaker;
    }

    public String getCurrentText() {
        if (replyText != null) return replyText;
        if (lines.isEmpty()) return "";
        return lines.get(lineIndex);
    }

    public List<Choice> getChoices() {
        return choices;
    }
}
