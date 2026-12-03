package com.wildwood.items;

/**
 * Toate tipurile de obiecte: seminte, ingrediente, potiuni si unelte.
 */
public enum ItemType {
    WATERING_CAN("Stropitoare", "Uda plantele din gradina", Category.TOOL, 0),
    MOON_SEED("Samanta Lunara", "Creste in Iarba Lunii", Category.SEED, 10),
    MUSHROOM_SPORE("Spor Luminos", "Creste in Ciuperca Luminoasa", Category.SEED, 14),
    WIND_SEED("Samanta de Vant", "Creste in Frunza de Vant", Category.SEED, 12),

    MOON_HERB("Iarba Lunii", "Ingredient magic argintiu", Category.INGREDIENT, 18),
    GLOW_MUSHROOM("Ciuperca Luminoasa", "Straluceste in intuneric", Category.INGREDIENT, 22),
    WIND_LEAF("Frunza de Vant", "Usoara si aromata", Category.INGREDIENT, 16),
    AMBER_SAP("Seva de Chihlimbar", "Colectata din copacii batrani", Category.INGREDIENT, 25),
    SPRING_WATER("Apa de Izvor", "Pura si cristalina", Category.INGREDIENT, 10),

    HEALING_POTION("Potiune de Vindecare", "Reface energia (Apasa F)", Category.POTION, 45),
    SWIFT_POTION("Elixir Pas Iute", "Mareste viteza 25s (Apasa F)", Category.POTION, 55),
    WHISPER_POTION("Infuzia Soaptelor", "Vorbesti cu animalele 45s (Apasa F)", Category.POTION, 70);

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
            case "glow_mushroom": return GLOW_MUSHROOM;
            case "wind_leaf": return WIND_LEAF;
            case "amber_sap": return AMBER_SAP;
            case "spring_water": return SPRING_WATER;
            case "healing_draught": return HEALING_POTION;
            case "swift_step": return SWIFT_POTION;
            case "whisper_brew": return WHISPER_POTION;
            default:
                for (ItemType t : values()) {
                    if (t.name().equalsIgnoreCase(id)) return t;
                }
                return null;
        }
    }
}
