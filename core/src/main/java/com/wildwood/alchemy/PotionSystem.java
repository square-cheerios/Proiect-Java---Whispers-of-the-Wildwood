package com.wildwood.alchemy;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.wildwood.items.Inventory;
import com.wildwood.items.ItemType;

import java.util.ArrayList;
import java.util.List;

/**
 * Incarca retetele din assets/data/recipes.json si prepara potiuni la Cazan.
 */
public class PotionSystem {
    public static class Recipe {
        public final String id;
        public final String name;
        public final ItemType result;
        public final List<ItemType> ingredients;
        public final String description;

        public Recipe(String id, String name, ItemType result, List<ItemType> ingredients, String description) {
            this.id = id;
            this.name = name;
            this.result = result;
            this.ingredients = ingredients;
            this.description = description;
        }
    }

    private final List<Recipe> recipes = new ArrayList<>();

    public PotionSystem() {
        JsonValue root = new JsonReader().parse(Gdx.files.internal("data/recipes.json"));
        for (JsonValue entry : root) {
            String id = entry.getString("id");
            String name = entry.getString("name");
            String desc = entry.getString("description", "");
            ItemType result = ItemType.fromId(id);
            List<ItemType> ings = new ArrayList<>();
            for (JsonValue ing : entry.get("ingredients")) {
                ItemType t = ItemType.fromId(ing.asString());
                if (t != null) ings.add(t);
            }
            if (result != null) {
                recipes.add(new Recipe(id, name, result, ings, desc));
            }
        }
    }

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public boolean canCraft(Recipe recipe, Inventory inv) {
        for (ItemType ing : recipe.ingredients) {
            if (!inv.hasItem(ing, 1)) return false;
        }
        return true;
    }

    public boolean craft(int index, Inventory inv) {
        if (index < 0 || index >= recipes.size()) return false;
        Recipe r = recipes.get(index);
        if (!canCraft(r, inv)) return false;

        for (ItemType ing : r.ingredients) {
            inv.removeItem(ing, 1);
        }
        inv.addItem(r.result, 1);
        return true;
    }
}
