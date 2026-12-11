package com.wildwood.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;
import com.wildwood.items.ItemType;

import java.util.HashMap;
import java.util.Map;

/**
 * Incarca toate sprite-urile pixel-art reale din assets/pack/:
 * - Personaje 4-directii (vrajitoare, rege, padurar, vanator, loc1, loc2, loc3)
 * - Animale (pisica, vulpe, iepure, oaie, vaca, gaina, porc)
 * - Cladiri, copaci, plante cu stadii, potiuni, cazan si elemente UI
 */
public class SpriteLibrary implements Disposable {
    private final Map<String, Texture> textures = new HashMap<>();
    private final Map<String, DirectionalSprite> directionalSprites = new HashMap<>();

    public SpriteLibrary() {
        // Personaje 4-directii din pack/Personaje_joc/
        loadDirectional("witch",
                "pack/Personaje_joc/vrajitoare.png",
                "pack/Personaje_joc/vraji_spate.png",
                "pack/Personaje_joc/vraji_st.png",
                "pack/Personaje_joc/vraji_dr.png");

        loadDirectional("king",
                "pack/Personaje_joc/rege.png",
                "pack/Personaje_joc/rege_spate.png",
                "pack/Personaje_joc/rege_st.png",
                "pack/Personaje_joc/rege_dr.png");

        loadDirectional("forester",
                "pack/Personaje_joc/padurar.png",
                "pack/Personaje_joc/padurar_spate.png",
                "pack/Personaje_joc/padurar_st.png",
                "pack/Personaje_joc/padurar_dr.png");

        loadDirectional("captain",
                "pack/Personaje_joc/vanator.png",
                "pack/Personaje_joc/vanator_spate.png",
                "pack/Personaje_joc/vanator_st.png",
                "pack/Personaje_joc/vanator_dr.png");

        loadDirectional("apothecary",
                "pack/Personaje_joc/loc1.png",
                "pack/Personaje_joc/loc1_spate.png",
                "pack/Personaje_joc/loc1_st.png",
                "pack/Personaje_joc/loc1_dr.png");

        loadDirectional("villager2",
                "pack/Personaje_joc/loc2.png",
                "pack/Personaje_joc/loc2_spate.png",
                "pack/Personaje_joc/loc2_st.png",
                "pack/Personaje_joc/loc2_dr.png");

        loadDirectional("child",
                "pack/Personaje_joc/loc3.png",
                "pack/Personaje_joc/loc3_spate .png",
                "pack/Personaje_joc/loc3_st.png",
                "pack/Personaje_joc/loc3_dr.png");

        // Pisica vrajitoarei & animale
        loadFile("familiar", "pack/Personaje_joc/pisica.png");
        loadFile("deer", "pack/wildwood_extra/animale/vulpe.png");
        loadFile("fox", "pack/wildwood_extra/animale/vulpe.png");
        loadFile("rabbit", "pack/wildwood_extra/animale/iepure.png");
        loadFile("sheep", "pack/wildwood_extra/animale/oaie.png");
        loadFile("cow", "pack/wildwood_extra/animale/vaca.png");
        loadFile("chicken", "pack/wildwood_extra/animale/gaina.png");
        loadFile("pig", "pack/wildwood_extra/animale/porc.png");

        // Cazan & Unelte
        loadFile("cauldron", "pack/potiuni/ceaun_vrajitoare.png");
        loadFile("axe", "pack/unelte_arme/topor_padurar.png");
        loadFile("bow", "pack/unelte_arme/arc_vanator.png");
        textures.put("watering_can", makeWateringCan());

        // Plante & flori din pack/plante_32/flori/ si pack/wildwood_sprites/objects/
        loadFile("moon_herb", "pack/plante_32/flori/floarea_lunii.png");
        loadFile("lavender", "pack/plante_32/flori/lavanda.png");
        loadFile("glow_mushroom", "pack/wildwood_sprites/objects/ciuperca_luminoasa.png");
        loadFile("red_mushroom", "pack/wildwood_sprites/objects/ciuperca_rosie.png");
        loadFile("wind_leaf", "pack/plante_32/flori/musetel.png");
        loadFile("amber_sap", "pack/plante_32/flori/mac_rosu.png");
        loadFile("spring_water", "pack/potiuni/potiune_albastra_fiola.png");
        loadFile("seed", "pack/wildwood_sprites/plante/floarea_lunii_0.png");

        // Stadii crestere Floarea Lunii & Lavanda (0..3)
        for (int i = 0; i <= 3; i++) {
            loadFile("moon_stage_" + i, "pack/wildwood_sprites/plante/floarea_lunii_" + i + ".png");
            loadFile("lav_stage_" + i, "pack/wildwood_sprites/plante/lavanda_" + i + ".png");
        }

        // Potiuni reale
        loadFile("potion_heal", "pack/potiuni/potiune_rosie_balon.png");
        loadFile("potion_swift", "pack/potiuni/potiune_albastra_balon.png");
        loadFile("potion_whisper", "pack/potiuni/potiune_mov_balon.png");
        loadFile("potion_sun", "pack/potiuni/potiune_galbena_balon.png");

        // Cladiri, copaci si decoratiuni
        loadFile("casa_vrajitoarei", "pack/wildwood_sprites/objects/casa_vrajitoarei.png");
        loadFile("casa_albastra", "pack/wildwood_sprites/objects/casa_albastra.png");
        loadFile("casa_rosie", "pack/wildwood_sprites/objects/casa_rosie.png");
        loadFile("castel", "pack/wildwood_sprites/objects/castel_128x128.png");
        loadFile("taraba", "pack/wildwood_sprites/objects/taraba_piata.png");
        loadFile("fantana", "pack/wildwood_sprites/objects/fantana.png");
        loadFile("foisor", "pack/gradina/foisor.png");
        loadFile("masa", "pack/gradina/masa_rotunda.png");
        loadFile("stalp", "pack/gradina/stalp_lumina_aprins.png");
        loadFile("indicator", "pack/wildwood_sprites/objects/indicator.png");
        loadFile("butoi", "pack/wildwood_sprites/objects/butoi.png");

        loadFile("brad", "pack/wildwood_sprites/objects/brad.png");
        loadFile("copac_verde", "pack/wildwood_sprites/objects/copac_verde.png");
        loadFile("copac_roz", "pack/wildwood_sprites/objects/copac_roz.png");
        loadFile("copac_toamna", "pack/wildwood_sprites/objects/copac_toamna.png");
        loadFile("copac_magic", "pack/wildwood_extra/copac_magic/copac_magic_64x64.png");
        loadFile("ciot", "pack/wildwood_sprites/objects/ciot_copac.png");
        loadFile("tufis", "pack/wildwood_sprites/objects/tufis.png");
        loadFile("piatra_mare", "pack/wildwood_sprites/objects/piatra_mare.png");

        // UI
        loadFile("ui_location", "pack/ui/caseta_locatie_crem.png");
        loadFile("ui_pin", "pack/ui/pin_locatie.png");
        loadFile("ui_exclaim", "pack/wildwood_sprites/ui/balon_exclamare.png");

        // Garduri (32x32): colturi, laturi si poarta
        loadFile("fence_EW", "pack/wildwood_extra/garduri/gard_EW.png");
        loadFile("fence_NS", "pack/wildwood_extra/garduri/gard_NS.png");
        loadFile("fence_NE", "pack/wildwood_extra/garduri/gard_NE.png");
        loadFile("fence_NW", "pack/wildwood_extra/garduri/gard_NW.png");
        loadFile("fence_ES", "pack/wildwood_extra/garduri/gard_ES.png");
        loadFile("fence_SW", "pack/wildwood_extra/garduri/gard_SW.png");
        loadFile("fence_gate", "pack/wildwood_extra/garduri/poarta_deschisa.png");

        textures.put("pixel", makePixel());
    }

    private Texture loadTintedTree(String key, String path, Color leafColor) {
        Pixmap src = new Pixmap(Gdx.files.internal(path));
        Pixmap out = new Pixmap(src.getWidth(), src.getHeight(), Pixmap.Format.RGBA8888);
        Color c = new Color();
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                c.set(src.getPixel(x, y));
                if (c.a < 0.01f) { out.drawPixel(x, y, 0); continue; }
                if (c.g > c.r * 1.08f && c.g > c.b * 1.08f) {
                    float luma = (c.r + c.g + c.b) / 3f;
                    float shade = Math.max(0.38f, Math.min(1.18f, 0.35f + luma));
                    Color tinted = new Color(
                            Math.min(1f, leafColor.r * shade),
                            Math.min(1f, leafColor.g * shade),
                            Math.min(1f, leafColor.b * shade), c.a);
                    out.drawPixel(x, y, Color.rgba8888(tinted));
                } else {
                    out.drawPixel(x, y, src.getPixel(x, y));
                }
            }
        }
        Texture t = new Texture(out);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.put(key, t);
        src.dispose(); out.dispose();
        return t;
    }

    private Texture loadFile(String key, String path) {
        Texture t = new Texture(Gdx.files.internal(path));
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.put(key, t);
        return t;
    }

    private void loadDirectional(String key, String down, String up, String left, String right) {
        Texture td = loadFile(key + "_down", down);
        Texture tu = loadFile(key + "_up", up);
        Texture tl = loadFile(key + "_left", left);
        Texture tr = loadFile(key + "_right", right);
        textures.put(key, td);
        directionalSprites.put(key, new DirectionalSprite(td, tu, tl, tr));
    }

    public DirectionalSprite getDirectional(String key) {
        return directionalSprites.get(key);
    }

    public Texture get(String key) {
        return textures.getOrDefault(key, textures.get("pixel"));
    }

    public Texture getForItem(ItemType type) {
        if (type == null) return get("pixel");
        switch (type) {
            case WATERING_CAN: return get("watering_can");
            case MOON_SEED:
            case MUSHROOM_SPORE: return get("seed");
            case LAVENDER_SEED: return get("lav_stage_0");
            case MOON_HERB: return get("moon_herb");
            case LAVENDER: return get("lavender");
            case GLOW_MUSHROOM: return get("glow_mushroom");
            case WIND_LEAF: return get("wind_leaf");
            case AMBER_SAP: return get("amber_sap");
            case SPRING_WATER: return get("spring_water");
            case HEALING_POTION: return get("potion_heal");
            case SWIFT_POTION: return get("potion_swift");
            case WHISPER_POTION: return get("potion_whisper");
            case SUN_ELIXIR: return get("potion_sun");
            default: return get("pixel");
        }
    }

    private Texture makeWateringCan() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x93c5fdff));
        pm.fillRectangle(5, 3, 5, 2);
        pm.setColor(new Color(0x3b82f6ff));
        pm.fillRectangle(4, 5, 7, 8);
        pm.setColor(new Color(0x60a5faff));
        pm.fillRectangle(11, 7, 4, 2);
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private Texture makePixel() {
        Pixmap pm = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) {
            t.dispose();
        }
    }
}
