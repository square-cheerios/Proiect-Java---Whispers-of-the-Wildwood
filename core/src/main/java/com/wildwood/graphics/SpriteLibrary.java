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
 * Genereaza si gestioneaza toate sprite-urile pixel-art ale jocului
 * (NPC-uri, animale, plante, potiuni, cazan, stadii de crestere).
 */
public class SpriteLibrary implements Disposable {
    private final Map<String, Texture> textures = new HashMap<>();

    public SpriteLibrary() {
        loadFile("witch", "sprites/witch.png");
        loadFile("king", "sprites/king.png");

        // Sprite-uri pixel-art generate pentru NPC-uri si animale
        textures.put("apothecary", makeHumanoid(0x2e7d5bff, 0xd8f3dcff, 0x6b3e26ff, false));
        textures.put("forester", makeHumanoid(0x5c4033ff, 0x2d6a4fff, 0x3b2314ff, true));
        textures.put("child", makeChildSprite());
        textures.put("captain", makeGuardSprite());
        textures.put("deer", makeDeerSprite());

        // Obiecte interactive & unelte
        textures.put("cauldron", makeCauldronSprite());
        textures.put("watering_can", makeWateringCan());

        // Plante & ingrediente
        textures.put("moon_herb", makeHerbSprite(0x60a5faff, 0xe0f2feff));
        textures.put("glow_mushroom", makeMushroomItemSprite());
        textures.put("wind_leaf", makeHerbSprite(0x34d399ff, 0xa7f3d0ff));
        textures.put("amber_sap", makeCrystalSprite(0xf59e0bff, 0xfef08aff));
        textures.put("spring_water", makeFlaskSprite(0x38bdf8ff, 0xbae6fdff));

        // Seminte & stadii farming
        textures.put("seed", makeSeedSprite());
        textures.put("crop_sprout", makeSproutSprite());
        textures.put("crop_mature", makeMatureCropSprite());

        // Potiuni
        textures.put("potion_heal", makeFlaskSprite(0xf43f5eff, 0xfda4afff));
        textures.put("potion_swift", makeFlaskSprite(0x22d3eeff, 0xfef08aff));
        textures.put("potion_whisper", makeFlaskSprite(0xa855f7ff, 0xf5d0feff));

        // Particula pixel
        textures.put("pixel", makePixel());
    }

    private void loadFile(String key, String path) {
        Texture t = new Texture(Gdx.files.internal(path));
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.put(key, t);
    }

    public Texture get(String key) {
        return textures.getOrDefault(key, textures.get("pixel"));
    }

    public Texture getForItem(ItemType type) {
        if (type == null) return get("pixel");
        switch (type) {
            case WATERING_CAN: return get("watering_can");
            case MOON_SEED:
            case MUSHROOM_SPORE:
            case WIND_SEED: return get("seed");
            case MOON_HERB: return get("moon_herb");
            case GLOW_MUSHROOM: return get("glow_mushroom");
            case WIND_LEAF: return get("wind_leaf");
            case AMBER_SAP: return get("amber_sap");
            case SPRING_WATER: return get("spring_water");
            case HEALING_POTION: return get("potion_heal");
            case SWIFT_POTION: return get("potion_swift");
            case WHISPER_POTION: return get("potion_whisper");
            default: return get("pixel");
        }
    }

    private Texture finish(Pixmap pm) {
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pm.dispose();
        return t;
    }

    private Texture makePixel() {
        Pixmap pm = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        return finish(pm);
    }

    private Texture makeHumanoid(int bodyHex, int trimHex, int hairHex, boolean hood) {
        Pixmap pm = new Pixmap(16, 22, Pixmap.Format.RGBA8888);
        // Picioare
        pm.setColor(new Color(0x3b2a22ff));
        pm.fillRectangle(5, 0, 2, 4);
        pm.fillRectangle(9, 0, 2, 4);
        // Corp
        pm.setColor(new Color(bodyHex));
        pm.fillRectangle(4, 4, 8, 8);
        pm.setColor(new Color(trimHex));
        pm.fillRectangle(6, 5, 4, 6);
        // Maini
        pm.setColor(new Color(0xf4c7a1ff));
        pm.fillRectangle(2, 6, 2, 4);
        pm.fillRectangle(12, 6, 2, 4);
        // Cap
        pm.fillRectangle(5, 12, 6, 6);
        pm.setColor(new Color(0x2b1d14ff));
        pm.fillRectangle(6, 14, 1, 2);
        pm.fillRectangle(9, 14, 1, 2);
        // Par / Gluga
        pm.setColor(new Color(hood ? trimHex : hairHex));
        pm.fillRectangle(4, 17, 8, 4);
        if (!hood) {
            pm.fillRectangle(4, 14, 1, 4);
            pm.fillRectangle(11, 14, 1, 4);
        }
        return finish(pm);
    }

    private Texture makeChildSprite() {
        Pixmap pm = new Pixmap(16, 20, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x4a3525ff));
        pm.fillRectangle(5, 0, 2, 3);
        pm.fillRectangle(9, 0, 2, 3);
        pm.setColor(new Color(0x3b82f6ff));
        pm.fillRectangle(5, 3, 6, 7);
        pm.setColor(new Color(0xf4c7a1ff));
        pm.fillRectangle(3, 5, 2, 3);
        pm.fillRectangle(11, 5, 2, 3);
        pm.fillRectangle(5, 10, 6, 5);
        pm.setColor(new Color(0x2b1d14ff));
        pm.fillRectangle(6, 12, 1, 2);
        pm.fillRectangle(9, 12, 1, 2);
        pm.setColor(new Color(0xfacc15ff));
        pm.fillRectangle(4, 15, 8, 3);
        return finish(pm);
    }

    private Texture makeGuardSprite() {
        Pixmap pm = new Pixmap(16, 22, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x334155ff));
        pm.fillRectangle(5, 0, 2, 4);
        pm.fillRectangle(9, 0, 2, 4);
        pm.setColor(new Color(0x64748bff));
        pm.fillRectangle(4, 4, 8, 8);
        pm.setColor(new Color(0xd97706ff));
        pm.fillRectangle(4, 7, 8, 2);
        pm.setColor(new Color(0xf4c7a1ff));
        pm.fillRectangle(5, 12, 6, 5);
        pm.setColor(new Color(0x94a3b8ff));
        pm.fillRectangle(4, 16, 8, 4);
        pm.setColor(new Color(0xdc2626ff));
        pm.fillRectangle(7, 20, 3, 2);
        return finish(pm);
    }

    private Texture makeDeerSprite() {
        Pixmap pm = new Pixmap(20, 20, Pixmap.Format.RGBA8888);
        // Picioare
        pm.setColor(new Color(0x784b2aff));
        pm.fillRectangle(4, 0, 2, 6);
        pm.fillRectangle(13, 0, 2, 6);
        // Corp
        pm.setColor(new Color(0xb4733eff));
        pm.fillRectangle(4, 5, 11, 6);
        // Gat si cap
        pm.fillRectangle(13, 9, 4, 6);
        pm.fillRectangle(14, 12, 5, 4);
        // Pete magice aurii pe spate
        pm.setColor(new Color(0xfef08aff));
        pm.fillRectangle(6, 9, 2, 1);
        pm.fillRectangle(9, 8, 2, 1);
        // Coarne luminoase
        pm.setColor(new Color(0xe0a938ff));
        pm.fillRectangle(14, 16, 1, 3);
        pm.fillRectangle(17, 16, 1, 3);
        pm.fillRectangle(13, 18, 2, 1);
        pm.fillRectangle(17, 18, 2, 1);
        return finish(pm);
    }

    private Texture makeCauldronSprite() {
        Pixmap pm = new Pixmap(20, 20, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x27272aff));
        pm.fillCircle(10, 8, 7);
        pm.fillRectangle(4, 10, 12, 4);
        pm.setColor(new Color(0x52525bff));
        pm.fillRectangle(3, 13, 14, 2);
        // Lichid magic violet
        pm.setColor(new Color(0xa855f7ff));
        pm.fillRectangle(5, 14, 10, 2);
        pm.setColor(new Color(0xf5d0feff));
        pm.fillRectangle(7, 17, 2, 2);
        pm.fillRectangle(11, 16, 2, 2);
        return finish(pm);
    }

    private Texture makeWateringCan() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x60a5faff));
        pm.fillRectangle(4, 3, 7, 7);
        pm.fillRectangle(11, 6, 4, 2);
        pm.setColor(new Color(0x93c5fdff));
        pm.fillRectangle(5, 10, 5, 3);
        return finish(pm);
    }

    private Texture makeHerbSprite(int mainHex, int tipHex) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(mainHex));
        pm.fillRectangle(7, 2, 2, 10);
        pm.fillRectangle(4, 6, 3, 4);
        pm.fillRectangle(9, 7, 3, 4);
        pm.setColor(new Color(tipHex));
        pm.fillRectangle(6, 11, 4, 3);
        return finish(pm);
    }

    private Texture makeMushroomItemSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0xe2e8f0ff));
        pm.fillRectangle(6, 2, 4, 6);
        pm.setColor(new Color(0xa855f7ff));
        pm.fillCircle(8, 10, 5);
        pm.setColor(new Color(0xf5d0feff));
        pm.fillRectangle(5, 11, 2, 2);
        pm.fillRectangle(9, 9, 2, 2);
        return finish(pm);
    }

    private Texture makeCrystalSprite(int baseHex, int shineHex) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(baseHex));
        pm.fillRectangle(5, 3, 6, 9);
        pm.fillRectangle(6, 12, 4, 2);
        pm.setColor(new Color(shineHex));
        pm.fillRectangle(6, 5, 2, 6);
        return finish(pm);
    }

    private Texture makeFlaskSprite(int liquidHex, int glowHex) {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0xcbd5e1ff));
        pm.fillRectangle(6, 11, 4, 3);
        pm.setColor(new Color(0x92400eff));
        pm.fillRectangle(7, 14, 2, 1);
        pm.setColor(new Color(liquidHex));
        pm.fillCircle(8, 6, 5);
        pm.setColor(new Color(glowHex));
        pm.fillRectangle(6, 6, 2, 3);
        return finish(pm);
    }

    private Texture makeSeedSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x92400eff));
        pm.fillCircle(8, 7, 3);
        pm.setColor(new Color(0xd97706ff));
        pm.fillRectangle(7, 7, 2, 3);
        return finish(pm);
    }

    private Texture makeSproutSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x22c55eff));
        pm.fillRectangle(7, 3, 2, 6);
        pm.fillRectangle(5, 7, 2, 2);
        pm.fillRectangle(9, 8, 2, 2);
        return finish(pm);
    }

    private Texture makeMatureCropSprite() {
        Pixmap pm = new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        pm.setColor(new Color(0x16a34aff));
        pm.fillRectangle(7, 2, 2, 9);
        pm.fillRectangle(4, 5, 3, 3);
        pm.fillRectangle(9, 6, 3, 3);
        pm.setColor(new Color(0xc084fcff));
        pm.fillCircle(8, 12, 3);
        pm.setColor(new Color(0xfef08aff));
        pm.fillRectangle(7, 11, 2, 2);
        return finish(pm);
    }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) {
            t.dispose();
        }
    }
}
