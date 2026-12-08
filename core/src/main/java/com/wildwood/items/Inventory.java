package com.wildwood.items;

import java.util.ArrayList;
import java.util.List;

/**
 * Inventar cu sloturi stivuibile (hotbar 1-9) si moneda (galbeni).
 */
public class Inventory {
    public static final int MAX_SLOTS = 9;

    public static class Slot {
        public ItemType type;
        public int count;

        public Slot(ItemType type, int count) {
            this.type = type;
            this.count = count;
        }
    }

    private final List<Slot> slots = new ArrayList<>();
    private int selectedIndex = 0;
    private int gold = 50;

    public Inventory() {
        addItem(ItemType.WATERING_CAN, 1);
        addItem(ItemType.MOON_SEED, 4);
        addItem(ItemType.LAVENDER_SEED, 4);
        addItem(ItemType.MUSHROOM_SPORE, 2);
        addItem(ItemType.SPRING_WATER, 2);
    }

    public boolean addItem(ItemType type, int amount) {
        if (type == null || amount <= 0) return false;
        for (Slot s : slots) {
            if (s.type == type) {
                s.count += amount;
                return true;
            }
        }
        if (slots.size() >= MAX_SLOTS) return false;
        slots.add(new Slot(type, amount));
        return true;
    }

    public boolean removeItem(ItemType type, int amount) {
        for (int i = 0; i < slots.size(); i++) {
            Slot s = slots.get(i);
            if (s.type == type) {
                if (s.count < amount) return false;
                s.count -= amount;
                if (s.count <= 0) {
                    slots.remove(i);
                    if (selectedIndex >= slots.size() && selectedIndex > 0) {
                        selectedIndex = slots.size() - 1;
                    }
                }
                return true;
            }
        }
        return false;
    }

    public int getCount(ItemType type) {
        for (Slot s : slots) {
            if (s.type == type) return s.count;
        }
        return 0;
    }

    public boolean hasItem(ItemType type, int amount) {
        return getCount(type) >= amount;
    }

    public Slot getSelectedSlot() {
        if (selectedIndex < 0 || selectedIndex >= slots.size()) return null;
        return slots.get(selectedIndex);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int idx) {
        if (idx >= 0 && idx < MAX_SLOTS) {
            this.selectedIndex = idx;
        }
    }

    public List<Slot> getSlots() {
        return slots;
    }

    public int getGold() {
        return gold;
    }

    public void addGold(int amount) {
        gold = Math.max(0, gold + amount);
    }

    public boolean spendGold(int amount) {
        if (gold < amount) return false;
        gold -= amount;
        return true;
    }

    public void clear() {
        slots.clear();
        selectedIndex = 0;
        gold = 0;
    }
}
