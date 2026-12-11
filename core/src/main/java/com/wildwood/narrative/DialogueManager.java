package com.wildwood.narrative;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;

import java.util.ArrayList;
import java.util.List;

/** Gestioneaza dialogurile ramificate, cu efecte vocale tip Animal Crossing. */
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
        public final boolean closeDialogue;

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
            this.closeDialogue = c.getBoolean("closeDialogue", false);
        }
    }

    private int visible = 0;
    private float typing = 0f;
    private final JsonValue root;
    private void resetTyping() { visible = 0; typing = 0f; }
    public boolean isTyping() { return active && visible < getCurrentText().length(); }
    public void reveal() { visible = getCurrentText().length(); }
    public String getVisibleText() {
        String t = getCurrentText();
        return t.substring(0, Math.min(visible, t.length()));
    }

    public void updateVoice(float delta, com.wildwood.audio.AudioManager audio) {
        if (!isTyping()) return;
        typing += delta * 28f;
        int count = (int) typing;
        if (count == 0) return;
        typing -= count;
        String t = getCurrentText();
        int old = visible;
        visible = Math.min(t.length(), visible + count);
        for (int i = old; i < visible; i++) {
            if (i % 2 == 0 && Character.isLetterOrDigit(t.charAt(i))) {
                float pitch = 1f;
                switch (speaker) {
                    case "Apotecara Elena" -> pitch = 1.45f;
                    case "Negustoreasa Mara" -> pitch = 1.18f;
                    case "Copilul Curios" -> pitch = 1.9f;
                    case "Padurarul Borin" -> pitch = .68f;
                    case "Capitanul Garzii" -> pitch = .82f;
                    case "Regele Aldric" -> pitch = .55f;
                    case "Vulpea Straveche" -> pitch = 1.25f;
                    case "Pisica Luna" -> pitch = 1.75f;
                }
                audio.play("voice-original.wav", .32f, pitch * (1f + .06f * (i % 3 - 1)));
                break;
            }
        }
    }

    private boolean active = false;
    private String speaker = "";
    private final List<String> lines = new ArrayList<>();
    private final List<Choice> choices = new ArrayList<>();
    private int lineIndex = 0;
    private String replyText = null;
    private boolean pendingEnding = false;
    private QuestManager questRef;

    public void setQuestManager(QuestManager questManager) { this.questRef = questManager; }

    public DialogueManager() { root = new JsonReader().parse(Gdx.files.internal("data/dialogues.json")); }

    public void startDialogue(String nodeId) {
        JsonValue node = root.get(nodeId);
        if (node == null) return;
        lines.clear(); choices.clear(); lineIndex = 0; replyText = null; pendingEnding = false;
        speaker = node.getString("speaker", "");
        JsonValue linesVal = node.get("lines");
        if (linesVal != null) for (JsonValue l : linesVal) lines.add(l.asString());
        JsonValue choicesVal = node.get("choices");
        if (choicesVal != null) for (JsonValue c : choicesVal) choices.add(new Choice(c));
        active = true;
        resetTyping();
    }

    public void advance(StoryState storyState) {
        if (!active) return;
        if (isTyping()) { reveal(); return; }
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
            resetTyping();
        } else if (choices.isEmpty()) {
            active = false;
        }
    }

    public boolean canChoose(Choice c, Inventory inv) {
        if (questRef != null && !c.completeQuest.isEmpty() && questRef.isCompleted(c.completeQuest)) return false;
        if (c.requiredItem != null && !inv.hasItem(c.requiredItem, c.requiredCount)) return false;
        return c.costGold <= 0 || inv.getGold() >= c.costGold;
    }

    public void choose(int index, StoryState storyState, Inventory inv, QuestManager quests) {
        if (!active || replyText != null || !isShowingChoices()) return;
        if (index < 0 || index >= choices.size()) return;
        Choice c = choices.get(index);
        if (!canChoose(c, inv)) {
            resetTyping();
            replyText = "Nu poti alege asta acum (obiecte lipsa sau misiune deja rezolvata).";
            return;
        }
        if (c.consumeItem && c.requiredItem != null) inv.removeItem(c.requiredItem, c.requiredCount);
        if (c.costGold > 0) inv.spendGold(c.costGold);
        if (c.rewardGold > 0) inv.addGold(c.rewardGold);
        if (c.rewardItem != null && c.rewardCount > 0) inv.addItem(c.rewardItem, c.rewardCount);
        if (!c.completeQuest.isEmpty()) quests.completeQuest(c.completeQuest);

        storyState.applyDeltas(c.forestDelta, c.villagerDelta, c.kingDelta);
        pendingEnding = c.triggerEnding;
        if (c.closeDialogue) {
            active = false;
            replyText = null;
            pendingEnding = false;
            return;
        }
        replyText = c.reply;
        resetTyping();
    }

    public boolean isActive() { return active; }
    public boolean isShowingChoices() { return active && !isTyping() && replyText == null && lineIndex >= lines.size() - 1 && !choices.isEmpty(); }
    public String getSpeaker() { return speaker; }
    public String getCurrentText() {
        if (replyText != null) return replyText;
        if (lines.isEmpty()) return "";
        return lines.get(lineIndex);
    }
    public List<Choice> getChoices() { return choices; }
}
