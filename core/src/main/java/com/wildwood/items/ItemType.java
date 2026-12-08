package com.wildwood.items;

/**
 * Toate tipurile de obiecte: unelte, seminte, plante/ingrediente si 4 potiuni.
 */
public enum ItemType {
    WATERING_CAN("Stropitoare", "Uda plantele din gradina", Category.TOOL, 0),
    MOON_SEED("Samanta Floarea Lunii", "Creste in Floarea Lunii (4 stadii)", Category.SEED, 12),
    LAVENDER_SEED("Samanta de Lavanda", "Creste in Lavanda (4 stadii)", Category.SEED, 10),
    MUSHROOM_SPORE("Spor Luminos", "Creste in Ciuperca Luminoasa", Category.SEED, 14),

    MOON_HERB("Floarea Lunii", "Planta magica argintie", Category.INGREDIENT, 20),
    LAVENDER("Lavanda", "Planta aromata de gradina", Category.INGREDIENT, 16),
    GLOW_MUSHROOM("Ciuperca Luminoasa", "Straluceste in padure", Category.INGREDIENT, 24),
    WIND_LEAF("Musetel Salbatic", "Calmeaza si vindeca", Category.INGREDIENT, 15),
    AMBER_SAP("Mac Rosu", "Ingredient rar pentru alchimie", Category.INGREDIENT, 26),
    SPRING_WATER("Apa de Izvor", "Pura si cristalina", Category.INGREDIENT, 10),

    HEALING_POTION("Potiune Rosie de Viata", "Reface energia +50 (Apasa F)", Category.POTION, 45),
    SWIFT_POTION("Elixir Albastru Pas Iute", "Mareste viteza 30s (Apasa F)", Category.POTION, 55),
    WHISPER_POTION("Infuzia Mov a Soaptelor", "Vorbesti cu animalele 50s (Apasa F)", Category.POTION, 75),
    SUN_ELIXIR("Elixir Auriu Regal", "Creste energia si farmecul (Apasa F)", Category.POTION, 80);

    public enum Category {
        TOOL, SEED, INGREDIENT, POTION
    }

    private final String displayName;
    private final String description;
    private final Category category;
    private final int goldValue;

    ItemType(String displayName, String description, Category category, int goldValue) {
        this.displayName = displayName;
        this.description = description;
        this.category = category;
        this.goldValue = goldValue;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public int getGoldValue() {
        return goldValue;
    }

    public static ItemType fromId(String id) {
        if (id == null) return null;
        switch (id.toLowerCase()) {
            case "moon_herb": return MOON_HERB;
            case "lavender": return LAVENDER;
            case "glow_mushroom": return GLOW_MUSHROOM;
            case "wind_leaf": return WIND_LEAF;
            case "amber_sap": return AMBER_SAP;
            case "spring_water": return SPRING_WATER;
            case "healing_draught": return HEALING_POTION;
            case "swift_step": return SWIFT_POTION;
            case "whisper_brew": return WHISPER_POTION;
            case "sun_elixir": return SUN_ELIXIR;
            default:
                for (ItemType t : values()) {
                    if (t.name().equalsIgnoreCase(id)) return t;
                }
                return null;
        }
    }
}
